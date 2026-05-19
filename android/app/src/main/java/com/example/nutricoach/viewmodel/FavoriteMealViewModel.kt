package com.example.nutricoach.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutricoach.data.local.AppDatabase
import com.example.nutricoach.data.model.FavoriteMeal
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FavoriteMealViewModel(application: Application) : AndroidViewModel(application) {
    private val favoriteMealDao = AppDatabase.getDatabase(application).favoriteMealDao()
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val tag = "NutriCoachFavorites"
    private var favoritesJob: Job? = null

    private val _favoriteMeals = MutableStateFlow<List<FavoriteMeal>>(emptyList())
    val favoriteMeals: StateFlow<List<FavoriteMeal>> = _favoriteMeals.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        val uid = auth.currentUser?.uid ?: run {
            clearFavoritesState()
            return
        }
        favoritesJob?.cancel()
        favoritesJob = viewModelScope.launch {
            favoriteMealDao.getFavoriteMealsByUser(uid).collect { favorites ->
                _favoriteMeals.value = favorites
                if (favorites.isEmpty()) {
                    loadFavoritesFromFirestoreIfRoomEmpty(uid)
                }
            }
        }
    }

    fun clearFavoritesState() {
        favoritesJob?.cancel()
        favoritesJob = null
        _favoriteMeals.value = emptyList()
        _errorMessage.value = null
    }

    fun addFavoriteMeal(
        name: String,
        type: String,
        calories: Int,
        proteins: Double,
        carbs: Double,
        fats: Double
    ) {
        val uid = auth.currentUser?.uid ?: return
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            _errorMessage.value = "Nom du favori obligatoire"
            return
        }

        viewModelScope.launch {
            try {
                val existing = favoriteMealDao.getFavoriteMealByName(uid, cleanName)
                if (existing != null) {
                    _errorMessage.value = "Ce repas est deja dans les favoris"
                    return@launch
                }

                val favoriteMeal = FavoriteMeal(
                    firebaseUid = uid,
                    firestoreId = UUID.randomUUID().toString(),
                    name = cleanName,
                    type = type,
                    calories = calories,
                    proteins = proteins,
                    carbs = carbs,
                    fats = fats
                )
                favoriteMealDao.insertFavoriteMeal(favoriteMeal)
                firestore.collection("users").document(uid)
                    .collection("favoriteMeals").document(favoriteMeal.firestoreId)
                    .set(favoriteMeal).await()
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Impossible d'ajouter le favori"
                Log.e(tag, "Erreur ajout favori", e)
            }
        }
    }

    fun deleteFavoriteMeal(favoriteMeal: FavoriteMeal) {
        val uid = auth.currentUser?.uid ?: return
        if (favoriteMeal.firebaseUid != uid) return

        viewModelScope.launch {
            try {
                favoriteMealDao.deleteFavoriteMeal(favoriteMeal)
                firestore.collection("users").document(uid)
                    .collection("favoriteMeals").document(favoriteMeal.firestoreId)
                    .delete().await()
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Impossible de supprimer le favori"
                Log.e(tag, "Erreur suppression favori", e)
            }
        }
    }

    private suspend fun loadFavoritesFromFirestoreIfRoomEmpty(uid: String) {
        try {
            val snapshot = firestore.collection("users").document(uid)
                .collection("favoriteMeals").get().await()

            snapshot.documents.mapNotNull { doc ->
                FavoriteMeal(
                    firebaseUid = uid,
                    firestoreId = doc.id,
                    name = doc.getString("name") ?: "",
                    type = doc.getString("type") ?: "",
                    calories = doc.getLong("calories")?.toInt() ?: 0,
                    proteins = doc.getDouble("proteins") ?: 0.0,
                    carbs = doc.getDouble("carbs") ?: 0.0,
                    fats = doc.getDouble("fats") ?: 0.0
                )
            }.forEach { favoriteMealDao.insertFavoriteMeal(it) }
        } catch (e: Exception) {
            Log.e(tag, "Erreur chargement favoris Firestore", e)
        }
    }
}
