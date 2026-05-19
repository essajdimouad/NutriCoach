package com.example.nutricoach.data.remote

import com.google.gson.annotations.SerializedName

data class ProfileRequest(
    val age: Int,
    val weight: Double,
    @SerializedName("height_cm")
    val height: Double,
    val goal: String,
    @SerializedName("activity_level")
    val activityLevel: String,
    val gender: String = "male"
)

data class ProfileResponse(
    val bmi: Double? = null,
    @SerializedName(
        value = "daily_calories",
        alternate = ["daily_calories_target", "calories", "calorie_target"]
    )
    val dailyCalories: Int? = null,
    @SerializedName(value = "bmi_category", alternate = ["category"])
    val bmiCategory: String? = null,
    val message: String? = null
)

data class CoachAdviceRequest(
    @SerializedName("calories_target")
    val caloriesTarget: Int,
    @SerializedName("calories_today")
    val caloriesToday: Int,
    @SerializedName("proteins_today")
    val proteinsToday: Double,
    @SerializedName("carbs_today")
    val carbsToday: Double,
    @SerializedName("fats_today")
    val fatsToday: Double,
    @SerializedName("water_today")
    val waterToday: Int
)

data class CoachAdviceResponse(
    val score: Int? = null,
    @SerializedName(value = "advice", alternate = ["message", "recommendation"])
    val advice: String? = null
)

data class WeeklyAnalysisRequest(
    val meals: List<MealDataDto>,
    @SerializedName("calories_target")
    val targetCalories: Int
)

data class WeeklyAnalysisResponse(
    @SerializedName(value = "summary", alternate = ["message"])
    val summary: String? = null,
    @SerializedName(value = "average_calories", alternate = ["avg_calories"])
    val averageCalories: Double? = null,
    @SerializedName(value = "total_calories")
    val totalCalories: Int? = null,
    val score: Int? = null,
    @SerializedName(value = "advice", alternate = ["recommendation"])
    val advice: String? = null
)

data class ScanMealResponseDto(
    val name: String,
    val calories: Int,
    val proteins: Double,
    val carbs: Double,
    val fats: Double,
    val confidence: String
)

data class ChatRequestDto(
    val question: String
)

data class ChatResponseDto(
    val answer: String,
    val sources: List<String> = emptyList()
)

data class MealDataDto(
    val name: String,
    val type: String,
    val calories: Int,
    val proteins: Double,
    val carbs: Double,
    val fats: Double,
    val date: String
)

data class MealCreateRequestDto(
    val name: String,
    val type: String,
    val calories: Int,
    val proteins: Double,
    val carbs: Double,
    val fats: Double,
    val date: String
)

data class MealResponseDto(
    @SerializedName("meal_id")
    val mealId: String,
    val name: String,
    val type: String,
    val calories: Int,
    val proteins: Double,
    val carbs: Double,
    val fats: Double,
    val date: String
)
