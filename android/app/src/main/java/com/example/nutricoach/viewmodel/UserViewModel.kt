package com.example.nutricoach.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutricoach.data.local.AppDatabase
import com.example.nutricoach.data.model.User
import com.example.nutricoach.data.remote.BackendRepository
import com.example.nutricoach.data.remote.ProfileRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao = AppDatabase.getDatabase(application).userDao()
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val backendRepository = BackendRepository()
    private val TAG = "NutriCoachUser"
    private var userJob: Job? = null

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    init {
        loadCurrentUserProfile()
    }

    fun loadCurrentUserProfile() {
        val uid = auth.currentUser?.uid ?: run {
            clearUserState()
            return
        }
        Log.d("NutriCoachAuth", "Current UID: $uid")
        userJob?.cancel()
        _user.value = null
        userJob = viewModelScope.launch {
            userDao.getUserByFirebaseUid(uid).collect { localUser ->
                _user.value = localUser
                Log.d(TAG, "Loaded user for UID: $uid -> $localUser")
                if (localUser == null) {
                    loadUserFromFirestoreIfRoomEmpty(uid)
                }
            }
        }
    }

    private suspend fun loadUserFromFirestoreIfRoomEmpty(uid: String) {
        try {
            val doc = firestore.collection("users").document(uid).get().await()
            if (doc.exists()) {
                val firestoreUser = User(
                    firebaseUid = uid,
                    name = doc.getString("name") ?: "",
                    age = doc.getLong("age")?.toInt() ?: 0,
                    weight = doc.getDouble("weight") ?: 0.0,
                    height = doc.getDouble("height") ?: 0.0,
                    goal = doc.getString("goal") ?: "",
                    activityLevel = doc.getString("activityLevel") ?: "",
                    dailyCaloriesTarget = doc.getLong("dailyCaloriesTarget")?.toInt() ?: 2000,
                    bmi = doc.getDouble("bmi") ?: 0.0,
                    bmiCategory = doc.getString("bmiCategory") ?: ""
                )
                userDao.deleteUserByFirebaseUid(uid)
                userDao.insertUser(firestoreUser)
                _user.value = firestoreUser
                Log.d(TAG, "Profil restauré depuis Firestore pour $uid")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur chargement Firestore User", e)
        }
    }

    suspend fun checkProfileCompletedSync(): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        Log.d("NutriCoachAuth", "Current UID: $uid")
        val user = userDao.getUserByFirebaseUidOnce(uid)
        if (user != null) {
            Log.d(TAG, "Loaded user for UID: $uid -> $user")
            return true
        }
        loadUserFromFirestoreIfRoomEmpty(uid)
        return userDao.getUserByFirebaseUidOnce(uid) != null
    }

    fun clearUserState() {
        userJob?.cancel()
        userJob = null
        _user.value = null
    }

    fun saveUserProfile(
        name: String,
        age: Int,
        weight: Double,
        height: Double,
        goal: String,
        activityLevel: String,
        onSuccess: () -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            try {
                val localBmi = calculateBMI(weight, height)
                val localTarget = calculateDailyCalories(age, weight, height, goal, activityLevel)
                val localBmiCategory = getBmiCategory(localBmi)
                val profileResult = backendRepository.calculateProfile(
                    ProfileRequest(
                        age = age,
                        weight = weight,
                        height = height,
                        goal = goal,
                        activityLevel = activityLevel
                    )
                ).getOrNull()

                val user = User(
                    firebaseUid = uid,
                    name = name,
                    age = age,
                    weight = weight,
                    height = height,
                    goal = goal,
                    activityLevel = activityLevel,
                    dailyCaloriesTarget = profileResult?.dailyCalories ?: localTarget,
                    bmi = profileResult?.bmi ?: localBmi,
                    bmiCategory = profileResult?.bmiCategory ?: localBmiCategory
                )

                userDao.deleteUserByFirebaseUid(uid)
                userDao.insertUser(user)
                _user.value = user
                syncUserToFirestore(user)
                onSuccess()
            } catch (e: Exception) {
                Log.e(TAG, "Erreur lors de la sauvegarde du profil", e)
            }
        }
    }

    private suspend fun syncUserToFirestore(user: User) {
        try {
            firestore.collection("users").document(user.firebaseUid).set(user).await()
            Log.d(TAG, "Profil synchronisé sur Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur synchronisation Firestore User", e)
        }
    }

    fun calculateBMI(weight: Double, heightCm: Double): Double {
        if (heightCm <= 0) return 0.0
        val heightM = heightCm / 100.0
        return weight / (heightM * heightM)
    }

    fun calculateDailyCalories(
        age: Int,
        weight: Double,
        heightCm: Double,
        goal: String,
        activityLevel: String
    ): Int {
        val bmr = (10.0 * weight) + (6.25 * heightCm) - (5.0 * age) + 5.0
        val multiplier = when (activityLevel) {
            "Faible" -> 1.2
            "Moyen" -> 1.55
            "Élevé", "Elevé" -> 1.75
            else -> 1.2
        }
        var total = bmr * multiplier
        when (goal) {
            "Perte de poids" -> total -= 500.0
            "Prise de masse" -> total += 500.0
        }
        return total.toInt()
    }

    fun getBmiCategory(bmi: Double): String {
        return when {
            bmi == 0.0 -> "-"
            bmi < 18.5 -> "Insuffisance pondérale"
            bmi < 25.0 -> "Normal"
            bmi < 30.0 -> "Surpoids"
            else -> "Obésité"
        }
    }
}
