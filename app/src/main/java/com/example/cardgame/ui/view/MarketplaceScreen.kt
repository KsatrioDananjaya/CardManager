package com.example.cardgame.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardgame.R
import com.example.cardgame.data.model.CardEntity
import com.example.cardgame.ui.GlassBottomNavigation
import com.example.cardgame.ui.glassEffect
import com.example.cardgame.ui.viewmodel.MarketplaceViewModel

@Composable
fun MarketplaceScreen(
    viewModel: MarketplaceViewModel,
    userId: String,
    onNavigateToDashboard: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateBack: () -> Unit
) {
    // Collect Data Kartu Orang Lain yang Sedang Dijual
    val marketCards by viewModel.getMarketplaceCards(userId).collectAsState(initial = emptyList())
    var showBuyDialog by remember { mutableStateOf<CardEntity?>(null) }

    // Theme Colors
    val DarkBackground = Color(0xFF121212)
    val ThemeCyan = Color(0xFF00E5FF)

    Scaffold(
        containerColor = DarkBackground,
        // Kita pakai Custom Glass Bar, jadi top/bottom scaffold dikosongkan
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // --- 1. KONTEN GRID KARTU ---
            if (marketCards.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ShoppingCart, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Pasar sedang sepi...", color = Color.Gray)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    // Padding agar tidak tertutup Glass Bar Atas & Bawah
                    contentPadding = PaddingValues(top = 100.dp, bottom = 120.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(marketCards) { card ->
                        MarketCardItem(
                            card = card,
                            onBuyClick = { showBuyDialog = card }
                        )
                    }
                }
            }

            // --- 2. GLASS TOP BAR (Header) ---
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
                    // Tombol Back (Ke Dashboard)
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }

                    // Judul Marketplace
                    Text(
                        text = stringResource(R.string.title_marketplace), // "Marketplace"
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    // Tombol Settings
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, "Settings", tint = Color.White)
                    }
                }
            }

            // --- 3. GLASS BOTTOM BAR (Navigasi Bawah) ---
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                GlassBottomNavigation(
                    currentRoute = "marketplace",
                    onNavigate = { route ->
                        when(route) {
                            "dashboard" -> onNavigateToDashboard()
                            "inventory" -> onNavigateToInventory()
                        }
                    }
                )
            }
        }

        // --- 4. DIALOG BELI (Style Dark) ---
        if (showBuyDialog != null) {
            val card = showBuyDialog!!
            AlertDialog(
                onDismissRequest = { showBuyDialog = null },
                containerColor = Color(0xFF1E1E1E), // Dark Grey
                title = {
                    Text(stringResource(R.string.btn_buy), color = ThemeCyan) // "Beli"
                },
                text = {
                    Column {
                        Text(
                            "Beli kartu '${card.name}'?",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Harga: Rp ${card.price.toInt()}",
                            color = ThemeCyan,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Penjual: ${card.ownerId}",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.buyCard(card, userId)
                            showBuyDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeCyan,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Bayar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBuyDialog = null }) {
                        Text("Batal", color = Color.Gray)
                    }
                }
            )
        }
    }
}

// --- ITEM KARTU KHUSUS MARKET (Ada Tombol Beli) ---
@Composable
fun MarketCardItem(
    card: CardEntity,
    onBuyClick: () -> Unit
) {
    val cardImages = listOf(
        R.drawable.img_card_1, R.drawable.img_card_2,
        R.drawable.img_card_3, R.drawable.img_card_4, R.drawable.img_card_5
    )
    val ThemeCyan = Color(0xFF00E5FF)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
    ) {
        Column {
            // Gambar Portrait (0.65f)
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
                // Nama Kartu
                Text(
                    text = card.name,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Baris Harga & Tombol Beli
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Harga (Cyan)
                    Text(
                        text = "Rp ${card.price.toInt()}",
                        color = ThemeCyan,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )

                    // Tombol Beli Kecil
                    Button(
                        onClick = onBuyClick,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeCyan,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Beli", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}