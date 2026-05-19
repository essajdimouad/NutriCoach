package com.example.nutricoach.ui.screens.bmi

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutricoach.data.UserEntity
import com.example.nutricoach.data.UserRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class BmiViewModel(private val repository: UserRepository) : ViewModel() {
    var weightInput by mutableStateOf("")
    var heightInput by mutableStateOf("")
    var bmiResult by mutableStateOf<Double?>(null)
    var bmiCategory by mutableStateOf("")

    init {
        viewModelScope.launch {
            repository.userProfile.collectLatest { user ->
                user?.let {
                    weightInput = it.weight.toString()
                    heightInput = it.height.toString()
                    calculateBmi()
                }
            }
        }
    }

    fun calculateBmi() {
        val w = weightInput.toDoubleOrNull()
        val h = heightInput.toDoubleOrNull()

        if (w != null && h != null && h > 0) {
            val heightInMeters = if (h > 3) h / 100 else h
            val result = w / (heightInMeters * heightInMeters)
            bmiResult = (result * 10).roundToInt() / 10.0
            bmiCategory = getCategory(result)
        }
    }

    fun saveProfile() {
        val w = weightInput.toDoubleOrNull() ?: 0.0
        val h = heightInput.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            repository.saveUser(
                UserEntity(
                    id = 0,
                    name = "Utilisateur",
                    weight = w,
                    height = h,
                    age = 0,
                    gender = ""
                )
            )
        }
    }

    private fun getCategory(bmi: Double): String {
        return when {
            bmi < 18.5 -> "Insuffisance pondérale"
            bmi < 25.0 -> "Poids normal"
            bmi < 30.0 -> "Surpoids"
            else -> "Obésité"
        }
    }
}
