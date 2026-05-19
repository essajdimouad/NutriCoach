package com.example.nutricoach.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutricoach.data.remote.BackendRepository
import com.example.nutricoach.data.remote.CoachAdviceRequest
import com.example.nutricoach.data.remote.CoachAdviceResponse
import com.example.nutricoach.data.remote.ProfileRequest
import com.example.nutricoach.data.remote.ProfileResponse
import com.example.nutricoach.data.remote.WeeklyAnalysisRequest
import com.example.nutricoach.data.remote.WeeklyAnalysisResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BackendViewModel(
    private val repository: BackendRepository = BackendRepository()
) : ViewModel() {
    private val _healthStatus = MutableStateFlow("")
    val healthStatus: StateFlow<String> = _healthStatus.asStateFlow()

    private val _profileResult = MutableStateFlow<ProfileResponse?>(null)
    val profileResult: StateFlow<ProfileResponse?> = _profileResult.asStateFlow()

    private val _coachAdvice = MutableStateFlow<CoachAdviceResponse?>(null)
    val coachAdvice: StateFlow<CoachAdviceResponse?> = _coachAdvice.asStateFlow()

    private val _weeklyAnalysis = MutableStateFlow<WeeklyAnalysisResponse?>(null)
    val weeklyAnalysis: StateFlow<WeeklyAnalysisResponse?> = _weeklyAnalysis.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun checkHealth() {
        launchRequest {
            repository.checkHealth()
                .onSuccess { _healthStatus.value = it }
                .onFailure { _errorMessage.value = it.message ?: "Erreur /health" }
        }
    }

    fun calculateProfile(request: ProfileRequest = sampleProfileRequest()) {
        launchRequest {
            repository.calculateProfile(request)
                .onSuccess { _profileResult.value = it }
                .onFailure { _errorMessage.value = it.message ?: "Erreur calculate-profile" }
        }
    }

    fun getCoachAdvice(request: CoachAdviceRequest = sampleCoachAdviceRequest()) {
        launchRequest {
            Log.d("NutriCoachBackend", "Coach advice request: $request")
            repository.getCoachAdvice(request)
                .onSuccess { _coachAdvice.value = it }
                .onFailure {
                    _coachAdvice.value = CoachAdviceResponse(
                        score = null,
                        advice = "Continue à suivre tes repas et ton hydratation. Les conseils personnalisés reviendront quand le serveur sera disponible."
                    )
                    _errorMessage.value = it.message ?: "Conseil indisponible"
                }
        }
    }

    fun getWeeklyAnalysis(request: WeeklyAnalysisRequest) {
        launchRequest {
            repository.getWeeklyAnalysis(request)
                .onSuccess { _weeklyAnalysis.value = it }
                .onFailure { _errorMessage.value = it.message ?: "Erreur weekly-analysis" }
        }
    }

    private fun launchRequest(block: suspend () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            block()
            _isLoading.value = false
        }
    }

    fun clearState() {
        _healthStatus.value = ""
        _profileResult.value = null
        _coachAdvice.value = null
        _weeklyAnalysis.value = null
        _errorMessage.value = null
        _isLoading.value = false
    }

    private fun sampleProfileRequest() = ProfileRequest(
        age = 28,
        weight = 72.0,
        height = 175.0,
        goal = "Maintien",
        activityLevel = "Moyen"
    )

    private fun sampleCoachAdviceRequest() = CoachAdviceRequest(
        caloriesTarget = 2200,
        caloriesToday = 1850,
        proteinsToday = 95.0,
        carbsToday = 210.0,
        fatsToday = 62.0,
        waterToday = 1800
    )
}
