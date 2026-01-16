package com.example.cardgame.ui.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardgame.R
import com.example.cardgame.ui.viewmodel.AuthViewModel
import com.example.cardgame.ui.viewmodel.LoginState

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    // State lokal untuk input teks
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Mengambil context untuk menampilkan Toast
    val context = LocalContext.current
    // Mengamati status login dari ViewModel
    val loginState by viewModel.loginStatus.collectAsState()

    var isUsernameEmpty by remember { mutableStateOf(false) }
    var isPasswordEmpty by remember { mutableStateOf(false) }
    var isLoginError by remember { mutableStateOf(false) } // Salah password/user

    // Reset error saat user mengetik
    fun onUsernameChange(newVal: String) {
        username = newVal
        isUsernameEmpty = false
        isLoginError = false
    }

    fun onPasswordChange(newVal: String) {
        password = newVal
        isPasswordEmpty = false
        isLoginError = false
    }

    // Efek samping (Side Effect) saat status berubah
    LaunchedEffect(loginState) {
        when (loginState) {
            is LoginState.Success -> {
                val user = (loginState as LoginState.Success).user
                onLoginSuccess(user.id.toString(), user.username)
                viewModel.resetState()
            }
            is LoginState.Error -> {
                // Jika ViewModel return error (salah pass/user)
                isLoginError = true
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.title_login), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        // --- USERNAME FIELD ---
        OutlinedTextField(
            value = username,
            onValueChange = { onUsernameChange(it) },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            isError = isUsernameEmpty || isLoginError, // Merah jika kosong ATAU salah login
            supportingText = {
                if (isUsernameEmpty) {
                    Text("Jangan kosongkan!", color = MaterialTheme.colorScheme.error)
                } else if (isLoginError) {
                    Text("User atau Password salah", color = MaterialTheme.colorScheme.error)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // --- PASSWORD FIELD ---
        OutlinedTextField(
            value = password,
            onValueChange = { onPasswordChange(it) },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            isError = isPasswordEmpty || isLoginError,
            supportingText = {
                if (isPasswordEmpty) {
                    Text("Jangan kosongkan!", color = MaterialTheme.colorScheme.error)
                }
            }
        )

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_large)))

        // Tombol Login
        Button(
            onClick = {
                // 1. Validasi Input Kosong
                isUsernameEmpty = username.isBlank()
                isPasswordEmpty = password.isBlank()

                // 2. Jika tidak ada yang kosong, baru coba Login
                if (!isUsernameEmpty && !isPasswordEmpty) {
                    viewModel.login(username, password)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = loginState !is LoginState.Loading
        ) {
            if (loginState is LoginState.Loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
            } else {
                Text("Login")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- TAMBAHAN TEXT DI BAWAH ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Belum punya akun? ", fontSize = 14.sp)
            Text(
                text = "Registrasi disini",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onNavigateToRegister() } // Aksi pindah halaman
            )
        }
    }
}