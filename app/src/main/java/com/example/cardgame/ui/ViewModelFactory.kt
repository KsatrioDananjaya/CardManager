package com.example.cardgame.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cardgame.data.repository.CardRepository
import com.example.cardgame.ui.viewmodel.AuthViewModel
import com.example.cardgame.ui.viewmodel.InventoryViewModel
import com.example.cardgame.ui.viewmodel.MarketplaceViewModel

class ViewModelFactory(private val repository: CardRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Cek apakah ViewModel yang diminta adalah AuthViewModel
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository) as T
        }
        else if (modelClass.isAssignableFrom(InventoryViewModel::class.java)) {
            return InventoryViewModel(repository) as T
        }
        else if (modelClass.isAssignableFrom(MarketplaceViewModel::class.java)) {
            return MarketplaceViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
    }
}