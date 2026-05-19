package com.example.nutricoach.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutricoach.data.local.AppDatabase
import com.example.nutricoach.data.model.Meal
import com.example.nutricoach.data.remote.BackendRepository
import com.example.nutricoach.data.remote.MealCreateRequestDto
import com.example.nutricoach.data.remote.MealResponseDto
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.util.UUID

class MealViewModel(application: Application) : AndroidViewModel(application) {
    private val mealDao = AppDatabase.getDatabase(application).mealDao()
    private val auth = FirebaseAuth.getInstance()
    private val backendRepository = BackendRepository()
    private val TAG = "NutriCoachMeal"
    private var todayMealsJob: Job? = null
    private var allMealsJob: Job? = null

    private val _todayMeals = MutableStateFlow<List<Meal>>(emptyList())
    val todayMeals: StateFlow<List<Meal>> = _todayMeals.asStateFlow()

    private val _allMeals = MutableStateFlow<List<Meal>>(emptyList())
    val allMeals: StateFlow<List<Meal>> = _allMeals.asStateFlow()
    val meals: StateFlow<List<Meal>> = allMeals

    init {
        loadMeals()
    }

    fun loadMeals() = refreshData()

    fun refreshData() {
        val uid = auth.currentUser?.uid ?: run {
            clearMealState()
            return
        }
        val today = LocalDate.now().toString()

        todayMealsJob?.cancel()
        allMealsJob?.cancel()

        todayMealsJob = viewModelScope.launch {
            mealDao.getMealsByDate(uid, today).collect { meals ->
                _todayMeals.value = meals
            }
        }

        allMealsJob = viewModelScope.launch {
            mealDao.getAllMealsByUser(uid).collect { meals ->
                _allMeals.value = meals
                Log.d(TAG, "Loaded meals count: ${meals.size}")
                Log.d(TAG, "Loaded meals for UID: $uid count=${meals.size}")
            }
        }

        viewModelScope.launch {
            syncMealsFromBackend(uid)
        }
    }

    fun addMeal(
        name: String,
        type: String,
        calories: Int,
        proteins: Double,
        carbs: Double,
        fats: Double,
        onSaved: (() -> Unit)? = null
    ) {
        val uid = auth.currentUser?.uid ?: return
        loadMeals()
        val cleanName = name.trim().ifBlank { "Repas détecté" }
        val cleanType = type.trim().ifBlank { "Déjeuner" }
        val today = LocalDate.now().toString()
        val meal = Meal(
            firestoreId = UUID.randomUUID().toString(),
            firebaseUid = uid,
            name = cleanName,
            type = cleanType,
            calories = calories.coerceAtLeast(0),
            proteins = proteins.coerceAtLeast(0.0),
            carbs = carbs.coerceAtLeast(0.0),
            fats = fats.coerceAtLeast(0.0),
            date = today
        )

        viewModelScope.launch {
            try {
                Log.d(TAG, "Saving scanned meal: $meal")
                Log.d(TAG, "Saving meal: $meal")
                val localId = mealDao.insertMeal(meal).toInt()
                Log.d(TAG, "Meal saved to Room")
                Log.d(TAG, "Meal added, refreshing dashboard totals")
                onSaved?.invoke()

                val token = getFirebaseIdToken() ?: return@launch
                val backendMeal = backendRepository.addMealToBackend(
                    token = token,
                    meal = meal.toCreateRequestDto()
                )
                mealDao.updateFirestoreId(localId, backendMeal.mealId)
                Log.d(TAG, "Meal saved to backend: ${backendMeal.mealId}")
            } catch (e: Exception) {
                Log.e(TAG, "Meal backend sync failed; keeping local Room meal", e)
            }
        }
    }

    fun deleteMeal(meal: Meal) {
        val uid = auth.currentUser?.uid ?: return
        if (meal.firebaseUid != uid) return

        viewModelScope.launch {
            try {
                mealDao.deleteMeal(meal)
                Log.d(TAG, "Meal deleted from Room: ${meal.firestoreId}")

                if (meal.firestoreId.isBlank()) {
                    Log.w(TAG, "Skipping backend delete because firestoreId is blank")
                    return@launch
                }
                val token = getFirebaseIdToken() ?: return@launch
                backendRepository.deleteMealFromBackend(token = token, mealId = meal.firestoreId)
                Log.d(TAG, "Meal deleted from backend: ${meal.firestoreId}")
            } catch (e: Exception) {
                Log.e(TAG, "Meal backend delete failed", e)
            }
        }
    }

    fun syncMealsToFirestore() {
        viewModelScope.launch {
            syncMealsFromBackend(auth.currentUser?.uid ?: return@launch)
        }
    }

    fun clearMealState() {
        todayMealsJob?.cancel()
        allMealsJob?.cancel()
        todayMealsJob = null
        allMealsJob = null
        _todayMeals.value = emptyList()
        _allMeals.value = emptyList()
    }

    private suspend fun syncMealsFromBackend(uid: String) {
        try {
            val token = getFirebaseIdToken() ?: return
            val backendMeals = backendRepository.getMealsFromBackend(token)
            backendMeals.forEach { mealDto ->
                mealDao.deleteByFirestoreId(mealDto.mealId)
                mealDao.insertMeal(mealDto.toMeal(uid))
            }
            Log.d(TAG, "Synced backend meals count: ${backendMeals.size}")
        } catch (e: Exception) {
            Log.e(TAG, "Meal backend load failed; using Room cache", e)
        }
    }

    private suspend fun getFirebaseIdToken(): String? {
        return auth.currentUser?.getIdToken(false)?.await()?.token
    }

    private fun Meal.toCreateRequestDto(): MealCreateRequestDto {
        return MealCreateRequestDto(
            name = name,
            type = type,
            calories = calories,
            proteins = proteins,
            carbs = carbs,
            fats = fats,
            date = date
        )
    }

    private fun MealResponseDto.toMeal(uid: String): Meal {
        return Meal(
            firestoreId = mealId.ifBlank { UUID.randomUUID().toString() },
            firebaseUid = uid,
            name = name.ifBlank { "Repas détecté" },
            type = type.ifBlank { "Déjeuner" },
            calories = calories.coerceAtLeast(0),
            proteins = proteins.coerceAtLeast(0.0),
            carbs = carbs.coerceAtLeast(0.0),
            fats = fats.coerceAtLeast(0.0),
            date = date.ifBlank { LocalDate.now().toString() }
        )
    }

    val totalCaloriesToday: Flow<Int> = _todayMeals.map { meals ->
        meals.sumOf { it.calories }
    }

    val totalProteinsToday: Flow<Double> = _todayMeals.map { meals ->
        meals.sumOf { it.proteins }
    }

    val totalCarbsToday: Flow<Double> = _todayMeals.map { meals ->
        meals.sumOf { it.carbs }
    }

    val totalFatsToday: Flow<Double> = _todayMeals.map { meals ->
        meals.sumOf { it.fats }
    }
}
