package com.demirelint.yorunge

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.demirelint.yorunge.globe.Kamera
import com.demirelint.yorunge.globe.dokunulanlar
import com.demirelint.yorunge.globe.isaretler
import com.demirelint.yorunge.globe.uyduyuKoru
import com.demirelint.yorunge.orbit.Konum
import com.demirelint.yorunge.orbit.Nokta
import org.junit.Assert.*
import org.junit.Test

class UyduSecimiTest {
    private val kamera = Kamera(0f, 0f, 1f)
    private val alan = IntSize(200, 200)
    private fun nokta(x: Double, z: Double = 1.0) =
        Konum(0.0, 0.0, 420.0, 7.6, Nokta(x, 0.0, z))

    private fun sec(x: Float, diger: Double) = kamera.isaretler(
        mapOf(1 to nokta(0.0), 2 to nokta(diger)), 1, alan, 1f
    ).dokunulanlar(Offset(x, 100f), 1f)

    @Test fun ayniDokunmaAlanindaEnYakinKazanir() {
        assertEquals(listOf(2), sec(119f, 0.2))
        assertEquals(listOf(1), sec(100f, 0.03))
        assertEquals(listOf(2), sec(103f, 0.03))
    }

    @Test fun ortusenNoktalarAyrilamazsaIkiEtiketGosterilir() {
        assertEquals(listOf(1, 2), sec(101f, 0.02))
        assertEquals(listOf(1, 2), sec(100f, 0.0))
    }

    @Test fun noktadanGorseleVeModeleGecis() {
        fun isaret(olcek: Float) = kamera.copy(olcek = olcek)
            .isaretler(mapOf(1 to nokta(0.0)), 1, alan, 1f).single()
        assertEquals(0f, isaret(0.3f).cap)
        assertTrue(isaret(1f).cap > 0 && !isaret(1f).ucBoyutlu)
        val model = isaret(7f)
        assertTrue(model.ucBoyutlu)
        assertEquals(listOf(1), listOf(model).dokunulanlar(Offset(152f, 100f), 1f))
    }

    @Test fun komsuGorsellerBirbirininUstuneBinmez() {
        val yakin = kamera.copy(olcek = 4f)
        val yerler = yakin.isaretler(mapOf(1 to nokta(0.0), 2 to nokta(0.08)), 1, alan, 1f)
        assertTrue(yerler.sumOf { it.cap.toDouble() } / 2 < 32)
        val cakisan = yakin.isaretler(mapOf(1 to nokta(0.0), 2 to nokta(0.01)), 1, alan, 1f)
        assertTrue(cakisan.all { it.cap == 0f })
    }

    @Test fun kenardaHalkaIcinYerBirakilir() {
        val sinir = kamera.copy(olcek = 5f)
        val isaret = sinir.isaretler(mapOf(1 to nokta(0.11)), 1, alan, 1f).single()
        assertTrue(isaret.ucBoyutlu)
        assertTrue(isaret.yer.x + isaret.cap / 2 + 5 <= alan.width)
    }

    @Test fun yuksekUyduBuyuturkenKadrajdaKalir() {
        val uzak = kamera.copy(olcek = 0.14f)
        val geo = nokta(5.0, 4.2)
        val yakin = uzak.uyduyuKoru(geo, 6f)
        val once = uzak.yansit(geo.nokta)
        val sonra = yakin.yansit(geo.nokta)
        assertEquals(once.x * uzak.olcek, sonra.x * yakin.olcek, 0.0001f)
    }

    @Test fun uzaktakiGizliVeAlanDisindakiNoktalarSecilmez() {
        assertTrue(sec(151f, 0.2).isEmpty())
        val noktalar = mapOf(1 to nokta(0.99, -1.0), 2 to nokta(1.1))
        assertTrue(kamera.isaretler(noktalar, 1, alan, 1f).dokunulanlar(Offset(199f, 100f), 1f).isEmpty())
    }
}
