package com.demirelint.yorunge.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R

@Composable
fun YorungeUygulamasi() {
    // Ekran döndüğünde açık olan bilgi penceresini koru.
    var bilgiAcik by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(painterResource(R.drawable.yorunge), null, Modifier.size(88.dp))
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(32.dp))
        Button(onClick = { bilgiAcik = true }) { Text(stringResource(R.string.turler)) }
    }
    if (bilgiAcik) YorungeTurleri { bilgiAcik = false }
}

@Composable
fun YorungeTurleri(kapat: () -> Unit) {
    AlertDialog(
        onDismissRequest = kapat,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(stringResource(R.string.turler)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(stringResource(R.string.leo_bilgi))
                Text(stringResource(R.string.meo_bilgi))
                Text(stringResource(R.string.geo_bilgi))
            }
        },
        confirmButton = {
            TextButton(onClick = kapat) { Text(stringResource(R.string.kapat)) }
        }
    )
}
