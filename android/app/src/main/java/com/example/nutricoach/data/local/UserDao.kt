package com.example.nutricoach.data.local

import androidx.room.*
import com.example.nutricoach.data.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE firebaseUid = :uid LIMIT 1")
    fun getUserByFirebaseUid(uid: String): Flow<User?>

    @Query("SELECT * FROM users WHERE firebaseUid = :uid LIMIT 1")
    suspend fun getUserByFirebaseUidOnce(uid: String): User?

    @Query("DELETE FROM users WHERE firebaseUid = :uid")
    suspend fun deleteUserByFirebaseUid(uid: String)
}
