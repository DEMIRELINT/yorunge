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

private enum class Ekran { KESIF, KATALOG, AYARLAR, YAKIN }

@Composable
fun YorungeUygulamasi(model: YorungeViewModel) {
    val durum by model.durum.collectAsStateWithLifecycle()
    var ekran by rememberSaveable { mutableStateOf(Ekran.KESIF) }
    val geri = { ekran = Ekran.KESIF }
    BackHandler(ekran != Ekran.KESIF, onBack = geri)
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
                ekran == Ekran.YAKIN -> durum.secili?.let { YakinGorunum(it.model, geri) }
                ekran == Ekran.AYARLAR -> AyarlarEkrani(durum, model::verileriYenile, geri)
                ekran == Ekran.KATALOG -> kayit.SaveableStateProvider("katalog") {
                    KatalogEkrani(durum.uydular, durum.seciliNo, durum.favoriler,
                        model::favoriDegistir, sec = {
                            model.uyduSec(it)
                            geri()
                        }, geri = geri)
                }
                else -> kayit.SaveableStateProvider("kesif") {
                    KesifEkrani(durum, model, ara = { ekran = Ekran.KATALOG },
                        bilgiAc = { ekran = Ekran.AYARLAR }, yakinAc = { ekran = Ekran.YAKIN })
                }
            }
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
