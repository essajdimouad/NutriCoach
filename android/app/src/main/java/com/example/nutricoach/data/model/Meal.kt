package com.example.nutricoach.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "meals")
data class Meal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val firestoreId: String = UUID.randomUUID().toString(),
    val firebaseUid: String,
    val name: String,
    val type: String, // Petit-déjeuner, Déjeuner, Dîner, Snack
    val calories: Int,
    val proteins: Double,
    val carbs: Double,
    val fats: Double,
    val date: String // Format: yyyy-MM-dd
)
