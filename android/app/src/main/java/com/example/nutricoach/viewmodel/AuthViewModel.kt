package com.example.nutricoach.viewmodel

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Veuillez remplir tous les champs"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    _currentUser.value = auth.currentUser
                    Log.d("NutriCoachAuth", "Current UID: ${auth.currentUser?.uid}")
                    onSuccess()
                } else {
                    _errorMessage.value = task.exception?.localizedMessage ?: "Erreur de connexion"
                }
            }
    }

    fun register(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Veuillez remplir tous les champs"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    _currentUser.value = auth.currentUser
                    Log.d("NutriCoachAuth", "Current UID: ${auth.currentUser?.uid}")
                    onSuccess()
                } else {
                    _errorMessage.value = task.exception?.localizedMessage ?: "Erreur d'inscription"
                }
            }
    }

    fun logout(onSuccess: () -> Unit) {
        Log.d("NutriCoachAuth", "Current UID: ${auth.currentUser?.uid}")
        auth.signOut()
        _currentUser.value = null
        onSuccess()
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}
