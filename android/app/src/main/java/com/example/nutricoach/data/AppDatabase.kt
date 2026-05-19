package com.example.nutricoach.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [UserEntity::class, StepEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
