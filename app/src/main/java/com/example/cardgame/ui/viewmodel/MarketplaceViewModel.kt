package com.example.cardgame.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.data.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MarketplaceViewModel(private val repository: CardRepository) : ViewModel() {

    // Ambil kartu yang BUKAN milik user ini, status PUBLIK, dan ada HARGAnya
    fun getMarketplaceCards(myUserId: String): Flow<List<CardEntity>> {
        return repository.getMarketplaceCards() // Fungsi ini ambil semua kartu publik
            .map { list ->
                list.filter { card ->
                    card.ownerId != myUserId && card.price > 0
                }
            }
    }

    // Fungsi Beli Kartu
    fun buyCard(card: CardEntity, newOwnerId: String) {
        viewModelScope.launch {
            // PERBAIKAN LOGIKA TRANSAKSI:
            val soldCard = card.copy(
                ownerId = newOwnerId, // 1. Pindah kepemilikan
                price = 0.0,          // 2. Reset harga (bukan lagi barang dagangan)
                isPublic = false,     // 3. Masuk ke private inventory
                isSold = false
            )
            repository.updateCard(soldCard)
        }
    }
}