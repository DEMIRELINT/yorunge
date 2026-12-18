package com.demirelint.yorunge.globe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.ui.EkranDurumu
import kotlin.math.roundToInt

@Composable
internal fun UyduEtiketleri(
    durum: EkranDurumu, kamera: Kamera, numaralar: List<Int>, sec: (Int) -> Unit
) {
    val renkler = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val boyut = IntSize(constraints.maxWidth, constraints.maxHeight)
        val noktalar = numaralar.mapNotNull { no ->
            val konum = durum.konumlar[no] ?: return@mapNotNull null
            val yer = kamera.ekranYeri(konum, boyut) ?: return@mapNotNull null
            val uydu = durum.uydular.find { it.no == no } ?: return@mapNotNull null
            uydu to yer
        }
        val merkez = noktalar.firstOrNull()?.second ?: return@BoxWithConstraints

        // Noktanın daha boş tarafına yerleş. Kenarda ve kısa yatay ekranda da
        // bütün adlara erişilebilmesi için etiketler gerektiğinde kaydırılır.
        val yogunluk = LocalDensity.current
        val satir = if (yogunluk.fontScale > 1.25f) 72.dp else 54.dp
        val en = minOf(164.dp, maxWidth * 0.44f)
        val boy = minOf(maxHeight, satir * noktalar.size)
        val kaydirma = rememberScrollState()
        val sagda = merkez.x < boyut.width / 2f
        val bas = with(yogunluk) {
            val x = if (sagda) merkez.x + 32.dp.toPx() else merkez.x - en.toPx() - 32.dp.toPx()
            IntOffset(
                x.roundToInt().coerceIn(0, boyut.width - en.roundToPx()),
                (merkez.y - boy.toPx() / 2).roundToInt().coerceIn(0, boyut.height - boy.roundToPx())
            )
        }
        Canvas(Modifier.fillMaxSize()) {
            noktalar.forEachIndexed { i, (_, yer) ->
                val y = bas.y + (i + 0.5f) * satir.toPx() - kaydirma.value
                if (y in 0f..size.height) {
                    val uc = Offset(if (sagda) bas.x.toFloat() else bas.x + en.toPx(), y)
                    drawLine(renkler.background, yer, uc, 3.dp.toPx())
                    drawLine(renkler.primary, yer, uc, 1.4.dp.toPx())
                    drawCircle(renkler.primary, 6.dp.toPx(), yer, style = Stroke(1.6.dp.toPx()))
                }
            }
        }
        Column(Modifier.offset { bas }.width(en).height(boy).verticalScroll(kaydirma)) {
            noktalar.forEach { (uydu, _) ->
                Surface(
                    onClick = { sec(uydu.no) },
                    modifier = Modifier.fillMaxWidth().height(satir).padding(vertical = 3.dp),
                    color = renkler.surface, shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, renkler.primary)
                ) {
                    Box(Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                        Text(uydu.ad, style = MaterialTheme.typography.titleSmall,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
