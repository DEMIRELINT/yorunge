package com.demirelint.yorunge.globe

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.semantics.semantics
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
    var boyut by remember { mutableStateOf(IntSize.Zero) }
    val yogunluk = LocalDensity.current.density
    val isaretler = kamera.isaretler(durum.konumlar, durum.seciliNo, boyut, yogunluk)
    val secili = isaretler.firstOrNull { it.no == durum.seciliNo }
    val guncel by rememberUpdatedState(isaretler)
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

    fun olcekle(oran: Float, yer: Offset? = null): Kamera {
        val uyduda = secili != null && (yer == null ||
            (yer - secili.yer).getDistance() <= maxOf(24f * yogunluk, secili.cap / 2))
        if (uyduda) return kamera.uyduyuKoru(durum.konum, oran)
        if (yer == null) return kamera.yakinlastir(oran)
        val yaricap = min(boyut.width, boyut.height) * kamera.olcek / 2
        return kamera.yakinlastir(oran, (yer.x - boyut.width / 2f) / yaricap,
            (boyut.height / 2f - yer.y) / yaricap)
    }
    val parmaklaOlcekle by rememberUpdatedState(::olcekle)

    val yakin = stringResource(R.string.yakinlastir)
    val uzak = stringResource(R.string.uzaklastir)
    val bati = stringResource(R.string.bati)
    val dogu = stringResource(R.string.dogu)
    val kameraDurumu = stringResource(R.string.kamera_durum, (kamera.olcek * 100).roundToInt(),
        Math.toDegrees(kamera.enlem.toDouble()), Math.toDegrees(kamera.boylam.toDouble()))
    // Küre büyüdüğünde yörünge ve işaretler başlık veya panelin üzerine taşmasın.
    Box(modifier.clipToBounds().onSizeChanged { boyut = it }.semantics {
        contentDescription = aciklama
        stateDescription = kameraDurumu
        customActions = listOf(
            CustomAccessibilityAction(yakin) { degistir(olcekle(1.5f)); true },
            CustomAccessibilityAction(uzak) { degistir(olcekle(1f / 1.5f)); true },
            CustomAccessibilityAction(bati) { degistir(kamera.dondur(0.4f, 0f)); true },
            CustomAccessibilityAction(dogu) { degistir(kamera.dondur(-0.4f, 0f)); true }
        )
    }
        .pointerInput(Unit) {
            detectTransformGestures { merkez, kayma, yakinlik, _ ->
                val yeni = parmaklaOlcekle(yakinlik, merkez)
                val yaricap = min(size.width, size.height) * yeni.olcek / 2
                degistir(yeni.dondur(kayma.x / yaricap, kayma.y / yaricap))
            }
        }.pointerInput(durum.odakSayisi) {
            var adaylar = emptyList<Int>()
            detectTapGestures(
                // Çift tıklama süresi beklenirken hareket eden noktanın yerini kaybetme.
                onPress = { yer ->
                    adaylar = guncel.dokunulanlar(yer, density)
                },
                onDoubleTap = { degistir(parmaklaOlcekle(1.6f, it)) },
                onTap = {
                    if (adaylar.size == 1) sec(adaylar.first())
                    yakinlar = if (adaylar.size > 1) adaylar else emptyList()
                }
            )
        }
    ) {
        var hazir by remember { mutableStateOf(false) }
        val model = secili?.takeIf { it.ucBoyutlu }?.let { isaret ->
            val ad = durum.secili?.model ?: return@let null
            val p = kamera.yansit(durum.konum?.nokta ?: return@let null)
            val bakis = ModelBakisi().dondur(p.x * 36f, -p.y * 36f)
            KureModeli(ad, isaret.yer.x, isaret.yer.y, isaret.cap, bakis)
        }
        DunyaYuzeyi(Sahne(kamera, model)) { hazir = true }
        if (hazir) {
            Isaretler(durum, kamera, isaretler)
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
        KameraDugmeleri(kamera.olcek, Kamera.EN_UZAK, Kamera.EN_YAKIN,
            yakinlik = { degistir(olcekle(it)) }, adim = 1.5f,
            odakAdi = stringResource(R.string.odak),
            odak = { yakinlar = emptyList(); odakIstendi = true })
        if (yakinlar.isNotEmpty()) {
            UyduEtiketleri(durum, kamera, yakinlar) { no ->
                yakinlar = emptyList()
                uyduSec(no)
            }
        }
    }
}

@Composable
private fun DunyaYuzeyi(sahne: Sahne, ilkKare: () -> Unit) {
    val baglam = LocalContext.current
    val cizici = remember { DunyaCizici(baglam.assets, ilkKare) }
    CizimYuzeyi(cizici) {
        // Kamera ve yakın plandaki model sabitse Dünya'yı yeniden çizme.
        if (cizici.sahne != sahne) {
            cizici.sahne = sahne
            it.requestRender()
        }
    }
}
