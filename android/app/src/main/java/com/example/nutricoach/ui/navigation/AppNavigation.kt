package com.example.nutricoach.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nutricoach.ui.screens.*
import com.example.nutricoach.viewmodel.AuthViewModel
import com.example.nutricoach.viewmodel.FavoriteMealViewModel
import com.example.nutricoach.viewmodel.MealViewModel
import com.example.nutricoach.viewmodel.UserViewModel
import com.example.nutricoach.viewmodel.WaterViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    userViewModel: UserViewModel,
    mealViewModel: MealViewModel,
    waterViewModel: WaterViewModel,
    favoriteMealViewModel: FavoriteMealViewModel
) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsState()

    NavHost(
        navController = navController, 
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(
                authViewModel = authViewModel,
                userViewModel = userViewModel,
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavigateToProfile = {
                    navController.navigate("profile") {
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate("dashboard") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                userViewModel = userViewModel,
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { profileExists ->
                    userViewModel.clearUserState()
                    mealViewModel.clearMealState()
                    waterViewModel.clearWaterState()
                    favoriteMealViewModel.clearFavoritesState()
                    userViewModel.loadCurrentUserProfile()
                    mealViewModel.loadMeals()
                    waterViewModel.loadTodayWater()
                    favoriteMealViewModel.loadFavorites()
                    val destination = if (profileExists) "dashboard" else "profile"
                    navController.navigate(destination) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { navController.navigate("login") },
                onRegisterSuccess = {
                    userViewModel.clearUserState()
                    mealViewModel.clearMealState()
                    waterViewModel.clearWaterState()
                    favoriteMealViewModel.clearFavoritesState()
                    navController.navigate("profile") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }

        composable("dashboard") {
            DashboardScreen(
                userViewModel = userViewModel,
                mealViewModel = mealViewModel,
                waterViewModel = waterViewModel,
                authViewModel = authViewModel,
                onNavigateToDashboard = {
                    navController.navigate("dashboard") {
                        popUpTo("dashboard") { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToAddMeal = { navController.navigate("add_meal") { launchSingleTop = true } },
                onNavigateToProfile = { navController.navigate("profile") { launchSingleTop = true } },
                onNavigateToHistory = { navController.navigate("history") { launchSingleTop = true } },
                onNavigateToStats = { navController.navigate("stats") { launchSingleTop = true } },
                onNavigateToWater = { navController.navigate("water") { launchSingleTop = true } },
                onNavigateToWeeklyReport = { navController.navigate("weekly_report") { launchSingleTop = true } },
                onNavigateToMap = { navController.navigate("map") { launchSingleTop = true } },
                onNavigateToChatbot = { navController.navigate("chatbot") { launchSingleTop = true } },
                onNavigateToFavorites = { navController.navigate("favorites") { launchSingleTop = true } },
                onLogout = {
                    userViewModel.clearUserState()
                    mealViewModel.clearMealState()
                    waterViewModel.clearWaterState()
                    favoriteMealViewModel.clearFavoritesState()
                    authViewModel.logout {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable("profile") {
            ProfileScreen(
                userViewModel = userViewModel,
                onNavigateToDashboard = {
                    navController.navigate("dashboard") {
                        popUpTo("profile") { inclusive = true }
                    }
                },
                onNavigateBack = { 
                    if (currentUser == null) {
                        navController.navigate("login") {
                            popUpTo("profile") { inclusive = true }
                        }
                    } else if (!navController.popBackStack()) {
                        navController.navigate("dashboard") {
                            popUpTo("profile") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("add_meal") {
            AddMealScreen(
                viewModel = mealViewModel,
                favoriteMealViewModel = favoriteMealViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("history") {
            MealHistoryScreen(
                viewModel = mealViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddMeal = { navController.navigate("add_meal") }
            )
        }

        composable("water") {
            WaterScreen(
                viewModel = waterViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("stats") {
            StatsScreen(
                userViewModel = userViewModel,
                mealViewModel = mealViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("weekly_report") {
            WeeklyReportScreen(
                mealViewModel = mealViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("map") {
            MapScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("chatbot") {
            ChatbotScreen(
                userViewModel = userViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("favorites") {
            FavoriteMealsScreen(
                viewModel = favoriteMealViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddMeal = { navController.navigate("add_meal") { launchSingleTop = true } }
            )
        }
    }
}
