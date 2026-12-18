package com.demirelint.yorunge.globe

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.demirelint.yorunge.orbit.Konum
import com.demirelint.yorunge.orbit.Nokta
import kotlin.math.min
import kotlin.math.sqrt

internal fun Kamera.ekranYeri(konum: Konum, boyut: IntSize): Offset? {
    val yaricap = min(boyut.width, boyut.height) * olcek / 2
    val p = yansit(konum.nokta)
    if (!p.kadrajda(yaricap, boyut.width, boyut.height)) return null
    return Offset(boyut.width / 2f + p.x * yaricap, boyut.height / 2f - p.y * yaricap)
}

internal data class Isaret(
    val no: Int, val yer: Offset, val cap: Float, val ucBoyutlu: Boolean
)

// Çizim ve dokunma aynı ekran konumunu ve aynı piksel çapını kullanır.
// Sıfır çap, önizleme yerine küçük nokta çizileceği anlamına gelir.
internal fun Kamera.isaretler(
    konumlar: Map<Int, Konum>, seciliNo: Int, boyut: IntSize, yogunluk: Float
): List<Isaret> {
    if (boyut.width == 0 || boyut.height == 0) return emptyList()
    val yerler = konumlar.mapNotNull { (no, konum) ->
        ekranYeri(konum, boyut)?.let { no to it }
    }
    return yerler.map { (no, yer) ->
        val secili = no == seciliNo
        // Genel görünümde yalnızca seçili işaret için boşluk hesabı gerekir.
        val istenen = if (secili) {
            val yakinlik = olcek * konumlar.getValue(no).nokta.uzaklik()
            if (yakinlik <= 0.7f) return@map Isaret(no, yer, 0f, false)
            (26f + yakinlik * 13f).coerceAtMost(112f)
        } else {
            if (olcek <= 1.3f) return@map Isaret(no, yer, 0f, false)
            (15f + olcek * 4f).coerceAtMost(42f)
        }
        // İki görsel birbirine yaklaşınca önce küçülür, gerekirse noktaya döner.
        val komsu = yerler.minOfOrNull { (diger, p) ->
            if (diger == no) Float.MAX_VALUE else (yer - p).getDistance()
        } ?: Float.MAX_VALUE
        val bosluk = min(min(yer.x, boyut.width - yer.x), min(yer.y, boyut.height - yer.y))
        val pay = 5f * yogunluk // Seçim halkası da kadraj içinde kalsın.
        val cap = minOf(istenen * yogunluk, komsu - pay, 2 * (bosluk - pay))
        val boy = if (cap < 20f * yogunluk) 0f else cap
        Isaret(no, yer, boy, secili && boy >= 64f * yogunluk)
    }
}

internal fun List<Isaret>.dokunulanlar(dokunus: Offset, yogunluk: Float): List<Int> {
    val adaylar = mapNotNull { isaret ->
        val mesafe = (isaret.yer - dokunus).getDistance()
        if (mesafe <= maxOf(24f * yogunluk, isaret.cap / 2)) isaret to mesafe else null
    }
    val (yakin, mesafe) = adaylar.minByOrNull { it.second } ?: return emptyList()
    // Sadece merkezler örtüşürken ve iki uzaklık hemen hemen eşitse adları göster.
    return adaylar.filter { (isaret, uzaklik) ->
        uzaklik - mesafe <= 1.5f * yogunluk &&
            (isaret.yer - yakin.yer).getDistance() <= 4f * yogunluk
    }.sortedBy { it.first.yer.y }.map { it.first.no }
}

private fun Nokta.uzaklik() = sqrt(x * x + y * y + z * z).toFloat()

// Uydu Dünya yüzeyinden daha yüksektedir. Parmağın altındaki küreyi hesaplarken
// yörünge yarıçapını kullanırsak yüksek bir uydu büyütme sırasında kadrajdan kaçmaz.
internal fun Kamera.uyduyuKoru(konum: Konum?, oran: Float): Kamera {
    val nokta = konum?.nokta ?: return yakinlastir(oran)
    val p = yansit(nokta)
    val uzaklik = nokta.uzaklik()
    if (p.z <= 0f || uzaklik == 0f) return yakinlastir(oran)
    return yakinlastir(oran, p.x / uzaklik, p.y / uzaklik)
}
