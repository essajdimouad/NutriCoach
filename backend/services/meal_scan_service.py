import logging
import os
from io import BytesIO
from typing import Any

import httpx
from dotenv import load_dotenv
from fastapi import HTTPException, status
from PIL import Image, UnidentifiedImageError


load_dotenv()

logger = logging.getLogger(__name__)

LOGMEAL_RECOGNITION_URL = "https://api.logmeal.com/v2/image/segmentation/complete"
LOGMEAL_NUTRITION_URL = "https://api.logmeal.com/v2/nutrition/recipe/nutritionalInfo"
MAX_IMAGE_SIDE = 1024
JPEG_QUALITY = 80
LOW_CONFIDENCE_FALLBACK = {
    "name": "Repas détecté",
    "calories": 0,
    "proteins": 0.0,
    "carbs": 0.0,
    "fats": 0.0,
    "confidence": "low",
}


def _get_api_key() -> str:
    api_key = os.getenv("LOGMEAL_API_KEY")
    if not api_key:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="LogMeal API key is not configured",
        )
    return api_key


def _safe_float(value: Any) -> float:
    if isinstance(value, dict):
        for key in ("value", "quantity", "amount", "total", "perServing"):
            if key in value:
                return _safe_float(value[key])
        return 0.0

    try:
        return float(value)
    except (TypeError, ValueError):
        return 0.0


def _safe_int(value: Any) -> int:
    return int(round(_safe_float(value)))


def _compact_key(key: str) -> str:
    return key.lower().replace("_", "").replace("-", "").replace(" ", "")


def _debug_json_structure(label: str, payload: Any) -> None:
    if not logger.isEnabledFor(logging.DEBUG):
        return

    keys_by_depth: dict[int, set[str]] = {}

    def visit(value: Any, depth: int = 0) -> None:
        if depth > 4:
            return
        if isinstance(value, dict):
            keys_by_depth.setdefault(depth, set()).update(str(key) for key in value.keys())
            for child in value.values():
                visit(child, depth + 1)
        elif isinstance(value, list):
            keys_by_depth.setdefault(depth, set()).add(f"list[{len(value)}]")
            for child in value[:5]:
                visit(child, depth + 1)

    visit(payload)
    logger.debug(
        "LogMeal JSON structure %s: %s",
        label,
        {
            depth: sorted(keys)[:30]
            for depth, keys in keys_by_depth.items()
        },
    )


def _walk_json(payload: Any):
    if isinstance(payload, dict):
        yield payload
        for value in payload.values():
            yield from _walk_json(value)
    elif isinstance(payload, list):
        for value in payload:
            yield from _walk_json(value)


def _first_value_for_keys(payload: Any, keys: set[str]) -> Any:
    normalized_keys = {key.lower() for key in keys}
    for item in _walk_json(payload):
        for key, value in item.items():
            if key.lower() in normalized_keys:
                return value
    return None


def _extract_image_id(payload: Any) -> int | None:
    value = _first_value_for_keys(payload, {"imageId", "image_id", "id"})
    try:
        return int(value)
    except (TypeError, ValueError):
        return None


def _extract_food_name(payload: Any) -> str | None:
    candidates: list[tuple[float, str]] = []
    name_keys = {"name", "foodName", "food_name", "dishName", "dish_name"}
    score_keys = {"prob", "probability", "confidence", "score"}

    for item in _walk_json(payload):
        name = None
        for key, value in item.items():
            if key.lower() in {name_key.lower() for name_key in name_keys}:
                if isinstance(value, list) and value:
                    name = str(value[0]).strip()
                elif isinstance(value, str):
                    name = value.strip()
                break

        if not name:
            continue

        score = 0.0
        for key, value in item.items():
            if key.lower() in score_keys:
                score = _safe_float(value)
                break
        candidates.append((score, name))

    if not candidates:
        return None

    candidates.sort(key=lambda candidate: candidate[0], reverse=True)
    return candidates[0][1]


def _extract_nutrient(payload: Any, aliases: set[str]) -> float:
    return extract_number(payload, aliases)


def extract_number(data: Any, possible_keys) -> float:
    compact_aliases = {_compact_key(str(key)) for key in possible_keys}

    def search(value: Any) -> float | None:
        if isinstance(value, dict):
            for key, child in value.items():
                if _compact_key(str(key)) in compact_aliases:
                    number = _safe_float(child)
                    if number != 0:
                        return number

            label = None
            for label_key in ("name", "label", "title", "nutrient", "nutrientName"):
                if label_key in value:
                    label = str(value[label_key])
                    break

            if label and _compact_key(label) in compact_aliases:
                for number_key in (
                    "value",
                    "quantity",
                    "amount",
                    "total",
                    "perServing",
                    "standard",
                    "estimated",
                ):
                    if number_key in value:
                        number = _safe_float(value[number_key])
                        if number != 0:
                            return number

            for child in value.values():
                number = search(child)
                if number is not None:
                    return number

        elif isinstance(value, list):
            for child in value:
                number = search(child)
                if number is not None:
                    return number

        return None

    result = search(data)
    if result is not None:
        return result
    return 0.0


def _estimate_macros_from_name(name: str) -> tuple[float, float, float]:
    normalized_name = name.lower()
    if "vegetable" in normalized_name or "salad" in normalized_name:
        return 4.0, 20.0, 8.0
    if "egg" in normalized_name:
        return 12.0, 2.0, 10.0
    if "chicken" in normalized_name:
        return 35.0, 0.0, 8.0
    if "rice" in normalized_name:
        return 5.0, 60.0, 2.0
    if "pizza" in normalized_name:
        return 15.0, 50.0, 18.0
    if "tacos" in normalized_name or "taco" in normalized_name:
        return 20.0, 35.0, 18.0
    return 0.0, 0.0, 0.0


def _extract_nutrient_old(payload: Any, aliases: set[str]) -> float:
    for item in _walk_json(payload):
        for key, value in item.items():
            compact_key = _compact_key(key)
            for alias in aliases:
                compact_alias = _compact_key(alias)
                if compact_key == compact_alias:
                    return _safe_float(value)
    return 0.0


def _normalize_response(recognition_payload: Any, nutrition_payload: Any | None) -> dict:
    name = _extract_food_name(recognition_payload)
    if not name:
        return LOW_CONFIDENCE_FALLBACK

    if nutrition_payload is None:
        return {
            **LOW_CONFIDENCE_FALLBACK,
            "name": name,
        }

    calories = _extract_nutrient(
        nutrition_payload,
        {"calories", "energy", "kcal", "calories_kcal"},
    )
    proteins = _extract_nutrient(
        nutrition_payload,
        {"protein", "proteins", "protein_g", "proteins_g"},
    )
    carbs = _extract_nutrient(
        nutrition_payload,
        {"carbohydrates", "carbohydrate", "carbs", "carbs_g", "carbohydrates_g"},
    )
    fats = _extract_nutrient(
        nutrition_payload,
        {"fat", "fats", "fat_g", "fats_g", "lipids"},
    )

    if calories == 0 and proteins == 0 and carbs == 0 and fats == 0:
        return {
            **LOW_CONFIDENCE_FALLBACK,
            "name": name,
        }

    if calories > 0 and proteins == 0 and carbs == 0 and fats == 0:
        proteins, carbs, fats = _estimate_macros_from_name(name)

    return {
        "name": name,
        "calories": _safe_int(calories),
        "proteins": round(proteins, 1),
        "carbs": round(carbs, 1),
        "fats": round(fats, 1),
        "confidence": "estimated",
    }


def compress_image_for_api(file_bytes: bytes) -> tuple[bytes, str, str]:
    try:
        with Image.open(BytesIO(file_bytes)) as image:
            image = image.convert("RGB")
            image.thumbnail((MAX_IMAGE_SIDE, MAX_IMAGE_SIDE))

            output = BytesIO()
            image.save(output, format="JPEG", quality=JPEG_QUALITY, optimize=True)
            return output.getvalue(), "meal.jpg", "image/jpeg"
    except (UnidentifiedImageError, OSError, ValueError) as exc:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Invalid image file",
        ) from exc


async def _post_logmeal(
    client: httpx.AsyncClient,
    url: str,
    headers: dict[str, str],
    **kwargs: Any,
) -> dict:
    logger.debug("LogMeal request endpoint=%s", url)

    try:
        response = await client.post(url, headers=headers, **kwargs)
    except httpx.HTTPError as exc:
        logger.warning("LogMeal API request error endpoint=%s error=%s", url, exc)
        raise HTTPException(
            status_code=status.HTTP_502_BAD_GATEWAY,
            detail="LogMeal API request failed: request error",
        ) from exc

    logger.debug("LogMeal response endpoint=%s status_code=%s", url, response.status_code)

    if response.status_code != status.HTTP_200_OK:
        logger.warning(
            "LogMeal API failed endpoint=%s status_code=%s response_text=%s",
            url,
            response.status_code,
            response.text[:1000],
        )
        raise HTTPException(
            status_code=status.HTTP_502_BAD_GATEWAY,
            detail=f"LogMeal API request failed: {response.status_code}",
        )

    try:
        return response.json()
    except ValueError as exc:
        logger.warning("LogMeal API returned invalid JSON endpoint=%s", url)
        raise HTTPException(
            status_code=status.HTTP_502_BAD_GATEWAY,
            detail="LogMeal API returned invalid JSON",
        ) from exc


async def analyze_meal_image(
    file_bytes: bytes,
    filename: str,
    content_type: str = "application/octet-stream",
) -> dict:
    api_key = _get_api_key()

    if not file_bytes:
        return LOW_CONFIDENCE_FALLBACK

    compressed_bytes, compressed_filename, compressed_content_type = (
        compress_image_for_api(file_bytes)
    )
    headers = {"Authorization": f"Bearer {api_key}"}
    files = {
        "image": (
            compressed_filename,
            compressed_bytes,
            compressed_content_type,
        )
    }

    async with httpx.AsyncClient(timeout=30.0) as client:
        recognition_payload = await _post_logmeal(
            client,
            LOGMEAL_RECOGNITION_URL,
            headers,
            files=files,
        )
        _debug_json_structure("recognition", recognition_payload)

        nutrition_payload = None
        image_id = _extract_image_id(recognition_payload)
        if image_id is not None:
            nutrition_payload = await _post_logmeal(
                client,
                LOGMEAL_NUTRITION_URL,
                headers,
                json={"imageId": image_id},
            )
            _debug_json_structure("nutrition", nutrition_payload)

    return _normalize_response(recognition_payload, nutrition_payload)
