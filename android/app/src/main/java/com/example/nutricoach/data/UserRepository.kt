package com.example.nutricoach.data

import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    // User Profile
    val userProfile: Flow<UserEntity?> = userDao.getUserProfile()

    suspend fun saveUser(user: UserEntity) {
        userDao.upsertUser(user)
    }

    // Step Tracking
    fun getStepsForDate(date: String): Flow<StepEntity?> = userDao.getStepsForDate(date)

    suspend fun updateSteps(steps: StepEntity) {
        userDao.upsertSteps(steps)
    }

    fun getRecentSteps(): Flow<List<StepEntity>> = userDao.getRecentSteps()
}
