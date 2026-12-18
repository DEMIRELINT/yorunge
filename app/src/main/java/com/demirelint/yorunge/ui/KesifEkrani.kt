package com.demirelint.yorunge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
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
    ara: () -> Unit, bilgiAc: () -> Unit
) {
    val uydu = durum.secili ?: return
    // Yatay ve dikey düzen aynı kamera bilgilerini kullanır.
    val dunya = kureBakisiniHatirla(durum)
    val bakis = modelBakisiniHatirla(uydu.no)
    var ayrinti by key(uydu.no) { rememberSaveable { mutableStateOf(false) } }
    var tamEkran by rememberSaveable { mutableStateOf(false) }
    val kaydirma = key(uydu.no, ayrinti) { rememberScrollState() }
    BackHandler(ayrinti) {
        if (tamEkran) tamEkran = false else ayrinti = false
    }

    Column(Modifier.fillMaxSize()) {
        if (!tamEkran) KesifBasligi(ara, bilgiAc)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val genis = maxWidth >= 520.dp && maxWidth > maxHeight
            val sahne: @Composable (Modifier) -> Unit = { alan ->
                if (ayrinti) {
                    UyduModeli(uydu, bakis, tamEkran, { tamEkran = !tamEkran }, alan)
                } else {
                    Kure(durum, { no ->
                        if (no == uydu.no) ayrinti = true else model.uyduSec(no)
                    }, alan, dunya)
                }
            }
            val panel: @Composable (Modifier) -> Unit = { alan ->
                if (!tamEkran) {
                    UyduPaneli(durum, model, ayrinti, { ayrinti = it }, ara, bilgiAc, kaydirma, alan)
                }
            }
            if (genis) {
                val panelEni = (maxWidth * 0.42f).coerceIn(280.dp, 430.dp)
                Row {
                    sahne(Modifier.weight(1f).fillMaxHeight())
                    panel(Modifier.width(panelEni).align(Alignment.Bottom))
                }
            } else {
                val sinir = maxHeight * if (ayrinti) 0.61f else 0.65f
                Column {
                    sahne(Modifier.weight(1f).fillMaxWidth())
                    panel(Modifier.fillMaxWidth().heightIn(max = sinir))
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
