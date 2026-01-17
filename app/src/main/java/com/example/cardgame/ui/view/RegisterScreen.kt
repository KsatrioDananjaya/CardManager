package com.example.cardgame.ui.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardgame.R
import com.example.cardgame.ui.viewmodel.AuthViewModel
import com.example.cardgame.ui.viewmodel.LoginState

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    // State
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Validasi & Checkbox
    var isUsernameEmpty by remember { mutableStateOf(false) }
    var isPasswordEmpty by remember { mutableStateOf(false) }
    var isTermsAccepted by remember { mutableStateOf(false) } // <--- Checkbox State

    val loginState by viewModel.loginStatus.collectAsState()
    val context = LocalContext.current

    // Theme Colors
    val DarkBackground = Color(0xFF121212)
    val ThemeCyan = Color(0xFF00E5FF)

    LaunchedEffect(loginState) {
        if (loginState is LoginState.SuccessRegister) {
            Toast.makeText(context, "Registrasi Berhasil!", Toast.LENGTH_SHORT).show()
            viewModel.resetState()
            onRegisterSuccess()
        } else if (loginState is LoginState.Error) {
            Toast.makeText(context, (loginState as LoginState.Error).message, Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.title_register), // "Daftar Akun"
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            // --- INPUT FIELDS ---
            AestheticAuthField(
                value = username,
                onValueChange = { username = it; isUsernameEmpty = false },
                label = stringResource(R.string.label_username),
                isError = isUsernameEmpty,
                themeColor = ThemeCyan,
                errorText = if (isUsernameEmpty) stringResource(R.string.err_empty_field) else ""
            )

            Spacer(modifier = Modifier.height(16.dp))

            AestheticAuthField(
                value = password,
                onValueChange = { password = it; isPasswordEmpty = false },
                label = stringResource(R.string.label_password),
                isError = isPasswordEmpty,
                isPassword = true,
                themeColor = ThemeCyan,
                errorText = if (isPasswordEmpty) stringResource(R.string.err_empty_field) else ""
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- CHECKBOX TERMS & CONDITIONS ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp)
            ) {
                Checkbox(
                    checked = isTermsAccepted,
                    onCheckedChange = { isTermsAccepted = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = ThemeCyan,
                        checkmarkColor = Color.Black,
                        uncheckedColor = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Saya setuju dengan Syarat & Ketentuan",
                    color = if (isTermsAccepted) Color.White else Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { isTermsAccepted = !isTermsAccepted }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- BUTTON REGISTER ---
            Button(
                onClick = {
                    isUsernameEmpty = username.isBlank()
                    isPasswordEmpty = password.isBlank()

                    // Wajib Centang Checkbox baru bisa lanjut
                    if (!isUsernameEmpty && !isPasswordEmpty && isTermsAccepted) {
                        viewModel.register(username, password)
                    } else if (!isTermsAccepted) {
                        Toast.makeText(context, "Mohon setujui Syarat & Ketentuan", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTermsAccepted) ThemeCyan else Color.DarkGray, // Warna Berubah jika belum dicentang
                    contentColor = if (isTermsAccepted) Color.Black else Color.Gray
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = loginState !is LoginState.Loading
            ) {
                if (loginState is LoginState.Loading) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp))
                } else {
                    Text(stringResource(R.string.btn_register), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- LINK KE LOGIN ---
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sudah punya akun? ", color = Color.Gray)
                Text(
                    text = stringResource(R.string.btn_login),
                    color = ThemeCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToLogin() }
                )
            }
        }
    }
}