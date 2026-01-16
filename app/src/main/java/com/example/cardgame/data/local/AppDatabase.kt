package com.example.cardgame.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.cardgame.data.model.CardEntity

@Database(entities = [CardEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun userDao(): UserDao
}