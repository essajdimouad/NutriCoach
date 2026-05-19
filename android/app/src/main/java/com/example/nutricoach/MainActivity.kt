package com.example.nutricoach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutricoach.ui.navigation.AppNavigation
import com.example.nutricoach.ui.theme.NutriCoachTheme
import com.example.nutricoach.viewmodel.AuthViewModel
import com.example.nutricoach.viewmodel.FavoriteMealViewModel
import com.example.nutricoach.viewmodel.MealViewModel
import com.example.nutricoach.viewmodel.UserViewModel
import com.example.nutricoach.viewmodel.WaterViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriCoachTheme {
                val authViewModel: AuthViewModel = viewModel()
                val userViewModel: UserViewModel = viewModel()
                val mealViewModel: MealViewModel = viewModel()
                val waterViewModel: WaterViewModel = viewModel()
                val favoriteMealViewModel: FavoriteMealViewModel = viewModel()
                
                AppNavigation(
                    authViewModel = authViewModel,
                    userViewModel = userViewModel,
                    mealViewModel = mealViewModel,
                    waterViewModel = waterViewModel,
                    favoriteMealViewModel = favoriteMealViewModel
                )
            }
        }
    }
}
