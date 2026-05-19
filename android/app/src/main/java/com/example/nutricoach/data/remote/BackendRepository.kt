package com.example.nutricoach.data.remote

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class BackendRepository(
    private val apiService: ApiService = RetrofitClient.apiService
) {
    suspend fun checkHealth(): Result<String> = runCatching {
        apiService.health().entries.joinToString(separator = ", ") { (key, value) ->
            "$key: $value"
        }
    }

    suspend fun calculateProfile(request: ProfileRequest): Result<ProfileResponse> = runCatching {
        apiService.calculateProfile(request)
    }

    suspend fun getCoachAdvice(request: CoachAdviceRequest): Result<CoachAdviceResponse> = runCatching {
        apiService.getCoachAdvice(request)
    }

    suspend fun getWeeklyAnalysis(request: WeeklyAnalysisRequest): Result<WeeklyAnalysisResponse> = runCatching {
        apiService.getWeeklyAnalysis(request)
    }

    suspend fun sendChatMessage(question: String): ChatResponseDto {
        return apiService.chat(ChatRequestDto(question = question))
    }

    suspend fun scanMealPhoto(context: Context, uri: Uri): ScanMealResponseDto {
        val contentResolver = context.contentResolver
        val bytes = when (uri.scheme) {
            "file" -> File(uri.path ?: error("Image introuvable")).readBytes()
            else -> contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Impossible de lire l'image")
        }
        val contentType = contentResolver.getType(uri) ?: "image/jpeg"
        val requestBody = bytes.toRequestBody(contentType.toMediaTypeOrNull())
        val filePart = MultipartBody.Part.createFormData(
            name = "file",
            filename = "meal_scan.${contentType.substringAfter('/', "jpg")}",
            body = requestBody
        )
        return apiService.scanMealPhoto(filePart)
    }

    suspend fun addMealToBackend(token: String, meal: MealCreateRequestDto): MealResponseDto {
        return apiService.addMeal(authorization = "Bearer $token", request = meal)
    }

    suspend fun getMealsFromBackend(token: String): List<MealResponseDto> {
        return apiService.getMeals(authorization = "Bearer $token")
    }

    suspend fun deleteMealFromBackend(token: String, mealId: String) {
        apiService.deleteMeal(authorization = "Bearer $token", mealId = mealId)
    }
}
