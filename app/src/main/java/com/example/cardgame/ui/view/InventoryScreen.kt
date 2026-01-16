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
import androidx.compose.ui.text.font.FontWeight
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
    onNavigateToAddEdit: (Int) -> Unit,

) {
    var showDeleteDialog by remember { mutableStateOf<CardEntity?>(null) }
    var showPriceDialog by remember { mutableStateOf<CardEntity?>(null) }
    var showPublicError by remember { mutableStateOf(false) }
    var inputPrice by remember { mutableStateOf("") }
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
                        onSellClick = {
                            if (!card.isPublic) {
                                showPublicError = true
                            } else {
                                showPriceDialog = card
                            }
                        },
                        onDeleteClick = { showDeleteDialog = card },
                        onEditClick = { onNavigateToAddEdit(card.id) }
                    )
                }
            }

            // --- 1. Pop-up Error Belum Publik ---
            if (showPublicError) {
                AlertDialog(
                    onDismissRequest = { showPublicError = false },
                    title = { Text("Error") },
                    text = { Text("Kartu harus publik jika ingin dijual!") },
                    confirmButton = {
                        TextButton(onClick = { showPublicError = false }) { Text("OK") }
                    }
                )
            }

            // --- 2. Pop-up Input Harga ---
            if (showPriceDialog != null) {
                AlertDialog(
                    onDismissRequest = { showPriceDialog = null },
                    title = { Text("Jual Kartu") },
                    text = {
                        Column {
                            Text("Mau harga berapa untuk dijual?")
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = inputPrice,
                                onValueChange = {
                                    if (it.all { char -> char.isDigit() }) inputPrice = it
                                },
                                label = { Text("Harga") },
                                prefix = { Text("Rp. ") },
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            val price = inputPrice.toDoubleOrNull() ?: 0.0
                            viewModel.setPriceAndSell(showPriceDialog!!, price)
                            showPriceDialog = null
                            inputPrice = ""
                        }) { Text("Jual") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPriceDialog = null }) { Text("Batal") }
                    }
                )
            }

            // --- 3. Pop-up Konfirmasi Delete ---
            if (showDeleteDialog != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = null },
                    title = { Text("Hapus Kartu") },
                    text = { Text("Apakah Anda yakin ingin menghapus kartu ${showDeleteDialog?.name}?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.deleteCard(showDeleteDialog!!)
                                showDeleteDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) { Text("Hapus", color = Color.White) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = null }) { Text("Batal") }
                    }
                )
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

            // Di dalam CardItem (InventoryScreen.kt)
            Image(
                painter = painterResource(id = cardImages[card.imageIndex % cardImages.size]),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp), // Dinaikkan dari 120.dp agar lebih tinggi (portrait)
                contentScale = ContentScale.FillWidth // Memastikan lebar penuh, tinggi mengikuti
            )

            // Info Kartu (Berikan padding di sini)
            Column(modifier = Modifier.padding(12.dp)) {
                Box(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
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
                            text = if (card.price > 0) "Rp ${card.price.toInt()}" else "Belum Dijual",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (card.price > 0) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    }

                    // STATUS BADGE (Pojok Kanan Bawah dari area teks)
                    Text(
                        text = if (card.isPublic) "Publik" else "Private",
                        color = if (card.isPublic) Color(0xFF4CAF50) else Color(0xFFF44336),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.align(Alignment.BottomEnd)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tombol Aksi
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onEditClick) {
                        Icon(androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "Edit")
                    }

                    IconButton(onClick = onSellClick) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Jual", tint = Color(0xFF4CAF50))
                    }

                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}