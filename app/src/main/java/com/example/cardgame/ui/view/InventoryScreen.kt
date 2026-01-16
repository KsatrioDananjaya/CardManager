package com.example.cardgame.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.ui.viewmodel.InventoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel,
    userId: String, // ID user yang sedang login
    onNavigateBack: () -> Unit
) {
    // Mengambil data kartu secara real-time
    val myCards by viewModel.getMyCards(userId).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventory Saya") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            // Tombol Tambah Kartu (Test)
            FloatingActionButton(onClick = { viewModel.addDummyCard(userId) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Card")
            }
        }
    ) { innerPadding ->

        if (myCards.isEmpty()) {
            // Tampilan jika kosong
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada kartu. Tekan + untuk gacha!", color = Color.Gray)
            }
        } else {
            // Tampilan Grid Kartu
            LazyVerticalGrid(
                columns = GridCells.Fixed(2), // 2 Kolom
                contentPadding = innerPadding,
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(myCards) { card ->
                    CardItem(
                        card = card,
                        onSellClick = { viewModel.sellCard(card) },
                        onDeleteClick = { viewModel.deleteCard(card) }
                    )
                }
            }
        }
    }
}

// Komponen UI untuk Satu Kartu
@Composable
fun CardItem(
    card: CardEntity,
    onSellClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = card.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            Text(
                text = "Rarity: ${card.rarity}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Tombol Aksi
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                // Tombol Jual
                if (!card.isPublic) {
                    IconButton(onClick = onSellClick) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Jual", tint = Color(0xFF4CAF50))
                    }
                } else {
                    Text("Dijual", fontSize = 10.sp, color = Color.Blue, modifier = Modifier.align(Alignment.CenterVertically))
                }

                // Tombol Hapus
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}