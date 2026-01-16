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
            // Pindahkan kepemilikan ke pembeli
            // Reset status jual (harga jadi 0, public jadi false atau tetap true tergantung desain)
            // Di sini kita pakai logika sederhana: Pindah owner, reset harga jadi 0 (masuk inventory pembeli)
            val soldCard = card.copy(
                ownerId = newOwnerId,
                price = 0.0, // Reset harga setelah terbeli
                isPublic = false, // Masuk ke private inventory pembeli
                isSold = true // Menandakan baru saja terjual (opsional)
            )
            repository.updateCard(soldCard)
        }
    }
}