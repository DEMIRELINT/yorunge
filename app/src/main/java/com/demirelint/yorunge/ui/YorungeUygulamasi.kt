package com.demirelint.yorunge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.demirelint.yorunge.R

@Composable
fun YorungeUygulamasi(model: YorungeViewModel) {
    val durum by model.durum.collectAsStateWithLifecycle()
    var bilgiAcik by rememberSaveable { mutableStateOf(false) }
    var katalogAcik by rememberSaveable { mutableStateOf(false) }
    val kayit = rememberSaveableStateHolder()
    val mesajlar = remember { SnackbarHostState() }
    val hata = stringResource(R.string.favori_hatasi)
    LaunchedEffect(durum.favoriHatasi) {
        if (durum.favoriHatasi) {
            mesajlar.showSnackbar(hata)
            model.favoriHatasiniKapat()
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.Center) {
            when {
                durum.okumaHatasi -> Text(stringResource(R.string.katalog_hatasi))
                !durum.hazir -> CircularProgressIndicator()
                katalogAcik -> kayit.SaveableStateProvider("katalog") {
                    BackHandler { katalogAcik = false }
                    KatalogEkrani(durum.uydular, durum.seciliNo, durum.favoriler,
                        model::favoriDegistir, sec = {
                            model.uyduSec(it)
                            katalogAcik = false
                        }, geri = { katalogAcik = false })
                }
                else -> kayit.SaveableStateProvider("kesif") {
                    KesifEkrani(durum, model, ara = { katalogAcik = true }, bilgiAc = { bilgiAcik = true })
                }
            }
            if (bilgiAcik) YorungeTurleri { bilgiAcik = false }
            SnackbarHost(mesajlar, Modifier.align(Alignment.BottomCenter))
        }
    }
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
