package com.demirelint.yorunge.globe

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.data.Uydu
import com.demirelint.yorunge.ui.EkranDurumu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
private fun onizlemeler(uydular: List<Uydu>): Map<Int, ImageBitmap> {
    val dosyalar = LocalContext.current.assets
    val resimler by produceState<Map<Int, ImageBitmap>>(emptyMap(), uydular) {
        // Küçük işaretler için 128 piksel yeterli. Çizim sırasında dosya okuma.
        value = withContext(Dispatchers.IO) {
            val ayar = BitmapFactory.Options().apply { inSampleSize = 2 }
            uydular.associate { uydu ->
                val resim = dosyalar.open("onizleme/${uydu.no}.webp").use {
                    BitmapFactory.decodeStream(it, null, ayar)
                }
                uydu.no to requireNotNull(resim).asImageBitmap()
            }
        }
    }
    return resimler
}

@Composable
internal fun Isaretler(durum: EkranDurumu, kamera: Kamera, isaretler: List<Isaret>) {
    val resimler = onizlemeler(durum.uydular)
    val olcer = rememberTextMeasurer()
    val yazi = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
    val vurgu = MaterialTheme.colorScheme.primary
    val zemin = MaterialTheme.colorScheme.background
    val ad = olcer.measure(durum.secili?.ad.orEmpty(), yazi)
    val yol = remember { Path() }
    val maske = remember { Path() }
    Canvas(Modifier.fillMaxSize().graphicsLayer()) {
        val yaricap = size.minDimension * kamera.olcek / 2
        val secili = isaretler.firstOrNull { it.no == durum.seciliNo }
        yol.reset()
        var devam = false
        for (nokta in durum.iz) {
            val p = kamera.yansit(nokta)
            val yer = center + Offset(p.x, -p.y) * yaricap
            if (p.gorunur) {
                if (devam) yol.lineTo(yer.x, yer.y) else yol.moveTo(yer.x, yer.y)
            }
            devam = p.gorunur
        }
        // Çizgi seçili modelin arkasından geçer, gövdenin üstüne taşmaz.
        maske.reset()
        if (secili != null && secili.cap > 0) maske.addOval(Rect(secili.yer, secili.cap / 2))
        clipPath(maske, ClipOp.Difference) {
            drawPath(yol, zemin.copy(alpha = 0.46f), style = Stroke(3.4.dp.toPx()))
            drawPath(yol, vurgu, style = Stroke(1.75.dp.toPx(), cap = StrokeCap.Round))
        }
        for (isaret in isaretler) {
            if (isaret != secili) isaretCiz(isaret, resimler[isaret.no], zemin, null)
        }
        if (secili != null) {
            etiketCiz(secili, ad, zemin)
            isaretCiz(secili, resimler[secili.no], zemin, vurgu)
        }
    }
}

private fun DrawScope.isaretCiz(isaret: Isaret, resim: ImageBitmap?, zemin: Color, vurgu: Color?) {
    val yer = isaret.yer
    val r = isaret.cap / 2
    if (r == 0f || (resim == null && !isaret.ucBoyutlu)) {
        if (vurgu == null) {
            drawCircle(zemin.copy(alpha = 0.82f), 3.7.dp.toPx(), yer)
            drawCircle(Color(0xFFDBEFFF), 2.15.dp.toPx(), yer)
        } else {
            drawCircle(vurgu.copy(alpha = 0.28f), 14.dp.toPx(), yer)
            drawCircle(Color.Black.copy(alpha = 0.36f), 9.dp.toPx(), yer)
            drawCircle(Color.White, 7.5.dp.toPx(), yer)
            drawCircle(vurgu, 5.7.dp.toPx(), yer)
        }
        return
    }
    if (!isaret.ucBoyutlu && resim != null) {
        drawCircle(zemin.copy(alpha = 0.93f), r, yer)
        val cap = (isaret.cap * 0.82f).roundToInt()
        drawImage(resim, dstOffset = IntOffset((yer.x - cap / 2f).roundToInt(), (yer.y - cap / 2f).roundToInt()),
            dstSize = IntSize(cap, cap), filterQuality = FilterQuality.Medium)
    }
    if (vurgu != null) {
        drawCircle(vurgu.copy(alpha = 0.21f), r + 2.dp.toPx(), yer, style = Stroke(4.dp.toPx()))
        drawCircle(vurgu, r, yer, style = Stroke(1.6.dp.toPx()))
    }
}

private fun DrawScope.etiketCiz(isaret: Isaret, ad: TextLayoutResult, zemin: Color) {
    val yer = isaret.yer
    val bosluk = 8.dp.toPx()
    val r = maxOf(bosluk, isaret.cap / 2)
    val kutu = Size(ad.size.width + 2 * bosluk, ad.size.height + bosluk)
    val sag = yer.x + r + bosluk
    val sol = yer.x - r - bosluk - kutu.width
    val x = when {
        sag + kutu.width < size.width -> sag
        sol > 0 -> sol
        else -> yer.x - kutu.width / 2
    }
    val ust = yer.y - kutu.height - r - bosluk
    val y = if (ust > 0) ust else yer.y + r + bosluk
    val kose = Offset(
        x.coerceIn(0f, (size.width - kutu.width).coerceAtLeast(0f)),
        y.coerceIn(0f, (size.height - kutu.height).coerceAtLeast(0f))
    )
    val merkez = kose + Offset(kutu.width / 2, kutu.height / 2)
    val yon = merkez - yer
    if (yon.getDistance() > r) {
        drawLine(Color.White, yer + yon * (r / yon.getDistance()), merkez, 1.dp.toPx())
    }
    drawRoundRect(zemin.copy(alpha = 0.95f), kose, kutu, CornerRadius(bosluk))
    drawText(ad, topLeft = kose + Offset(bosluk, bosluk / 2))
}
