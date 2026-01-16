package com.example.cardgame.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onLogout: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // --- KONTEN UTAMA (Placeholder) ---
            Column(modifier = Modifier.padding(16.dp)) {
                // Info Aplikasi Sederhana
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Card Game App", fontWeight = FontWeight.Bold)
                            Text("Versi 1.0.0 (Beta)", fontSize = 12.sp)
                        }
                    }
                }
            }

            // --- BAGIAN BAWAH (Logout & Copyright) ---
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter) // Tempel di bawah
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // 1. Tombol Logout (Kiri Bawah, Merah)
                TextButton(
                    onClick = onLogout,
                    modifier = Modifier.align(Alignment.Start) // Rata Kiri
                ) {
                    Text(
                        text = "Logout",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Copyright (Paling Bawah, Tengah, Kecil)
                Text(
                    text = "© 2026 www.cardgame-129.com - All Rights Reserved",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth() // Agar bisa rata tengah
                )
            }
        }
    }
}