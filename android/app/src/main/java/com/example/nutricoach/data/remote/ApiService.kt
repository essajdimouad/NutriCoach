package com.example.nutricoach.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.POST
import okhttp3.MultipartBody

interface ApiService {
    @GET("health")
    suspend fun health(): Map<String, Any>

    @POST("calculate-profile")
    suspend fun calculateProfile(
        @Body request: ProfileRequest
    ): ProfileResponse

    @POST("coach/advice")
    suspend fun getCoachAdvice(
        @Body request: CoachAdviceRequest
    ): CoachAdviceResponse

    @POST("weekly-analysis")
    suspend fun getWeeklyAnalysis(
        @Body request: WeeklyAnalysisRequest
    ): WeeklyAnalysisResponse

    @POST("chat")
    suspend fun chat(
        @Body request: ChatRequestDto
    ): ChatResponseDto

    @Multipart
    @POST("scan-meal-photo")
    suspend fun scanMealPhoto(
        @Part file: MultipartBody.Part
    ): ScanMealResponseDto

    @POST("meals")
    suspend fun addMeal(
        @Header("Authorization") authorization: String,
        @Body request: MealCreateRequestDto
    ): MealResponseDto

    @GET("meals")
    suspend fun getMeals(
        @Header("Authorization") authorization: String
    ): List<MealResponseDto>

    @DELETE("meals/{meal_id}")
    suspend fun deleteMeal(
        @Header("Authorization") authorization: String,
        @Path("meal_id") mealId: String
    )
}
