package com.example.nutricoach.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Bmi : Screen("bmi", "IMC", Icons.Default.Person)
    object Tracker : Screen("tracker", "Pas", Icons.Default.Home)
    object Maps : Screen("maps", "Parcours", Icons.Default.LocationOn)
}

val bottomNavItems = listOf(
    Screen.Bmi,
    Screen.Tracker,
    Screen.Maps
)
