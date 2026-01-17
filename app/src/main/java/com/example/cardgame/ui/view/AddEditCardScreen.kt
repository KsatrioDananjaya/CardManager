package com.example.cardgame.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cardgame.R
import com.example.cardgame.ui.viewmodel.InventoryViewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.OutlinedTextFieldDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardScreen(
    viewModel: InventoryViewModel,
    cardId: Int,
    userId: String,
    onNavigateBack: () -> Unit
) {
    // --- STATE DATA ---
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(false) }
    var imageIndexDisplay by remember { mutableStateOf(0) }
    val cardImages = listOf(
        R.drawable.img_card_1, R.drawable.img_card_2,
        R.drawable.img_card_3, R.drawable.img_card_4, R.drawable.img_card_5
    )

    // --- THEME COLORS ---
    val ThemeCyan = Color(0xFF00E5FF)
    val DarkBackground = Color(0xFF121212)
    val InputColor = Color(0xFF1E1E1E)

    // Load Data jika Edit Mode
    LaunchedEffect(cardId) {
        if (cardId != 0) {
            val card = viewModel.getCardById(cardId)
            if (card != null) {
                name = card.name
                description = card.description
                isPublic = card.isPublic
                imageIndexDisplay = card.imageIndex
            }
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            // HEADER SIMPLE DENGAN BACK BUTTON
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (cardId == 0) "Tambah Kartu" else "Edit Kartu",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DarkBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()), // Agar bisa discroll jika layar kecil
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --- 1. IMAGE PREVIEW (Portrait & Aesthetic) ---
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(200.dp) // Lebar tetap
                    .aspectRatio(0.65f) // Rasio Portrait
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, ThemeCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .background(InputColor)
            ) {
                Image(
                    painter = painterResource(id = cardImages[imageIndexDisplay % cardImages.size]),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Overlay Tombol Ganti Gambar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { if (imageIndexDisplay > 0) imageIndexDisplay-- else imageIndexDisplay = cardImages.size - 1 },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                    IconButton(
                        onClick = { imageIndexDisplay = (imageIndexDisplay + 1) % cardImages.size },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.ArrowForward, null, tint = Color.White)
                    }
                }
            }
            Text(
                "Pilih Gambar",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- 2. INPUT FIELDS (Aesthetic Dark) ---

            // Nama Kartu
            AestheticTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nama Kartu",
                themeColor = ThemeCyan
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Deskripsi (Opsional)
            AestheticTextField(
                value = description,
                onValueChange = { description = it },
                label = "Deskripsi / Lore",
                themeColor = ThemeCyan,
                singleLine = false,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- 3. STATUS SELECTOR ---
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Status Kartu:", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Opsi Publik (Hijau)
                    FilterChip(
                        selected = isPublic,
                        onClick = { isPublic = true },
                        label = { Text("Publik") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1B5E20), // Hijau Gelap
                            selectedLabelColor = Color(0xFF4CAF50),     // Hijau Terang
                            disabledContainerColor = InputColor,
                            containerColor = InputColor,
                            labelColor = Color.Gray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if(isPublic) Color(0xFF4CAF50) else Color.Gray,
                            enabled = true, selected = isPublic
                        )
                    )

                    // Opsi Private (Merah)
                    FilterChip(
                        selected = !isPublic,
                        onClick = { isPublic = false },
                        label = { Text("Private") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFB71C1C), // Merah Gelap
                            selectedLabelColor = Color(0xFFF44336),     // Merah Terang
                            disabledContainerColor = InputColor,
                            containerColor = InputColor,
                            labelColor = Color.Gray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if(!isPublic) Color(0xFFF44336) else Color.Gray,
                            enabled = true, selected = !isPublic
                        )
                    )
                }

                Text(
                    text = if (isPublic) "Kartu bisa dilihat orang lain & dijual." else "Kartu hanya untuk koleksi pribadi.",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- 4. ACTION BUTTONS ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tombol Batal
                OutlinedButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray)
                ) {
                    Text("Batal")
                }

                // Tombol Simpan
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            viewModel.saveCard(
                                id = cardId,
                                name = name,
                                description = description,
                                isPublic = isPublic,
                                ownerId = userId,
                                imageIndex = imageIndexDisplay
                            )
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeCyan,
                        contentColor = Color.Black // Text Hitam di atas Cyan
                    )
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Komponen Input Aesthetic Reusable
@Composable
fun AestheticTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    themeColor: Color,
    singleLine: Boolean = true,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        maxLines = maxLines,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            // --- TEXT COLORS ---
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            disabledTextColor = Color.Gray,
            errorTextColor = Color.Red,

            // --- CONTAINER COLORS (Background) ---
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            errorContainerColor = Color.Transparent,

            // --- BORDER COLORS ---
            focusedBorderColor = themeColor,
            unfocusedBorderColor = Color.Gray,
            disabledBorderColor = Color.Gray,
            errorBorderColor = Color.Red,

            // --- LABEL COLORS ---
            focusedLabelColor = themeColor,
            unfocusedLabelColor = Color.Gray,
            disabledLabelColor = Color.Gray,
            errorLabelColor = Color.Red,

            // --- CURSOR COLOR ---
            cursorColor = themeColor
        )
    )
}