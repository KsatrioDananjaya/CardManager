package com.example.cardgame.ui.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cardgame.R
import com.example.cardgame.ui.GlassBottomNavigation
import com.example.cardgame.ui.glassEffect
import com.example.cardgame.ui.viewmodel.InventoryViewModel

@Composable
fun DashboardScreen(
    viewModel: InventoryViewModel,
    username: String,
    userId: String,
    onNavigateToInventory: () -> Unit,
    onNavigateToMarketplace: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    // Collect Data
    val myCards by viewModel.getMyCards(userId).collectAsState(initial = emptyList())

    // Theme Colors
    val DarkBackground = Color(0xFF121212)
    val ThemeCyan = Color(0xFF00E5FF)

    // Disable Back Button di Dashboard
    BackHandler(enabled = true) { }

    Scaffold(
        containerColor = DarkBackground,
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // --- 1. KONTEN UTAMA (Scrollable) ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 120.dp), // Padding bawah agar tidak tertutup Nav Bar
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Spacer untuk menghindari Top Glass Bar
                Spacer(modifier = Modifier.height(80.dp))

                // --- PROFILE SECTION ---
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = ThemeCyan,
                    modifier = Modifier.size(120.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Username
                Text(
                    text = "$username",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                // Level (Ganti ID jadi Level)
                Text(
                    text = "${stringResource(R.string.label_level)}: 1, Noobie", // Gunakan String XML
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(40.dp))

                // --- COLLECTION SECTION ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    // Header: My Collection (Count)
                    Text(
                        text = "My Collection (${myCards.size})", // Custom text format
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Cyan Divider / Border Bawah
                    HorizontalDivider(
                        thickness = 2.dp,
                        color = ThemeCyan.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- AESTHETIC CARD CONTAINER BOX ---
                    // Kotak pembungkus list kartu
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFF1E1E1E).copy(alpha = 0.5f), // Semi transparan gelap
                                shape = RoundedCornerShape(24.dp)
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.1f),
                                        Color.Transparent
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(vertical = 24.dp) // Padding dalam kotak
                    ) {
                        if (myCards.isEmpty()) {
                            // Tampilan Kosong
                            Box(
                                modifier = Modifier.fillMaxWidth().height(100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Belum ada kartu", color = Color.Gray)
                            }
                        } else {
                            // Horizontal Scroll dalam Kotak
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(myCards) { card ->
                                    Box(modifier = Modifier.width(150.dp)) {
                                        // Reuse AestheticCardItem tapi dikecilin dikit via scale atau context
                                        AestheticCardItem(
                                            card = card,
                                            onEditClick = { onNavigateToInventory() },
                                            onDeleteClick = { },
                                            onSellClick = { }
                                        )
                                        // Overlay transparan agar klik lari ke inventory
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .background(Color.Transparent)
                                                .clickable(
                                                    indication = null, // Hilangkan efek riak air
                                                    interactionSource = remember { MutableInteractionSource() }
                                                ) {
                                                    onNavigateToInventory()
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- 2. GLASS TOP BAR (Dashboard Title) ---
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .height(64.dp)
                    .glassEffect() // Bar Kaca
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween // Judul Tengah, Setting Kanan
                ) {
                    // Spacer kosong di kiri agar judul benar-benar di tengah (menyeimbangkan icon setting di kanan)
                    Spacer(modifier = Modifier.size(48.dp))

                    // Judul Dashboard
                    Text(
                        text = stringResource(R.string.title_dashboard), // "Dashboard"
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

            // --- 3. GLASS BOTTOM BAR ---
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                GlassBottomNavigation(
                    currentRoute = "dashboard",
                    onNavigate = { route ->
                        when(route) {
                            "inventory" -> onNavigateToInventory()
                            "marketplace" -> onNavigateToMarketplace()
                        }
                    }
                )
            }
        }
    }
}