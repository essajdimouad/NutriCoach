package com.example.nutricoach.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "favorite_meals")
data class FavoriteMeal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val firebaseUid: String,
    val firestoreId: String = UUID.randomUUID().toString(),
    val name: String,
    val type: String,
    val calories: Int,
    val proteins: Double,
    val carbs: Double,
    val fats: Double
)
