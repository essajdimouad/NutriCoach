package com.example.nutricoach.ui.screens.tracker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutricoach.data.StepEntity
import com.example.nutricoach.data.UserRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class StepViewModel(private val repository: UserRepository) : ViewModel() {
    var stepCount by mutableStateOf(0)
    var stepGoal by mutableStateOf(10000)
    
    private val todayDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    init {
        viewModelScope.launch {
            repository.getStepsForDate(todayDate).collectLatest { stepEntity ->
                stepCount = stepEntity?.count ?: 0
            }
        }
    }

    fun addStep() {
        stepCount++
        viewModelScope.launch {
            repository.updateSteps(StepEntity(todayDate, stepCount))
        }
    }
}
