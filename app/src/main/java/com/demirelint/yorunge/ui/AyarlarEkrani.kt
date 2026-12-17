package com.demirelint.yorunge.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R

@Composable
fun AyarlarEkrani(durum: EkranDurumu, yenile: () -> Unit, geri: () -> Unit) {
    var bilgi by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.widthIn(max = 690.dp).fillMaxSize()) {
        Row(Modifier.heightIn(min = 64.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = geri) {
                Icon(painterResource(R.drawable.geri), stringResource(R.string.geri))
            }
            Text(stringResource(R.string.ayarlar), fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall)
        }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 21.dp)
            .padding(top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            VeriBolumu(durum, yenile)
            OutlinedButton(onClick = { bilgi = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(painterResource(R.drawable.bilgi), null)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.turler))
            }
            Baslik(R.string.hakkinda)
            Text(stringResource(R.string.aciklama))
            Text(stringResource(R.string.saat_not))
            Baslik(R.string.kaynaklar)
            durum.secili?.let { Baglanti(stringResource(R.string.gorev_kaynagi, it.ad), it.kaynak) }
            Text(stringResource(R.string.kaynak_not))
            Baglanti("SatNOGS DB", "https://db.satnogs.org/about/")
            Baglanti("CC BY-SA 4.0", "https://creativecommons.org/licenses/by-sa/4.0/")
            Text(stringResource(R.string.doku_not))
            Baglanti("Solar System Scope", "https://www.solarsystemscope.com/textures/")
            Baglanti("CC BY 4.0", "https://creativecommons.org/licenses/by/4.0/")
            Text(stringResource(R.string.model_not))
            durum.secili?.let { uydu ->
                uydu.modelKaynagi?.let { Baglanti(stringResource(R.string.model_kaynak, uydu.ad), it) }
                uydu.onizlemeKaynagi?.let { Baglanti(stringResource(R.string.cizim_kaynak, uydu.ad), it) }
            }
            Baglanti(stringResource(R.string.gorsel_kaynaklar),
                "https://github.com/DEMIRELINT/yorunge/blob/main/GORSELLER.md")
            Text(stringResource(R.string.sgp4_not))
            Baglanti("SGP4 · Unlicense", "https://github.com/aholinch/sgp4")
        }
    }
    if (bilgi) YorungeTurleri { bilgi = false }
}

@Composable
private fun VeriBolumu(durum: EkranDurumu, yenile: () -> Unit) {
    val suruyor = durum.yenileme == Yenileme.SURUYOR
    val hata = durum.yenileme == Yenileme.HATA
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.veri_baslik), style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            val tarih = durum.sonKayit
            if (tarih != null) {
                BilgiSatiri(R.string.son_yenileme, TarihBicimi.format(tarih) + " · " + SaatBicimi.format(tarih))
            } else {
                BilgiSatiri(R.string.paket_tarihi, stringResource(R.string.paket_gunu))
            }
            Text(stringResource(R.string.veri_not), color = MaterialTheme.colorScheme.onSurfaceVariant)
            val mesaj = when (durum.yenileme) {
                Yenileme.HATA -> stringResource(R.string.yenileme_hatasi)
                Yenileme.AYNI -> stringResource(R.string.ayni)
                Yenileme.GUNCELLENDI -> {
                    val onceki = durum.uydular.size - durum.guncellenen
                    val basari = pluralStringResource(R.plurals.yenilendi, durum.guncellenen, durum.guncellenen)
                    if (onceki == 0) basari else basari + " " + pluralStringResource(R.plurals.korundu, onceki, onceki)
                }
                else -> null
            }
            if (mesaj != null) {
                Text(mesaj, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = if (hata) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
            Button(onClick = yenile, enabled = !suruyor,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                if (suruyor) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Icon(painterResource(R.drawable.yenile), null)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(when {
                    hata -> R.string.tekrar
                    suruyor -> R.string.yenileniyor
                    else -> R.string.yenile
                }))
            }
        }
    }
}

@Composable
private fun Baslik(ad: Int) {
    HorizontalDivider(Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.surfaceVariant)
    Text(stringResource(ad), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun Baglanti(ad: String, adres: String) {
    val tarayici = LocalUriHandler.current
    val baglam = LocalContext.current
    TextButton(onClick = {
        try {
            tarayici.openUri(adres)
        } catch (hata: IllegalArgumentException) {
            Toast.makeText(baglam, R.string.baglanti_hatasi, Toast.LENGTH_SHORT).show()
        }
    }, modifier = Modifier.fillMaxWidth()) {
        Text(ad, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Icon(painterResource(R.drawable.dis_baglanti), null, Modifier.size(18.dp))
    }
}
