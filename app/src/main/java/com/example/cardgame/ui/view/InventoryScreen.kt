package com.example.cardgame.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.ui.viewmodel.InventoryViewModel
import com.example.cardgame.R
import com.example.cardgame.ui.GlassBottomNavigation
import com.example.cardgame.ui.glassEffect
import com.example.cardgame.ui.theme.ThemeCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel,
    userId: String,
    onNavigateBack: () -> Unit,
    onNavigateToAddEdit: (Int) -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToMarketplace: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val myCards by viewModel.getMyCards(userId).collectAsState(initial = emptyList())

    // --- 1. STATE UNTUK DIALOG ---
    var showDeleteDialog by remember { mutableStateOf<CardEntity?>(null) }
    var showPriceDialog by remember { mutableStateOf<CardEntity?>(null) }
    var showPublicError by remember { mutableStateOf(false) }
    var inputPrice by remember { mutableStateOf("") }

    val backgroundColor = Color(0xFF121212)

    Scaffold(
        containerColor = backgroundColor,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToAddEdit(0) },
                containerColor = ThemeCyan,
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 90.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // --- KONTEN GRID ---
            if (myCards.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Inventory Kosong", color = Color.Gray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(top = 100.dp, bottom = 120.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(myCards) { card ->
                        AestheticCardItem(
                            card = card,
                            onEditClick = { onNavigateToAddEdit(card.id) },
                            // --- LOGIKA TOMBOL DELETE & SELL ---
                            onDeleteClick = { showDeleteDialog = card },
                            onSellClick = {
                                if (!card.isPublic) {
                                    showPublicError = true
                                } else {
                                    showPriceDialog = card
                                }
                            }
                        )
                    }
                }
            }

            // --- GLASS TOP BAR ---
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .height(64.dp)
                    .glassEffect()
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                    Text(
                        text = "Inventory",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, "Settings", tint = Color.White)
                    }
                }
            }

            // --- GLASS BOTTOM BAR ---
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                GlassBottomNavigation(
                    currentRoute = "inventory",
                    onNavigate = { route ->
                        when(route) {
                            "dashboard" -> onNavigateToDashboard()
                            "marketplace" -> onNavigateToMarketplace()
                        }
                    }
                )
            }
        }

        // ================== DIALOG SECTION (POP-UPS) ==================

        // 1. Dialog Error (Jika Kartu Private mau dijual)
        if (showPublicError) {
            AlertDialog(
                onDismissRequest = { showPublicError = false },
                containerColor = Color(0xFF1E1E1E), // Dark Background
                title = { Text("Gagal", color = Color(0xFFF44336)) }, // Merah
                text = { Text("Kartu harus diset ke 'Publik' dulu jika ingin dijual ke Marketplace.", color = Color.White) },
                confirmButton = {
                    TextButton(onClick = { showPublicError = false }) {
                        Text("OK", color = ThemeCyan)
                    }
                }
            )
        }

        // 2. Dialog Jual (Input Harga)
        if (showPriceDialog != null) {
            AlertDialog(
                onDismissRequest = { showPriceDialog = null },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Jual Kartu", color = ThemeCyan) },
                text = {
                    Column {
                        Text("Mau dijual dengan harga berapa?", color = Color.White)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = inputPrice,
                            onValueChange = { if (it.all { char -> char.isDigit() }) inputPrice = it },
                            label = { Text("Harga (IDR)") },
                            prefix = { Text("Rp. ", color = ThemeCyan) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ThemeCyan,
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = ThemeCyan,
                                unfocusedLabelColor = Color.Gray,
                                cursorColor = ThemeCyan,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val price = inputPrice.toDoubleOrNull() ?: 0.0
                            if (price > 0) {
                                viewModel.setPriceAndSell(showPriceDialog!!, price)
                                showPriceDialog = null
                                inputPrice = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan, contentColor = Color.Black)
                    ) { Text("Jual Sekarang") }
                },
                dismissButton = {
                    TextButton(onClick = { showPriceDialog = null }) {
                        Text("Batal", color = Color.Gray)
                    }
                }
            )
        }

        // 3. Dialog Hapus (Konfirmasi)
        if (showDeleteDialog != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = null },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Hapus Kartu?", color = Color(0xFFF44336)) },
                text = { Text("Apakah Anda yakin ingin menghapus '${showDeleteDialog?.name}'? Kartu yang dihapus tidak bisa kembali.", color = Color.White) },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteCard(showDeleteDialog!!)
                            showDeleteDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)) // Tombol Merah
                    ) { Text("Hapus", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = null }) {
                        Text("Batal", color = Color.Gray)
                    }
                }
            )
        }
    }
}

// Komponen UI untuk Satu Kartu
@Composable
fun AestheticCardItem(
    card: CardEntity,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onSellClick: () -> Unit
) {
    val cardImages = listOf(
        R.drawable.img_card_1, R.drawable.img_card_2,
        R.drawable.img_card_3, R.drawable.img_card_4, R.drawable.img_card_5
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
    ) {
        Column {
            // Gambar Portrait
            Image(
                painter = painterResource(id = cardImages[card.imageIndex % cardImages.size]),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.65f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = card.name,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                // HARGA BERWARNA CYAN
                Text(
                    text = if (card.price > 0) "Rp ${card.price.toInt()}" else "Belum Dijual",
                    color = if (card.price > 0) ThemeCyan else Color.Gray, // <--- GANTI JADI CYAN
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onSellClick, modifier = Modifier.size(24.dp)) {
                        // Icon Jual tetap Hijau (agar intuitif) atau bisa ganti Cyan jika mau monokrom
                        Icon(Icons.Default.ShoppingCart, null, tint = ThemeCyan, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, null, tint = Color(0xFFF44336), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}