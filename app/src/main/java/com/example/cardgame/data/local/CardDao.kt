package com.example.cardgame.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.cardgame.data.model.CardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    // Ambil kartu milik user yang sedang login
    @Query("SELECT * FROM cards WHERE ownerId = :userId AND isSold = 0")
    fun getMyInventory(userId: String): Flow<List<CardEntity>>

    // Ambil kartu publik untuk Marketplace
    @Query("SELECT * FROM cards WHERE isPublic = 1 OR isSold = 1")
    fun getMarketplaceCards(): Flow<List<CardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CardEntity)

    @Update
    suspend fun updateCard(card: CardEntity)

    @Delete
    suspend fun deleteCard(card: CardEntity)

    // Fungsi khusus untuk menghapus kartu yang sudah 5 menit terbeli
    @Query("DELETE FROM cards WHERE isSold = 1 AND :currentTime - purchaseTimestamp >= 300000")
    suspend fun deleteExpiredCards(currentTime: Long)

    @Query("SELECT * FROM cards WHERE id = :id LIMIT 1")
    suspend fun getCardById(id: Int): CardEntity?
}