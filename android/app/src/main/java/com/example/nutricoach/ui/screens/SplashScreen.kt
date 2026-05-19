package com.example.nutricoach.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.nutricoach.viewmodel.AuthViewModel
import com.example.nutricoach.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun SplashScreen(
    authViewModel: AuthViewModel,
    userViewModel: UserViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val currentUser = FirebaseAuth.getInstance().currentUser

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            onNavigateToLogin()
        } else {
            val profileExists = userViewModel.checkProfileCompletedSync()
            if (profileExists) {
                onNavigateToDashboard()
            } else {
                onNavigateToProfile()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
