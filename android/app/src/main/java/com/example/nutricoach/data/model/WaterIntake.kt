package com.example.nutricoach.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "water_intakes")
data class WaterIntake(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val firebaseUid: String,
    val amountMl: Int,
    val date: String,
    val firestoreId: String = UUID.randomUUID().toString()
)
