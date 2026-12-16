package com.demirelint.yorunge.globe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.ui.EkranDurumu

@Composable
fun Isaretler(durum: EkranDurumu, kamera: Kamera) {
    val olcer = rememberTextMeasurer()
    val yazi = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
    val vurgu = MaterialTheme.colorScheme.primary
    val zemin = MaterialTheme.colorScheme.background
    val ad = olcer.measure(durum.secili?.ad.orEmpty(), yazi)
    val yol = remember { Path() }
    Canvas(Modifier.fillMaxSize().graphicsLayer()) {
        val yaricap = size.minDimension * kamera.olcek / 2
        fun Gorunum.ekranda() = center + Offset(x, -y) * yaricap

        yol.reset()
        var devam = false
        for (nokta in durum.iz) {
            val p = kamera.yansit(nokta)
            val yer = p.ekranda()
            if (p.gorunur) {
                if (devam) yol.lineTo(yer.x, yer.y) else yol.moveTo(yer.x, yer.y)
            }
            devam = p.gorunur
        }
        // Koyu alt çizgi, açık renkli bulutların üstünde de yörüngeyi görünür tutar.
        drawPath(yol, zemin.copy(alpha = 0.46f), style = Stroke(3.4.dp.toPx()))
        drawPath(yol, vurgu, style = Stroke(1.75.dp.toPx(), cap = StrokeCap.Round))
        for ((no, konum) in durum.konumlar) {
            if (no == durum.seciliNo) continue
            val p = kamera.yansit(konum.nokta)
            if (p.kadrajda(yaricap, size.width.toInt(), size.height.toInt())) {
                drawCircle(zemin.copy(alpha = 0.82f), 3.7.dp.toPx(), p.ekranda())
                drawCircle(Color(0xFFDBEFFF), 2.15.dp.toPx(), p.ekranda())
            }
        }
        val secili = durum.konum?.let { kamera.yansit(it.nokta) } ?: return@Canvas
        if (!secili.kadrajda(yaricap, size.width.toInt(), size.height.toInt())) return@Canvas
        val yer = secili.ekranda()

        val bosluk = 8.dp.toPx()
        val kutu = Size(ad.size.width + 2 * bosluk, ad.size.height + bosluk)
        val sol = if (yer.x + kutu.width + 3 * bosluk < size.width) yer.x + 2 * bosluk
            else yer.x - kutu.width - 2 * bosluk
        val ust = if (yer.y > kutu.height + 4 * bosluk) yer.y - kutu.height - 3 * bosluk
            else yer.y + 3 * bosluk
        val kose = Offset(
            sol.coerceIn(0f, (size.width - kutu.width).coerceAtLeast(0f)),
            ust.coerceIn(0f, (size.height - kutu.height).coerceAtLeast(0f))
        )
        drawLine(Color.White, yer, kose + Offset(kutu.width / 2, kutu.height / 2), 1.dp.toPx())
        drawRoundRect(zemin.copy(alpha = 0.93f), kose, kutu, CornerRadius(bosluk))
        drawText(ad, topLeft = kose + Offset(bosluk, bosluk / 2))
        drawCircle(vurgu.copy(alpha = 0.28f), 14.dp.toPx(), yer)
        drawCircle(Color.Black.copy(alpha = 0.36f), 9.dp.toPx(), yer)
        drawCircle(Color.White, 7.5.dp.toPx(), yer)
        drawCircle(vurgu, 5.7.dp.toPx(), yer)
    }
}
