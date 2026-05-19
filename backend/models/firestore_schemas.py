from pydantic import BaseModel, Field


class MealCreateRequest(BaseModel):
    name: str = Field(..., min_length=1)
    type: str = Field(..., min_length=1)
    calories: int = Field(..., ge=0)
    proteins: float = Field(..., ge=0)
    carbs: float = Field(..., ge=0)
    fats: float = Field(..., ge=0)
    date: str = Field(..., min_length=1)


class MealResponse(BaseModel):
    meal_id: str
    name: str
    type: str
    calories: int
    proteins: float
    carbs: float
    fats: float
    date: str
