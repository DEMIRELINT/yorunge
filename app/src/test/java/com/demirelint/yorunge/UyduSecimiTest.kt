package com.demirelint.yorunge

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.demirelint.yorunge.globe.Kamera
import com.demirelint.yorunge.globe.dokunulanlar
import com.demirelint.yorunge.orbit.Konum
import com.demirelint.yorunge.orbit.Nokta
import org.junit.Assert.*
import org.junit.Test

class UyduSecimiTest {
    private val kamera = Kamera(0f, 0f, 1f)
    private val alan = IntSize(200, 200)
    private fun nokta(x: Double, z: Double = 1.0) =
        Konum(0.0, 0.0, 420.0, 7.6, Nokta(x, 0.0, z))

    private fun sec(x: Float, diger: Double) = kamera.dokunulanlar(
        mapOf(1 to nokta(0.0), 2 to nokta(diger)), alan, Offset(x, 100f), 1f
    )

    @Test fun ayniDokunmaAlanindaEnYakinKazanir() {
        assertEquals(listOf(2), sec(119f, 0.2))
        assertEquals(listOf(1), sec(100f, 0.03))
        assertEquals(listOf(2), sec(103f, 0.03))
    }

    @Test fun ortusenNoktalarAyrilamazsaIkiEtiketGosterilir() {
        assertEquals(listOf(1, 2), sec(101f, 0.02))
        assertEquals(listOf(1, 2), sec(100f, 0.0))
    }

    @Test fun uzaktakiGizliVeAlanDisindakiNoktalarSecilmez() {
        assertTrue(sec(151f, 0.2).isEmpty())
        val noktalar = mapOf(1 to nokta(0.99, -1.0), 2 to nokta(1.1))
        assertTrue(kamera.dokunulanlar(noktalar, alan, Offset(199f, 100f), 1f).isEmpty())
    }
}
