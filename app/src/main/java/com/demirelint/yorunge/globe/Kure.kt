package com.demirelint.yorunge.globe

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R
import com.demirelint.yorunge.ui.EkranDurumu
import kotlin.math.*

internal class KureBakisi(ilk: Kamera, secim: Int) {
    val kamera = mutableStateOf(ilk)
    val sonSecim = mutableIntStateOf(secim)
}

private val kameraKaydi = listSaver<KureBakisi, Number>(
    save = { bakis ->
        val k = bakis.kamera.value
        listOf(k.enlem, k.boylam, k.olcek, bakis.sonSecim.intValue)
    },
    restore = { KureBakisi(Kamera(it[0].toFloat(), it[1].toFloat(), it[2].toFloat()), it[3].toInt()) }
)

@Composable
internal fun kureBakisiniHatirla(durum: EkranDurumu) = rememberSaveable(saver = kameraKaydi) {
    val kamera = durum.konum?.let { Kamera.odak(it, durum.iz) } ?: Kamera(0f, 0f, 0.88f)
    KureBakisi(kamera, durum.odakSayisi)
}

@Composable
internal fun Kure(
    durum: EkranDurumu, uyduSec: (Int) -> Unit, modifier: Modifier = Modifier,
    bakis: KureBakisi = kureBakisiniHatirla(durum)
) {
    var kamera by bakis.kamera
    var sonSecim by bakis.sonSecim
    var odakIstendi by remember { mutableStateOf(false) }
    var dokunma by remember { mutableIntStateOf(0) }
    var yakinlar by remember { mutableStateOf(emptyList<Int>()) }
    BackHandler(yakinlar.isNotEmpty()) { yakinlar = emptyList() }
    val guncel by rememberUpdatedState(durum)
    val sec by rememberUpdatedState(uyduSec)
    val aciklama = stringResource(R.string.kure)

    LaunchedEffect(durum.odakSayisi, odakIstendi, dokunma) {
        if (sonSecim == durum.odakSayisi && !odakIstendi) return@LaunchedEffect
        yakinlar = emptyList()
        sonSecim = durum.odakSayisi
        val bas = kamera
        val son = durum.konum?.let { Kamera.odak(it, durum.iz) } ?: return@LaunchedEffect
        val fark = son.boylam - bas.boylam
        val kisaYol = atan2(sin(fark), cos(fark))
        animate(0f, 1f, animationSpec = tween(290)) { oran, _ ->
            kamera = Kamera(
                bas.enlem + (son.enlem - bas.enlem) * oran,
                bas.boylam + kisaYol * oran,
                bas.olcek + (son.olcek - bas.olcek) * oran
            )
        }
        odakIstendi = false
    }

    fun degistir(yeni: Kamera) {
        odakIstendi = false
        yakinlar = emptyList()
        dokunma++
        kamera = yeni
    }

    val yakin = stringResource(R.string.yakinlastir)
    val uzak = stringResource(R.string.uzaklastir)
    val bati = stringResource(R.string.bati)
    val dogu = stringResource(R.string.dogu)
    val kameraDurumu = stringResource(R.string.kamera_durum, (kamera.olcek * 100).roundToInt(),
        Math.toDegrees(kamera.enlem.toDouble()), Math.toDegrees(kamera.boylam.toDouble()))
    // Küre büyüdüğünde yörünge ve işaretler başlık veya panelin üzerine taşmasın.
    Box(modifier.clipToBounds().semantics {
        contentDescription = aciklama
        stateDescription = kameraDurumu
        customActions = listOf(
            CustomAccessibilityAction(yakin) { degistir(kamera.yakinlastir(1.4f)); true },
            CustomAccessibilityAction(uzak) { degistir(kamera.yakinlastir(1f / 1.4f)); true },
            CustomAccessibilityAction(bati) { degistir(kamera.dondur(0.4f, 0f)); true },
            CustomAccessibilityAction(dogu) { degistir(kamera.dondur(-0.4f, 0f)); true }
        )
    }
        .pointerInput(Unit) {
            detectTransformGestures { merkez, kayma, yakinlik, _ ->
                val yeni = kamera.olcekle(size, merkez, yakinlik)
                val yaricap = min(size.width, size.height) * yeni.olcek / 2
                degistir(yeni.dondur(kayma.x / yaricap, kayma.y / yaricap))
            }
        }.pointerInput(durum.odakSayisi) {
            var adaylar = emptyList<Int>()
            detectTapGestures(
                // Çift tıklama süresi beklenirken hareket eden noktanın yerini kaybetme.
                onPress = { yer ->
                    adaylar = kamera.dokunulanlar(guncel.konumlar, size, yer, density)
                },
                onDoubleTap = { degistir(kamera.olcekle(size, it, 1.6f)) },
                onTap = {
                    if (adaylar.size == 1) sec(adaylar.first())
                    yakinlar = if (adaylar.size > 1) adaylar else emptyList()
                }
            )
        }
    ) {
        var hazir by remember { mutableStateOf(false) }
        DunyaYuzeyi(kamera) { hazir = true }
        if (hazir) {
            Isaretler(durum, kamera)
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
        Surface(
            Modifier.align(Alignment.BottomStart).padding(12.dp),
            shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        ) {
            Row {
                IconButton(onClick = { degistir(kamera.yakinlastir(1f / 1.5f)) },
                    enabled = kamera.olcek > Kamera.EN_UZAK) {
                    Icon(painterResource(R.drawable.eksi), uzak)
                }
                IconButton(onClick = { degistir(kamera.yakinlastir(1.5f)) },
                    enabled = kamera.olcek < Kamera.EN_YAKIN) {
                    Icon(painterResource(R.drawable.arti), yakin)
                }
            }
        }
        FilledIconButton(
            onClick = { yakinlar = emptyList(); odakIstendi = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).size(48.dp),
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Icon(painterResource(R.drawable.odak), stringResource(R.string.odak))
        }
        if (yakinlar.isNotEmpty()) {
            UyduEtiketleri(durum, kamera, yakinlar) { no ->
                yakinlar = emptyList()
                uyduSec(no)
            }
        }
    }
}

private fun Kamera.olcekle(boyut: IntSize, yer: Offset, oran: Float): Kamera {
    val yaricap = min(boyut.width, boyut.height) * olcek / 2
    return yakinlastir(oran, (yer.x - boyut.width / 2f) / yaricap, (boyut.height / 2f - yer.y) / yaricap)
}

@Composable
private fun DunyaYuzeyi(kamera: Kamera, ilkKare: () -> Unit) {
    val baglam = LocalContext.current
    val cizici = remember { DunyaCizici(baglam.assets, ilkKare) }
    CizimYuzeyi(cizici) {
        // Uydular hareket ettiğinde sabit kalan Dünya'yı yeniden çizmek gerekmez.
        if (cizici.kamera != kamera) {
            cizici.kamera = kamera
            it.requestRender()
        }
    }
}
