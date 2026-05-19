package com.example.nutricoach

import com.example.nutricoach.viewmodel.UserViewModel
import android.app.Application
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito.mock

class NutritionMathTest {

    @Test
    fun testImcCalculation() {
        val application = mock(Application::class.java)
        val viewModel = UserViewModel(application)
        
        val weight = 70f
        val height = 175f
        val expectedImc = 70f / (1.75f * 1.75f)
        
        val actualImc = viewModel.calculateImc(weight, height)
        assertEquals(expectedImc, actualImc, 0.01f)
    }
}
