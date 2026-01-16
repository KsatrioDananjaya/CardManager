package com.example.cardgame.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.data.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class InventoryViewModel(private val repository: CardRepository) : ViewModel() {

    // Mengambil daftar kartu milik user tertentu
    fun getMyCards(userId: String): Flow<List<CardEntity>> =
        repository.getMyCards(userId)

    fun addDummyCard(userId: String) {
        viewModelScope.launch {
            val newCard = CardEntity(
                name = "Monster #${(1..100).random()}",
                cardSet = listOf("Base Set", "Expansion 1", "Promo").random(),
                price = (1000..100000).random().toDouble(),
                imageIndex = (0..4).random(), // <--- LOGIKA ACAK (Pilih angka 0 s/d 4)
                ownerId = userId
            )
            repository.addCard(newCard)
        }
    }

    // Menjual kartu (mengubah status jadi public)
    fun sellCard(card: CardEntity) {
        viewModelScope.launch {
            repository.sellCard(card)
        }
    }

    // Menghapus kartu
    fun deleteCard(card: CardEntity) {
        viewModelScope.launch {
            repository.deleteCard(card)
        }
    }
}