from pydantic import BaseModel, Field
from typing import List


class ProfileRequest(BaseModel):
    weight: float = Field(gt=0)
    height_cm: float = Field(gt=0)
    age: int = Field(gt=0)
    goal: str
    activity_level: str


class MealData(BaseModel):
    name: str
    type: str
    calories: int
    proteins: float
    carbs: float
    fats: float
    date: str


class CoachAdviceRequest(BaseModel):
    calories_target: int = Field(ge=0)
    calories_today: int = Field(ge=0)
    proteins_today: float = Field(ge=0)
    carbs_today: float = Field(ge=0)
    fats_today: float = Field(ge=0)
    water_today: int = Field(default=0, ge=0)


class WeeklyAnalysisRequest(BaseModel):
    calories_target: int = Field(ge=0)
    meals: List[MealData]
