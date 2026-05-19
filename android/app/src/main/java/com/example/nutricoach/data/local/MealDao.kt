package com.example.nutricoach.data.local

import androidx.room.*
import com.example.nutricoach.data.model.Meal
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: Meal): Long

    @Query("UPDATE meals SET firestoreId = :firestoreId WHERE id = :id")
    suspend fun updateFirestoreId(id: Int, firestoreId: String)

    @Delete
    suspend fun deleteMeal(meal: Meal)

    @Query("SELECT * FROM meals WHERE firebaseUid = :firebaseUid ORDER BY date DESC")
    fun getAllMealsByUser(firebaseUid: String): Flow<List<Meal>>

    @Query("SELECT * FROM meals WHERE firebaseUid = :firebaseUid AND date = :date")
    fun getMealsByDate(firebaseUid: String, date: String): Flow<List<Meal>>

    @Query("SELECT SUM(calories) FROM meals WHERE firebaseUid = :firebaseUid AND date = :date")
    fun getTotalCaloriesByDate(firebaseUid: String, date: String): Flow<Int?>

    @Query("DELETE FROM meals WHERE firestoreId = :firestoreId")
    suspend fun deleteByFirestoreId(firestoreId: String)
}
