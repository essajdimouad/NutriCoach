package com.example.nutricoach.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nutricoach.data.model.FavoriteMeal
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMealDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteMeal(favoriteMeal: FavoriteMeal)

    @Delete
    suspend fun deleteFavoriteMeal(favoriteMeal: FavoriteMeal)

    @Query("SELECT * FROM favorite_meals WHERE firebaseUid = :firebaseUid ORDER BY name ASC")
    fun getFavoriteMealsByUser(firebaseUid: String): Flow<List<FavoriteMeal>>

    @Query("SELECT * FROM favorite_meals WHERE firebaseUid = :firebaseUid AND name = :name LIMIT 1")
    suspend fun getFavoriteMealByName(firebaseUid: String, name: String): FavoriteMeal?
}
