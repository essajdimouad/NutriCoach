from models.firestore_schemas import MealCreateRequest
from firebase.firebase_config import get_firestore_db


def _meals_collection(uid: str):
    db = get_firestore_db()
    return db.collection("users").document(uid).collection("meals")


def add_meal(uid: str, meal_data: MealCreateRequest) -> dict:
    meal_dict = meal_data.model_dump()
    meal_ref = _meals_collection(uid).document()
    meal_ref.set(meal_dict)

    return {
        "meal_id": meal_ref.id,
        **meal_dict,
    }


def get_meals(uid: str) -> list:
    meals = []
    for meal_doc in _meals_collection(uid).stream():
        meals.append(
            {
                "meal_id": meal_doc.id,
                **meal_doc.to_dict(),
            }
        )

    return meals


def delete_meal(uid: str, meal_id: str) -> dict:
    _meals_collection(uid).document(meal_id).delete()

    return {
        "message": "Meal deleted successfully",
        "meal_id": meal_id,
    }
