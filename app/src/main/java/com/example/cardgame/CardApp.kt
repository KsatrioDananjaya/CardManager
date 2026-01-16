package com.example.cardgame

import android.app.Application
import androidx.room.Room
import com.example.cardgame.data.local.AppDatabase
import com.example.cardgame.data.repository.CardRepository

class CardApp : Application() {
    // Inisialisasi database secara lazy
    val database by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "card_db").build()
    }
    val repository by lazy { CardRepository(database.cardDao(), database.userDao()) }
}