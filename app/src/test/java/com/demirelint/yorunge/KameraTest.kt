package com.demirelint.yorunge

import com.demirelint.yorunge.globe.Gorunum
import com.demirelint.yorunge.globe.Kamera
import com.demirelint.yorunge.orbit.Nokta
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI

class KameraTest {
    private val kamera = Kamera(0f, 0f, 0.85f)
    private val nokta = Nokta(0.0, 0.0, 1.06)

    @Test fun arkaYuzNoktayiGizler() {
        assertTrue(kamera.yansit(nokta).gorunur)
        val arka = kamera.hareket(PI.toFloat(), 0f, 1f)
        assertFalse(arka.yansit(nokta).gorunur)
        assertTrue(arka.yansit(Nokta(1.1, 0.0, 0.3)).gorunur)
    }

    @Test fun yalnizcaGorunenVeKadrajdaKalanUyduSecilir() {
        val merkez = Gorunum(0f, 0f, 1f)
        assertTrue(merkez.kadrajda(200f, 400, 200))
        assertFalse(merkez.copy(z = -1f).kadrajda(200f, 400, 200))
        for (yon in listOf(-1f, 1f)) {
            assertFalse(merkez.copy(x = 1.01f * yon).kadrajda(200f, 400, 200))
            assertFalse(merkez.copy(y = 0.51f * yon).kadrajda(200f, 400, 200))
            assertTrue(merkez.copy(y = 0.49f * yon).kadrajda(200f, 400, 200))
        }
    }

    @Test fun yakinlastirmaNoktayiDegistirmez() {
        val yakin = kamera.hareket(0f, 0f, 2f)
        assertEquals(1.7f, yakin.olcek, 0.0001f)
        assertEquals(kamera.yansit(nokta), yakin.yansit(nokta))
    }

    @Test fun doguVeKuzeyDogruYonde() {
        assertEquals(1.0f, kamera.yansit(Nokta(1.0, 0.0, 0.0)).x)
        assertEquals(1.0f, kamera.yansit(Nokta(0.0, 1.0, 0.0)).y)
    }
}
