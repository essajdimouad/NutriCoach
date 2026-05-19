from fastapi import FastAPI, File, Header, HTTPException, UploadFile
from dotenv import load_dotenv
import os

from firebase.firebase_config import get_current_user_uid
from models.firestore_schemas import MealCreateRequest
from models.chat_schemas import ChatRequest, ChatResponse
from models.schemas import (
    ProfileRequest,
    CoachAdviceRequest,
    WeeklyAnalysisRequest
)

from services.firestore_meal_service import add_meal, get_meals, delete_meal
from services.nutrition_service import calculate_profile_result
from services.coach_service import generate_daily_advice, analyze_week
from services.meal_scan_service import analyze_meal_image
from services.rag_service import answer_chat_question
from services.vector_store_service import build_or_update_index

load_dotenv()

app = FastAPI(
    title=os.getenv("APP_NAME", "NutriCoachBackend")
)


@app.get("/health")
def health():
    return {
        "status": "ok",
        "message": "NutriCoach backend is running"
    }


@app.post("/calculate-profile")
def calculate_profile(data: ProfileRequest):
    return calculate_profile_result(
        weight=data.weight,
        height_cm=data.height_cm,
        age=data.age,
        goal=data.goal,
        activity_level=data.activity_level
    )


@app.post("/coach/advice")
def coach_advice(data: CoachAdviceRequest):
    return generate_daily_advice(
        calories_target=data.calories_target,
        calories_today=data.calories_today,
        proteins_today=data.proteins_today,
        carbs_today=data.carbs_today,
        fats_today=data.fats_today,
        water_today=data.water_today
    )


@app.post("/weekly-analysis")
def weekly_analysis(data: WeeklyAnalysisRequest):
    return analyze_week(
        calories_target=data.calories_target,
        meals=data.meals
    )


@app.post("/meals")
def create_meal(
    data: MealCreateRequest,
    authorization: str | None = Header(default=None, alias="Authorization"),
):
    uid = get_current_user_uid(authorization)
    return add_meal(uid, data)


@app.get("/meals")
def list_meals(
    authorization: str | None = Header(default=None, alias="Authorization"),
):
    uid = get_current_user_uid(authorization)
    return get_meals(uid)


@app.delete("/meals/{meal_id}")
def remove_meal(
    meal_id: str,
    authorization: str | None = Header(default=None, alias="Authorization"),
):
    uid = get_current_user_uid(authorization)
    return delete_meal(uid, meal_id)


@app.post("/scan-meal-photo")
async def scan_meal_photo(file: UploadFile = File(...)):
    file_bytes = await file.read()
    return await analyze_meal_image(
        file_bytes,
        file.filename or "meal-photo.jpg",
        file.content_type or "application/octet-stream",
    )


@app.post("/chat", response_model=ChatResponse)
async def chat(data: ChatRequest):
    return await answer_chat_question(data.question)


@app.post("/chat/reindex")
async def reindex_chat():
    try:
        index_result = await build_or_update_index()
    except RuntimeError as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc

    return {
        "message": "Index rebuilt successfully",
        "chunks_indexed": index_result["chunks_indexed"],
        "files_indexed": index_result["files_indexed"],
    }
