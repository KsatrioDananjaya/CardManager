package com.example.cardgame.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.cardgame.R
import com.example.cardgame.ui.viewmodel.InventoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardScreen(
    viewModel: InventoryViewModel,
    cardId: Int, // Jika 0 = Tambah Baru, Jika >0 = Edit
    userId: String,
    onNavigateBack: () -> Unit
) {
    // State untuk Form
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(false) }

    // State untuk Gambar Preview (Default acak dulu buat tampilan)
    // Gambar asli akan ditentukan di ViewModel saat save (untuk create)
    // atau diload dari DB (untuk edit)
    var imageIndexDisplay by remember { mutableStateOf((0..4).random()) }

    // Daftar Gambar
    val cardImages = listOf(
        R.drawable.img_card_1, R.drawable.img_card_2, R.drawable.img_card_3, R.drawable.img_card_4, R.drawable.img_card_5
    )

    // Load Data jika Mode Edit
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
        topBar = {
            TopAppBar(
                title = { Text(if (cardId == 0) "Tambah Kartu" else "Edit Kartu") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                elevation = CardDefaults.cardElevation(4.dp),
                modifier = Modifier
                    .width(180.dp) // Kita batasi lebarnya (Horizontally smaller)
                    .padding(top = 16.dp)
            ) {
                Image(
                    painter = painterResource(id = cardImages[imageIndexDisplay % cardImages.size]),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp), // Tinggi lebih besar dari lebar agar jadi persegi panjang
                    contentScale = ContentScale.Fit // Agar gambar terlihat utuh tanpa terpotong
                )
            }
            Text("(Gambar dipilih otomatis oleh sistem)", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Input Nama
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Kartu") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Input Deskripsi
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Switch Public/Private
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Status Publik (Bisa dilihat orang lain)?", modifier = Modifier.weight(1f))
                Switch(checked = isPublic, onCheckedChange = { isPublic = it })
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 5. Tombol Simpan
            Button(
                onClick = {
                    viewModel.saveCard(
                        id = cardId,
                        name = name,
                        description = description,
                        isPublic = isPublic,
                        ownerId = userId,
                        imageIndex = imageIndexDisplay // <-- Kirim index yang tampil di preview
                    )
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Simpan Kartu")
            }
        }
    }
}