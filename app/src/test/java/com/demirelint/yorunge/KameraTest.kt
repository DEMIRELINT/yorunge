package com.demirelint.yorunge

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
