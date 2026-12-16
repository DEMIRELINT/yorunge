package com.demirelint.yorunge.globe

import android.opengl.GLSurfaceView
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.demirelint.yorunge.R
import com.demirelint.yorunge.ui.EkranDurumu
import kotlin.math.*

private val kameraKaydi = listSaver<Kamera, Float>(
    save = { listOf(it.enlem, it.boylam, it.olcek) },
    restore = { Kamera(it[0], it[1], it[2]) }
)

@Composable
fun Kure(durum: EkranDurumu, uyduSec: (Int) -> Unit, modifier: Modifier = Modifier) {
    var kamera by rememberSaveable(stateSaver = kameraKaydi) {
        mutableStateOf(durum.konum?.let { Kamera.odak(it, durum.iz) } ?: Kamera(0f, 0f, 0.88f))
    }
    var sonSecim by rememberSaveable { mutableIntStateOf(durum.odakSayisi) }
    var odakIstendi by remember { mutableStateOf(false) }
    var dokunma by remember { mutableIntStateOf(0) }
    var yakinlar by remember { mutableStateOf(emptyList<Int>()) }
    val guncel by rememberUpdatedState(durum)
    val sec by rememberUpdatedState(uyduSec)
    val aciklama = stringResource(R.string.kure)

    LaunchedEffect(durum.odakSayisi, odakIstendi, dokunma) {
        if (sonSecim == durum.odakSayisi && !odakIstendi) return@LaunchedEffect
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

    val yakin = stringResource(R.string.yakinlastir)
    val uzak = stringResource(R.string.uzaklastir)
    val bati = stringResource(R.string.bati)
    val dogu = stringResource(R.string.dogu)
    val kameraDurumu = stringResource(R.string.kamera_durum, (kamera.olcek * 100).roundToInt(),
        Math.toDegrees(kamera.enlem.toDouble()), Math.toDegrees(kamera.boylam.toDouble()))
    Box(modifier.semantics {
        contentDescription = aciklama
        stateDescription = kameraDurumu
        customActions = listOf(
            CustomAccessibilityAction(yakin) { kamera = kamera.hareket(0f, 0f, 1.4f); true },
            CustomAccessibilityAction(uzak) { kamera = kamera.hareket(0f, 0f, 1f / 1.4f); true },
            CustomAccessibilityAction(bati) { kamera = kamera.hareket(0.4f, 0f, 1f); true },
            CustomAccessibilityAction(dogu) { kamera = kamera.hareket(-0.4f, 0f, 1f); true }
        )
    }
        .pointerInput(Unit) {
            detectTransformGestures { _, kayma, yakinlik, _ ->
                odakIstendi = false
                dokunma++
                val yaricap = min(size.width, size.height) * kamera.olcek / 2
                kamera = kamera.hareket(kayma.x / yaricap, kayma.y / yaricap, yakinlik)
            }
        }.pointerInput(Unit) {
            val esik = 24.dp.toPx()
            detectTapGestures(
                onDoubleTap = { kamera = kamera.hareket(0f, 0f, 1.35f) },
                onTap = { dokunus ->
                    val yaricap = min(size.width, size.height) * kamera.olcek / 2
                    val merkez = Offset(size.width / 2f, size.height / 2f)
                    val adaylar = guncel.konumlar.filterValues { konum ->
                        val p = kamera.yansit(konum.nokta)
                        val yer = merkez + Offset(p.x, -p.y) * yaricap
                        p.gorunur && (yer - dokunus).getDistance() <= esik
                    }.keys.toList()
                    if (adaylar.size == 1) sec(adaylar.first()) else yakinlar = adaylar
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
        FilledIconButton(
            onClick = { odakIstendi = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).size(48.dp),
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Icon(painterResource(R.drawable.odak), stringResource(R.string.odak))
        }
    }
    if (yakinlar.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { yakinlar = emptyList() },
            title = { Text(stringResource(R.string.uydu_sec)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    durum.uydular.filter { it.no in yakinlar }.forEach { uydu ->
                        TextButton(onClick = { uyduSec(uydu.no); yakinlar = emptyList() }) {
                            Text(uydu.ad)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { yakinlar = emptyList() }) { Text(stringResource(R.string.kapat)) }
            }
        )
    }
}

@Composable
private fun DunyaYuzeyi(kamera: Kamera, ilkKare: () -> Unit) {
    val baglam = LocalContext.current
    val cizici = remember { DunyaCizici(baglam.assets, ilkKare) }
    val yuzey = remember {
        GLSurfaceView(baglam).apply {
            setEGLContextClientVersion(2)
            preserveEGLContextOnPause = true
            setRenderer(cizici)
            renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
        }
    }
    LifecycleResumeEffect(yuzey) {
        yuzey.onResume()
        onPauseOrDispose { yuzey.onPause() }
    }
    AndroidView(factory = { yuzey }, modifier = Modifier.fillMaxSize()) {
        // Uydular hareket ettiğinde sabit kalan Dünya'yı yeniden çizmek gerekmez.
        if (cizici.kamera != kamera) {
            cizici.kamera = kamera
            it.requestRender()
        }
    }
}
