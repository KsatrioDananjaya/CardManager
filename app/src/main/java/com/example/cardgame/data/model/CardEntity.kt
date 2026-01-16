package com.example.cardgame.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String,
    val cardSet: String,
    val price: Double,
    val imageIndex: Int,
    val ownerId: String,
    val isPublic: Boolean = false,
    val isSold: Boolean = false,
    val purchaseTimestamp: Long? = null
)