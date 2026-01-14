package com.example.cardgame.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val cardSet: String,
    val price: Double,
    val ownerId: String, // Untuk membedakan kartu milik siapa
    val isPublic: Boolean = false, // Untuk Visibilitas
    val isSold: Boolean = false, // Untuk status "Terbeli" di Marketplace
    val purchaseTimestamp: Long? = null // Untuk menghitung countdown 5 menit
)