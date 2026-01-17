package com.example.cardgame.ui


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.cardgame.ui.theme.ThemeCyan

// 1. Modifier untuk Efek Kaca (Liquid Glass)
fun Modifier.glassEffect(): Modifier = this
    .clip(RoundedCornerShape(24.dp)) // Sudut sangat bulat ala iPhone
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.15f), // Atas agak terang
                Color.White.copy(alpha = 0.05f)  // Bawah pudar
            )
        )
    )
    .border(
        width = 1.dp,
        color = Color.White.copy(alpha = 0.2f), // Border tipis berkilau
        shape = RoundedCornerShape(24.dp)
    )

// 2. Custom Bottom Bar Melayang
@Composable
fun GlassBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp) // Mengambang (Floating)
            .height(70.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .glassEffect(), // Pakai efek kaca
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassNavItem(
                icon = Icons.Default.ShoppingCart,
                label = "Market",
                isSelected = currentRoute == "marketplace",
                onClick = { onNavigate("marketplace") }
            )
            GlassNavItem(
                icon = Icons.Default.Home,
                label = "Home",
                isSelected = currentRoute == "dashboard",
                onClick = { onNavigate("dashboard") }
            )
            GlassNavItem(
                icon = Icons.Default.AddCircle,
                label = "Inventory",
                isSelected = currentRoute == "inventory",
                onClick = { onNavigate("inventory") }
            )
        }
    }
}

@Composable
fun GlassNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // GANTI WARNA SELEKSI JADI CYAN
    val iconColor = if (isSelected) ThemeCyan else Color.Gray

    IconButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(28.dp)
        )
    }
}