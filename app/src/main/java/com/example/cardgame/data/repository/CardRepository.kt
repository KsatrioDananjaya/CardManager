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