package com.example.cardgame.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.data.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class InventoryViewModel(private val repository: CardRepository) : ViewModel() {

    // Mendapatkan data kartu milik user secara real-time melalui Flow
    fun getMyCards(userId: String): Flow<List<CardEntity>> =
        repository.getMyCards(userId)

    // Menambah kartu baru (CREATE)
    fun addCard(card: CardEntity) {
        viewModelScope.launch {
            repository.addCard(card)
        }
    }

    // Menjual kartu ke Marketplace (Ubah Status)
    fun sellCardToMarketplace(card: CardEntity) {
        viewModelScope.launch {
            repository.sellCard(card)
        }
    }

    // Menghapus kartu dari koleksi
    fun deleteCard(card: CardEntity) {
        viewModelScope.launch {
            repository.deleteCard(card)
        }
    }
}