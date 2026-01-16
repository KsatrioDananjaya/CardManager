package com.example.cardgame.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.ui.viewmodel.InventoryViewModel
import com.example.cardgame.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel,
    userId: String, // ID user yang sedang login
    onNavigateBack: () -> Unit,
    onNavigateToAddEdit: (Int) -> Unit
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
            // Tombol (+) Mengarah ke Form Tambah (ID = 0)
            FloatingActionButton(onClick = { onNavigateToAddEdit(0) }) {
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
                        onDeleteClick = { viewModel.deleteCard(card) },
                        onEditClick = { onNavigateToAddEdit(card.id) } // <--- Aksi Edit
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
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val cardImages = listOf(
        R.drawable.img_card_1,
        R.drawable.img_card_2,
        R.drawable.img_card_3,
        R.drawable.img_card_4,
        R.drawable.img_card_5
    )

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column { // Hapus padding di Column utama agar gambar full width

            // 2. Tampilkan Gambar Paling Atas
            // Mengambil gambar berdasarkan index yang tersimpan di database
            // Gunakan modulo (%) agar aman jika index melebihi jumlah gambar
            Image(
                painter = painterResource(id = cardImages[card.imageIndex % cardImages.size]),
                contentDescription = "Card Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp), // Tinggi gambar
                contentScale = ContentScale.Crop // Agar gambar memenuhi kotak (crop rapi)
            )

            // Info Kartu (Berikan padding di sini)
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Text(
                    text = "Set: ${card.cardSet}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Rp ${card.price.toInt()}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Tombol Aksi
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onEditClick) {
                        Icon(androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "Edit")
                    }

                    if (!card.isPublic) {
                        IconButton(onClick = onSellClick) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Jual", tint = Color(0xFF4CAF50))
                        }
                    } else {
                        Text("Dijual", fontSize = 10.sp, color = Color.Blue, modifier = Modifier.align(Alignment.CenterVertically))
                    }

                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}