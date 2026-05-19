package com.example.nutricoach.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val firebaseUid: String,
    val name: String,
    val age: Int,
    val weight: Double,
    val height: Double,
    val goal: String,
    val activityLevel: String,
    val dailyCaloriesTarget: Int,
    val bmi: Double = 0.0,
    val bmiCategory: String = ""
)
