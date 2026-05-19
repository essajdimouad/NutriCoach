package com.example.nutricoach.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nutricoach.data.model.WaterIntake
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterIntake(waterIntake: WaterIntake)

    @Delete
    suspend fun deleteWaterIntake(waterIntake: WaterIntake)

    @Query("SELECT * FROM water_intakes WHERE firebaseUid = :firebaseUid ORDER BY date DESC, id DESC")
    fun getWaterHistory(firebaseUid: String): Flow<List<WaterIntake>>

    @Query("SELECT * FROM water_intakes WHERE firebaseUid = :firebaseUid AND date = :date ORDER BY id DESC")
    fun getWaterByDate(firebaseUid: String, date: String): Flow<List<WaterIntake>>

    @Query("SELECT SUM(amountMl) FROM water_intakes WHERE firebaseUid = :firebaseUid AND date = :date")
    fun getTodayWaterTotal(firebaseUid: String, date: String): Flow<Int?>
}
