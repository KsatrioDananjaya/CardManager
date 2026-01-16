package com.example.cardgame.data.repository

import com.example.cardgame.data.local.CardDao
import com.example.cardgame.data.local.UserDao
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.data.model.UserEntity


class CardRepository(private val cardDao: CardDao, private val userDao: UserDao) {

    // Mendapatkan kartu milik user sendiri
    fun getMyCards(userId: String) = cardDao.getMyInventory(userId)

    // Mendapatkan kartu yang ada di Marketplace
    fun getMarketplaceCards() = cardDao.getMarketplaceCards()

    suspend fun addCard(card: CardEntity) = cardDao.insertCard(card)

    suspend fun updateCard(card: CardEntity) = cardDao.updateCard(card)

    suspend fun deleteCard(card: CardEntity) = cardDao.deleteCard(card)

    suspend fun getCardById(id: Int): CardEntity? {
        return cardDao.getCardById(id)
    }

    // Logika Jual: Mengubah status agar muncul di Marketplace
    suspend fun sellCard(card: CardEntity) {
        val updatedCard = card.copy(
            isPublic = true, // Agar terlihat oleh orang lain
            isSold = false   // Masih tersedia untuk dibeli
        )
        cardDao.updateCard(updatedCard)
    }

    // Logika Beli: Mengaktifkan timer 5 menit
    suspend fun buyCard(card: CardEntity, newOwnerId: String) {
        val purchasedCard = card.copy(
            isSold = true,
            purchaseTimestamp = System.currentTimeMillis(),
            ownerId = newOwnerId // Berpindah kepemilikan setelah proses selesai
        )
        cardDao.updateCard(purchasedCard)
    }

    // Membersihkan kartu yang sudah lewat 5 menit (300.000 ms)
    suspend fun cleanExpiredCards() {
        cardDao.deleteExpiredCards(System.currentTimeMillis())
    }
    // --- LOGIKA AUTH ---
    suspend fun login(username: String, password: String): UserEntity? {
        return userDao.login(username, password)
    }

    suspend fun register(user: UserEntity): Boolean {
        // Cek dulu apakah username sudah ada
        val existingUser = userDao.getUserByUsername(user.username)
        if (existingUser != null) return false // Gagal, username terpakai

        userDao.register(user)
        return true // Berhasil
    }
}