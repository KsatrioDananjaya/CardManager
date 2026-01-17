package com.example.cardgame.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.cardgame.R
import com.example.cardgame.ui.viewmodel.AuthViewModel
import com.example.cardgame.ui.viewmodel.LoginState

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    // State
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isUsernameEmpty by remember { mutableStateOf(false) }
    var isPasswordEmpty by remember { mutableStateOf(false) }
    var isLoginError by remember { mutableStateOf(false) }

    val loginState by viewModel.loginStatus.collectAsState()

    // Theme Colors
    val DarkBackground = Color(0xFF121212)
    val ThemeCyan = Color(0xFF00E5FF)

    // Logic
    fun resetError() { isUsernameEmpty = false; isPasswordEmpty = false; isLoginError = false }

    LaunchedEffect(loginState) {
        when (loginState) {
            is LoginState.Success -> {
                val user = (loginState as LoginState.Success).user
                onLoginSuccess(user.id.toString(), user.username)
                viewModel.resetState()
            }
            is LoginState.Error -> isLoginError = true
            else -> {}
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
                text = stringResource(R.string.title_login), // "Login"
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            // --- INPUT USERNAME ---
            AestheticAuthField(
                value = username,
                onValueChange = { username = it; resetError() },
                label = stringResource(R.string.label_username),
                isError = isUsernameEmpty || isLoginError,
                themeColor = ThemeCyan,
                errorText = if (isUsernameEmpty) stringResource(R.string.err_empty_field) else if (isLoginError) "User/Pass Salah" else ""
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- INPUT PASSWORD ---
            AestheticAuthField(
                value = password,
                onValueChange = { password = it; resetError() },
                label = stringResource(R.string.label_password),
                isError = isPasswordEmpty || isLoginError,
                isPassword = true,
                themeColor = ThemeCyan,
                errorText = if (isPasswordEmpty) stringResource(R.string.err_empty_field) else ""
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- BUTTON LOGIN ---
            Button(
                onClick = {
                    isUsernameEmpty = username.isBlank()
                    isPasswordEmpty = password.isBlank()
                    if (!isUsernameEmpty && !isPasswordEmpty) viewModel.login(username, password)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                enabled = loginState !is LoginState.Loading
            ) {
                if (loginState is LoginState.Loading) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp))
                } else {
                    Text(stringResource(R.string.btn_login), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- LINK KE REGISTER ---
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Belum punya akun? ", color = Color.Gray)
                Text(
                    text = stringResource(R.string.btn_register),
                    color = ThemeCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToRegister() }
                )
            }
        }
    }
}

@Composable
fun AestheticAuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    themeColor: Color,
    errorText: String = "",
    isPassword: Boolean = false
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            isError = isError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,

                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,

                focusedBorderColor = themeColor,
                unfocusedBorderColor = Color.Gray,

                focusedLabelColor = themeColor,
                unfocusedLabelColor = Color.Gray,

                cursorColor = themeColor,
                errorBorderColor = Color.Red,
                errorLabelColor = Color.Red
            )
        )
        if (isError && errorText.isNotEmpty()) {
            Text(
                text = errorText,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }
    }
}