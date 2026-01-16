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
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit, // Callback saat berhasil daftar
    onNavigateToLogin: () -> Unit
    ) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var isUsernameEmpty by remember { mutableStateOf(false) }
    var isPasswordEmpty by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val loginState by viewModel.loginStatus.collectAsState()

    // Pantau status registrasi
    LaunchedEffect(loginState) {
        if (loginState is LoginState.SuccessRegister) {
            Toast.makeText(context, "Registrasi Berhasil!", Toast.LENGTH_SHORT).show()
            viewModel.resetState()
            onRegisterSuccess()
        } else if (loginState is LoginState.Error) {
            Toast.makeText(context, (loginState as LoginState.Error).message, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.title_register), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        // --- USERNAME ---
        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                isUsernameEmpty = false // Reset error saat ngetik
            },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            isError = isUsernameEmpty, // Merah jika kosong
            supportingText = {
                if (isUsernameEmpty) {
                    Text("Jangan kosongkan", color = MaterialTheme.colorScheme.error)
                }
            }
        )

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))

        // Input Password
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                isPasswordEmpty = false // Reset error saat ngetik
            },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            isError = isPasswordEmpty, // Merah jika kosong
            supportingText = {
                if (isPasswordEmpty) {
                    Text("Jangan kosongkan", color = MaterialTheme.colorScheme.error)
                }
            }
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                // Validasi Kosong
                isUsernameEmpty = username.isBlank()
                isPasswordEmpty = password.isBlank()

                if (!isUsernameEmpty && !isPasswordEmpty) {
                    viewModel.register(username, password)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = loginState !is LoginState.Loading
        ) {
            if (loginState is LoginState.Loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
            } else {
                Text("Daftar")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // --- TAMBAHAN TEXT DI BAWAH ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Sudah punya akun? ", fontSize = 14.sp)
            Text(
                text = "Login disini",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onNavigateToLogin() } // Aksi pindah halaman
            )
        }
    }
}