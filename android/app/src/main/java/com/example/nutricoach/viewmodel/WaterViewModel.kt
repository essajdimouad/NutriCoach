package com.example.nutricoach.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutricoach.data.local.AppDatabase
import com.example.nutricoach.data.model.WaterIntake
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.util.UUID

class WaterViewModel(application: Application) : AndroidViewModel(application) {
    private val waterDao = AppDatabase.getDatabase(application).waterDao()
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val tag = "NutriCoachWater"
    private var totalJob: Job? = null
    private var historyJob: Job? = null

    private val _todayWaterTotal = MutableStateFlow(0)
    val todayWaterTotal: StateFlow<Int> = _todayWaterTotal.asStateFlow()

    private val _waterHistory = MutableStateFlow<List<WaterIntake>>(emptyList())
    val waterHistory: StateFlow<List<WaterIntake>> = _waterHistory.asStateFlow()

    init {
        refreshData()
    }

    fun refreshData() {
        val uid = auth.currentUser?.uid ?: run {
            clearWaterState()
            return
        }
        val today = LocalDate.now().toString()

        totalJob?.cancel()
        historyJob?.cancel()

        totalJob = viewModelScope.launch {
            waterDao.getTodayWaterTotal(uid, today).collect { total ->
                _todayWaterTotal.value = total ?: 0
            }
        }

        historyJob = viewModelScope.launch {
            waterDao.getWaterHistory(uid).collect { entries ->
                _waterHistory.value = entries
                if (entries.isEmpty()) {
                    loadWaterFromFirestoreIfRoomEmpty(uid)
                }
            }
        }
    }

    fun loadTodayWater() = refreshData()

    fun clearWaterState() {
        totalJob?.cancel()
        historyJob?.cancel()
        totalJob = null
        historyJob = null
        _todayWaterTotal.value = 0
        _waterHistory.value = emptyList()
    }

    fun addWater(amountMl: Int) {
        val uid = auth.currentUser?.uid ?: return
        if (amountMl <= 0) return

        val waterIntake = WaterIntake(
            firebaseUid = uid,
            amountMl = amountMl,
            date = LocalDate.now().toString(),
            firestoreId = UUID.randomUUID().toString()
        )

        viewModelScope.launch {
            try {
                waterDao.insertWaterIntake(waterIntake)
                firestore.collection("users").document(uid)
                    .collection("water").document(waterIntake.firestoreId)
                    .set(waterIntake).await()
            } catch (e: Exception) {
                Log.e(tag, "Erreur lors de l'ajout d'eau", e)
            }
        }
    }

    fun deleteWaterEntry(waterIntake: WaterIntake) {
        val uid = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            try {
                waterDao.deleteWaterIntake(waterIntake)
                firestore.collection("users").document(uid)
                    .collection("water").document(waterIntake.firestoreId)
                    .delete().await()
            } catch (e: Exception) {
                Log.e(tag, "Erreur lors de la suppression d'eau", e)
            }
        }
    }

    private suspend fun loadWaterFromFirestoreIfRoomEmpty(uid: String) {
        try {
            val snapshot = firestore.collection("users").document(uid)
                .collection("water").get().await()

            snapshot.documents.mapNotNull { doc ->
                WaterIntake(
                    firebaseUid = uid,
                    amountMl = doc.getLong("amountMl")?.toInt() ?: 0,
                    date = doc.getString("date") ?: LocalDate.now().toString(),
                    firestoreId = doc.id
                )
            }.forEach { waterDao.insertWaterIntake(it) }
        } catch (e: Exception) {
            Log.e(tag, "Erreur lors du chargement Firestore de l'eau", e)
        }
    }
}
