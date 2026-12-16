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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demirelint.yorunge.R

@Composable
fun YorungeUygulamasi(model: YorungeViewModel) {
    val durum by model.durum.collectAsStateWithLifecycle()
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
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            durum.uydular.forEach { uydu ->
                FilterChip(
                    selected = durum.seciliNo == uydu.no,
                    onClick = { model.uyduSec(uydu.no) },
                    label = { Text(uydu.ad) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }
        val konum = durum.konum
        if (konum != null) {
            Text(stringResource(R.string.ozet, konum.irtifaKm, konum.hizKmSn),
                color = MaterialTheme.colorScheme.onBackground)
        } else if (durum.okumaHatasi || durum.secili != null) {
            Text(stringResource(R.string.hesap_hatasi), color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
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
