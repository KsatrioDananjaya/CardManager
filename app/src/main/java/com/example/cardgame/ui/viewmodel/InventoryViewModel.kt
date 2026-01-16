package com.example.cardgame.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.data.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class InventoryViewModel(private val repository: CardRepository) : ViewModel() {

    fun getMyCards(userId: String): Flow<List<CardEntity>> =
        repository.getMyCards(userId)
    // Pastikan di DAO query-nya: SELECT * FROM cards WHERE ownerId = :userId
    suspend fun getCardById(id: Int): CardEntity? {
        return repository.getCardById(id)
    }


    fun setPriceAndSell(card: CardEntity, price: Double) {
        viewModelScope.launch {
            val updatedCard = card.copy(price = price, isSold = false) // isSold false karena baru dipajang
            repository.updateCard(updatedCard)
        }
    }

    fun saveCard(
        id: Int = 0,
        name: String,
        description: String,
        isPublic: Boolean,
        ownerId: String,
        imageIndex: Int
    ) {
        viewModelScope.launch {
            if (id == 0) {
                val newCard = CardEntity(
                    name = name,
                    description = description,
                    isPublic = isPublic,
                    ownerId = ownerId,
                    imageIndex = imageIndex,
                    cardSet = listOf("Base Set", "Expansion 1", "Promo").random(),
                    price = 0.0 // Harga awal 0.0 sesuai permintaan
                )
                repository.addCard(newCard)
            } else {
                val oldCard = repository.getCardById(id)
                if (oldCard != null) {
                    val updatedCard = oldCard.copy(
                        name = name,
                        description = description,
                        isPublic = isPublic,
                        imageIndex = imageIndex
                    )
                    repository.updateCard(updatedCard)
                }
            }
        }
    }

    fun deleteCard(card: CardEntity) {
        viewModelScope.launch { repository.deleteCard(card) }
    }
    // Fungsi untuk mengambil kartu publik milik user untuk dipajang di Dashboard
    fun getMyPublicCards(userId: String): Flow<List<CardEntity>> =
        repository.getMyCards(userId).map { list ->
            list.filter { it.isPublic }
        }


    // Menjual kartu (mengubah status jadi public)
    fun sellCard(card: CardEntity) {
        viewModelScope.launch {
            repository.sellCard(card)
        }
    }
}