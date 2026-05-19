package com.example.nutricoach.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 0 LIMIT 1")
    fun getUserProfile(): Flow<UserEntity?>

    @Upsert
    suspend fun upsertUser(user: UserEntity)

    // Step Tracking
    @Query("SELECT * FROM daily_steps WHERE date = :date LIMIT 1")
    fun getStepsForDate(date: String): Flow<StepEntity?>

    @Upsert
    suspend fun upsertSteps(steps: StepEntity)
    
    @Query("SELECT * FROM daily_steps ORDER BY date DESC LIMIT 7")
    fun getRecentSteps(): Flow<List<StepEntity>>
}
