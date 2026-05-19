package com.example.nutricoach.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.nutricoach.ui.screens.bmi.BmiScreen
import com.example.nutricoach.ui.screens.bmi.BmiViewModel
import com.example.nutricoach.ui.screens.maps.MapsScreen
import com.example.nutricoach.ui.screens.tracker.StepTrackerScreen
import com.example.nutricoach.ui.screens.tracker.StepViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    bmiViewModel: BmiViewModel,
    stepViewModel: StepViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Bmi.route,
        modifier = modifier
    ) {
        composable(Screen.Bmi.route) {
            BmiScreen(viewModel = bmiViewModel)
        }
        
        composable(Screen.Tracker.route) {
            StepTrackerScreen(viewModel = stepViewModel)
        }
        
        composable(Screen.Maps.route) {
            MapsScreen()
        }
    }
}

@Composable
fun PlaceholderScreen(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text)
    }
}
