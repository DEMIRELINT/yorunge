package com.demirelint.yorunge.globe

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.demirelint.yorunge.orbit.Konum
import kotlin.math.min

internal fun Kamera.ekranYeri(konum: Konum, boyut: IntSize): Offset? {
    val yaricap = min(boyut.width, boyut.height) * olcek / 2
    val p = yansit(konum.nokta)
    if (!p.kadrajda(yaricap, boyut.width, boyut.height)) return null
    return Offset(boyut.width / 2f + p.x * yaricap, boyut.height / 2f - p.y * yaricap)
}

internal fun Kamera.dokunulanlar(
    konumlar: Map<Int, Konum>, boyut: IntSize, dokunus: Offset, yogunluk: Float
): List<Int> {
    data class Aday(val no: Int, val yer: Offset, val mesafe: Float)

    val adaylar = konumlar.mapNotNull { (no, konum) ->
        val yer = ekranYeri(konum, boyut) ?: return@mapNotNull null
        val mesafe = (yer - dokunus).getDistance() / yogunluk
        if (mesafe <= 24f) Aday(no, yer, mesafe) else null
    }
    val yakin = adaylar.minByOrNull { it.mesafe } ?: return emptyList()

    // 24 dp parmak payıdır. Yalnızca noktalar örtüşüyor ve dokunma
    // ikisine de hemen hemen aynı uzaklıktaysa etiketlerle seçim sun.
    return adaylar.filter {
        it.mesafe - yakin.mesafe <= 1.5f && (it.yer - yakin.yer).getDistance() <= 4f * yogunluk
    }.sortedBy { it.yer.y }.map { it.no }
}
