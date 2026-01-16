package com.example.cardgame.ui.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    // Efek samping (Side Effect) saat status berubah
    LaunchedEffect(loginState) {
        when (loginState) {
            is LoginState.Success -> {
                val user = (loginState as LoginState.Success).user
                Toast.makeText(context, "Login Berhasil!", Toast.LENGTH_SHORT).show()

                // Kirim user.id.toString() karena navigasi Room/Compose butuh String
                onLoginSuccess(user.id.toString(), user.username)

                viewModel.resetState()
            }
            is LoginState.Error -> {
                val errorMsg = (loginState as LoginState.Error).message
                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {} // Do nothing for Idle/Loading
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(id = R.dimen.padding_large)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(id = R.string.title_login),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_large)))

        // Input Username
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(id = R.string.label_username)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))

        // Input Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(id = R.string.label_password)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation() // Menyembunyikan teks jadi titik-titik
        )

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_large)))

        // Tombol Login
        Button(
            onClick = {
                if (username.isNotEmpty() && password.isNotEmpty()) {
                    viewModel.login(username, password)
                } else {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(id = R.dimen.button_height)),
            enabled = loginState !is LoginState.Loading // Disable tombol saat loading
        ) {
            if (loginState is LoginState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(text = stringResource(id = R.string.btn_login))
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