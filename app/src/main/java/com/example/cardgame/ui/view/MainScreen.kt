package com.example.cardgame.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardgame.R

@Composable
fun MainScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(id = R.dimen.padding_large)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Spacer(modifier = Modifier.weight(0.5f))

        Text(
            text = stringResource(id = R.string.logoname)
            , fontSize = 36.sp
            , fontWeight = FontWeight.Bold
        )
        // Spacer atas agar logo benar-benar di tengah
        Spacer(modifier = Modifier.weight(0.5f))

        // 1. Logo Besar di Tengah
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "App Logo",
            modifier = Modifier.size(dimensionResource(id = R.dimen.auth_box_width))
        )

        // Spacer tengah
        Spacer(modifier = Modifier.weight(1f))

        // 2. Tombol Login dan Register di Bawah
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            Button(
                onClick = onNavigateToLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.button_height))
            ) {
                Text(text = stringResource(id = R.string.title_login))
            }

            OutlinedButton(
                onClick = onNavigateToRegister,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.button_height))
            ) {
                Text(text = stringResource(id = R.string.title_register))
            }

            // Memberikan sedikit ruang di paling bawah
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_large)))
        }
    }
}