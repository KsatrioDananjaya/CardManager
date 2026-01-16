package com.example.cardgame.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.data.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class InventoryViewModel(private val repository: CardRepository) : ViewModel() {

    fun getMyCards(userId: String): Flow<List<CardEntity>> = repository.getMyCards(userId)

    suspend fun getCardById(id: Int): CardEntity? {
        return repository.getCardById(id)
    }

    // Fungsi Gabungan: Tambah Baru atau Update
    fun saveCard(
        id: Int = 0, // 0 artinya baru, >0 artinya update
        name: String,
        description: String,
        isPublic: Boolean,
        ownerId: String,
        // Data yang tidak diedit user (di-pass dari existing atau generate baru)
        imageIndex: Int? = null,
        cardSet: String? = null,
        price: Double? = null
    ) {
        viewModelScope.launch {
            if (id == 0) {
                // --- LOGIKA TAMBAH BARU (CREATE) ---
                val newCard = CardEntity(
                    name = name,
                    description = description,
                    isPublic = isPublic,
                    ownerId = ownerId,
                    // Randomizer (User tidak bisa edit ini)
                    imageIndex = (0..4).random(),
                    cardSet = listOf("Base Set", "Expansion 1", "Promo").random(),
                    price = (1000..100000).random().toDouble()
                )
                repository.addCard(newCard)
            } else {
                // --- LOGIKA EDIT (UPDATE) ---
                // Kita butuh data lama untuk imageIndex, price, dll agar tidak berubah
                val oldCard = repository.getCardById(id)
                if (oldCard != null) {
                    val updatedCard = oldCard.copy(
                        name = name,
                        description = description,
                        isPublic = isPublic
                    )
                    repository.updateCard(updatedCard)
                }
            }
        }
    }

    fun deleteCard(card: CardEntity) {
        viewModelScope.launch { repository.deleteCard(card) }
    }

    // Menjual kartu (mengubah status jadi public)
    fun sellCard(card: CardEntity) {
        viewModelScope.launch {
            repository.sellCard(card)
        }
    }
}