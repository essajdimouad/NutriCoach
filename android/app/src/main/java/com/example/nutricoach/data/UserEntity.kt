package com.example.nutricoach.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserEntity(
    @PrimaryKey val id: Int = 0,
    val name: String,
    val weight: Double,
    val height: Double,
    val age: Int,
    val gender: String
)
