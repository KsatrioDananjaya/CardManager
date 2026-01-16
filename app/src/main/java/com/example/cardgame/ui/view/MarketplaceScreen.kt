package com.example.cardgame.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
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
import com.example.cardgame.R
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.ui.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    viewModel: MarketplaceViewModel,
    userId: String,
    onNavigateToDashboard: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val marketCards by viewModel.getMarketplaceCards(userId).collectAsState(initial = emptyList())
    var showBuyDialog by remember { mutableStateOf<CardEntity?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Marketplace", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = false,
                    onClick = onNavigateToDashboard
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Market") },
                    label = { Text("Market") },
                    selected = true, // Sedang aktif
                    onClick = { /* Sudah di sini */ }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AddCircle, contentDescription = "Inventory") },
                    label = { Text("Inventory") },
                    selected = false,
                    onClick = onNavigateToInventory
                )
            }
        }
    ) { innerPadding ->
        if (marketCards.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Pasar sedang sepi...", color = Color.Gray)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = innerPadding,
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(marketCards) { card ->
                    MarketCardItem(card = card, onBuyClick = { showBuyDialog = card })
                }
            }
        }
    }

    // Dialog Konfirmasi Beli (Tetap Sama)
    if (showBuyDialog != null) {
        val card = showBuyDialog!!
        AlertDialog(
            onDismissRequest = { showBuyDialog = null },
            title = { Text("Beli Kartu") },
            text = { Text("Beli ${card.name} seharga Rp ${card.price.toInt()}?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.buyCard(card, userId)
                    showBuyDialog = null
                }) {
                    Text("Beli Sekarang")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBuyDialog = null }) { Text("Batal") }
            }
        )
    }
}

// (MarketCardItem tetap sama seperti sebelumnya)
@Composable
fun MarketCardItem(card: CardEntity, onBuyClick: () -> Unit) {
    val cardImages = listOf(
        R.drawable.img_card_1, R.drawable.img_card_2,
        R.drawable.img_card_3, R.drawable.img_card_4, R.drawable.img_card_5
    )

    Card(
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            Image(
                painter = painterResource(id = cardImages[card.imageIndex % cardImages.size]),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentScale = ContentScale.FillWidth // Agar gambar panjang ke bawah
            )

            Column(modifier = Modifier.padding(12.dp)) {
                Text(card.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text("Rp ${card.price.toInt()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onBuyClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Beli")
                }
            }
        }
    }
}