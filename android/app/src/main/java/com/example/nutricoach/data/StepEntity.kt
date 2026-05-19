package com.example.nutricoach.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_steps")
data class StepEntity(
    @PrimaryKey val date: String, // Format "yyyy-MM-dd"
    val count: Int
)
