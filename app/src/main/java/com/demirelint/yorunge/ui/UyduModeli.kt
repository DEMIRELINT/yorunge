package com.demirelint.yorunge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R
import com.demirelint.yorunge.data.Uydu
import com.demirelint.yorunge.globe.CizimYuzeyi
import com.demirelint.yorunge.globe.KameraDugmeleri
import com.demirelint.yorunge.globe.ModelBakisi
import com.demirelint.yorunge.globe.ModelCizici

private val bakisKaydi = listSaver<ModelBakisi, Float>(
    save = { listOf(it.yatay, it.dikey, it.olcek, it.x, it.y) },
    restore = { ModelBakisi(it[0], it[1], it[2], it[3], it[4]) }
)

@Composable
internal fun modelBakisiniHatirla(no: Int) = key(no) {
    rememberSaveable(stateSaver = bakisKaydi) { mutableStateOf(ModelBakisi()) }
}

@Composable
internal fun UyduModeli(
    uydu: Uydu, bakis: MutableState<ModelBakisi>, tamEkran: Boolean,
    ekranDegistir: () -> Unit, modifier: Modifier = Modifier
) {
    var kamera by bakis
    val baglam = LocalContext.current
    var hazir by remember(uydu.model) { mutableStateOf(false) }
    val cizici = remember(uydu.model) { ModelCizici(baglam.assets, uydu.model) { hazir = true } }
    val aciklama = stringResource(R.string.model_aciklama, uydu.ad)
    val olcek = stringResource(R.string.model_olcegi, (kamera.olcek * 100).toInt())
    val saga = stringResource(R.string.saga)
    val sola = stringResource(R.string.sola)
    val tur = stringResource(if (uydu.modelKaynagi == null) R.string.temsili_model else R.string.nasa_modeli)

    Column(modifier.clipToBounds()) {
        if (tamEkran) {
            Row(Modifier.fillMaxWidth()
                .padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = ekranDegistir) {
                    Icon(painterResource(R.drawable.geri), stringResource(R.string.geri))
                }
                Column(Modifier.weight(1f)) {
                    Text(uydu.ad, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(tur, style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().semantics {
                contentDescription = aciklama
                if (hazir) stateDescription = olcek
                customActions = listOf(
                    CustomAccessibilityAction(sola) { kamera = kamera.dondur(-25f, 0f); true },
                    CustomAccessibilityAction(saga) { kamera = kamera.dondur(25f, 0f); true }
                )
            }.modelHareketleri(bakis)) {
                CizimYuzeyi(cizici) { yuzey ->
                    if (cizici.kamera != kamera) {
                        cizici.kamera = kamera
                        yuzey.requestRender()
                    }
                }
                if (!hazir) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
            }
            if (!tamEkran) {
                Row(Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 12.dp, end = 72.dp)
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.87f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.kup), null, Modifier.size(17.dp),
                        tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(6.dp))
                    Text(tur, style = MaterialTheme.typography.labelLarge)
                }
                FilledIconButton(onClick = ekranDegistir,
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        contentColor = MaterialTheme.colorScheme.onSurface)) {
                    Icon(painterResource(R.drawable.tam_ekran), stringResource(R.string.tam_ekran))
                }
            }
            KameraDugmeleri(kamera.olcek, ModelBakisi.EN_UZAK, ModelBakisi.EN_YAKIN, 1.25f,
                yakinlik = { kamera = kamera.yakinlastir(it) },
                odakAdi = stringResource(R.string.model_odak), odak = { kamera = ModelBakisi() }, dikey = !tamEkran)
        }
    }
}

// Tek parmak modeli döndürür. İki parmakla aynı anda yakınlaştırıp kaydırabilirsin.
private fun Modifier.modelHareketleri(bakis: MutableState<ModelBakisi>) = pointerInput(bakis) {
    awaitEachGesture {
        awaitFirstDown()
        val kisa = minOf(size.width, size.height).toFloat()
        do {
            val olay = awaitPointerEvent()
            val kayma = olay.calculatePan() / kisa
            val merkez = olay.calculateCentroid(useCurrent = false)
            if (merkez != Offset.Unspecified && olay.changes.any { it.pressed }) {
                val odak = (merkez - Offset(size.width / 2f, size.height / 2f)) / kisa
                val kamera = bakis.value
                bakis.value = if (olay.changes.size > 1) {
                    kamera.yakinlastir(olay.calculateZoom(), odak.x, odak.y, kayma.x, kayma.y)
                } else {
                    kamera.dondur(kayma.x * 180f, kayma.y * 180f)
                }
                olay.changes.forEach { it.consume() }
            }
        } while (olay.changes.any { it.pressed })
    }
}
