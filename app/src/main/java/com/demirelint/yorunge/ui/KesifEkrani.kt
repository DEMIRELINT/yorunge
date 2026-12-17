package com.demirelint.yorunge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R
import com.demirelint.yorunge.globe.Kure
import com.demirelint.yorunge.globe.kureBakisiniHatirla

@Composable
fun KesifEkrani(
    durum: EkranDurumu, model: YorungeViewModel,
    ara: () -> Unit, bilgiAc: () -> Unit, yakinAc: () -> Unit
) {
    var ayrinti by rememberSaveable(durum.seciliNo) { mutableStateOf(false) }
    // Panel yana taşındığında da kamera aynı bölgeyi göstersin.
    val bakis = kureBakisiniHatirla(durum)
    BackHandler(ayrinti) { ayrinti = false }
    Column(Modifier.fillMaxSize()) {
        KesifBasligi(ara, bilgiAc)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val genis = maxWidth >= 520.dp && maxWidth > maxHeight
            val panelGenisligi = (maxWidth * 0.42f).coerceIn(280.dp, 430.dp)
            val sinir = if (ayrinti) maxHeight * 0.77f else maxHeight * 0.65f
            if (genis) {
                Row {
                    Kure(durum, model::uyduSec, Modifier.weight(1f).fillMaxHeight(), bakis)
                    UyduPaneli(durum, model, ayrinti, { ayrinti = it }, ara, bilgiAc, yakinAc,
                        Modifier.width(panelGenisligi).align(Alignment.Bottom))
                }
            } else {
                Column {
                    Kure(durum, model::uyduSec, Modifier.weight(1f).fillMaxWidth(), bakis)
                    UyduPaneli(durum, model, ayrinti, { ayrinti = it }, ara, bilgiAc, yakinAc,
                        Modifier.fillMaxWidth().heightIn(max = sinir))
                }
            }
        }
    }
}

@Composable
private fun KesifBasligi(ara: () -> Unit, bilgiAc: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val dar = maxWidth < 360.dp || LocalDensity.current.fontScale > 1.15f
        Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp).heightIn(min = 64.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.yorunge), null, Modifier.size(38.dp))
            Spacer(Modifier.width(9.dp))
            Text(stringResource(R.string.app_name), Modifier.weight(1f),
                style = if (dar) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold)
            if (dar) {
                IconButton(onClick = ara) {
                    Icon(painterResource(R.drawable.ara), stringResource(R.string.ara))
                }
            } else {
                TextButton(onClick = ara, colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface)) {
                    Icon(painterResource(R.drawable.ara), null)
                    Spacer(Modifier.width(7.dp))
                    Text(stringResource(R.string.ara), style = MaterialTheme.typography.titleMedium)
                }
            }
            IconButton(onClick = bilgiAc) {
                Icon(painterResource(R.drawable.menu_dolu), stringResource(R.string.ayarlar))
            }
        }
    }
}
