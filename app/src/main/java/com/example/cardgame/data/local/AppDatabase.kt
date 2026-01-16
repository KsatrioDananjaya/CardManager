package com.example.cardgame.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.data.model.UserEntity

@Database(entities = [CardEntity::class, UserEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cardDao(): CardDao
    abstract fun userDao(): UserDao
}