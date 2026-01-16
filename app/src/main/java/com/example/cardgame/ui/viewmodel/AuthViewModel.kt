package com.example.cardgame.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardgame.data.model.UserEntity
import com.example.cardgame.data.repository.CardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: CardRepository) : ViewModel() {

    // State untuk menampung input user
    private val _loginStatus = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginStatus: StateFlow<LoginState> = _loginStatus

    // Fungsi Login
    fun login(username: String, pass: String) {
        viewModelScope.launch {
            _loginStatus.value = LoginState.Loading
            try {
                val user = repository.login(username, pass)
                if (user != null) {
                    // UBAH BARIS INI: Kirim object user ke state Success
                    _loginStatus.value = LoginState.Success(user)
                } else {
                    _loginStatus.value = LoginState.Error("Username atau Password salah")
                }
            } catch (e: Exception) {
                _loginStatus.value = LoginState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    // Fungsi Register
    fun register(username: String, pass: String) {
        viewModelScope.launch {
            _loginStatus.value = LoginState.Loading
            val isSuccess = repository.register(UserEntity(username = username, password = pass))
            if (isSuccess) {
                // Auto login setelah register berhasil, atau suruh login manual
                _loginStatus.value = LoginState.SuccessRegister
            } else {
                _loginStatus.value = LoginState.Error("Username sudah dipakai")
            }
        }
    }

    // Reset state jika pindah halaman
    fun resetState() {
        _loginStatus.value = LoginState.Idle
    }
}

// Sealed class untuk mempermudah pengecekan status di UI
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()

    // UBAH BARIS INI: Tambahkan parameter 'user'
    data class Success(val user: UserEntity) : LoginState()

    object SuccessRegister : LoginState() // Register tetap object biasa
    data class Error(val message: String) : LoginState()
}