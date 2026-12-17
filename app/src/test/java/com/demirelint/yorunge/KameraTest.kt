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
        val arka = kamera.dondur(PI.toFloat(), 0f)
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
        val yakin = kamera.yakinlastir(2f)
        assertEquals(1.7f, yakin.olcek, 0.0001f)
        assertEquals(kamera.yansit(nokta), yakin.yansit(nokta))
    }

    @Test fun yakinlasirkenDokunulanYuzeyPikseliSabitKalir() {
        val yuzey = Nokta(0.48, 0.36, 0.8)
        val ilk = Kamera(0.19f, -0.1f, 0.87f)
        val yer = ilk.yansit(yuzey)
        val son = ilk.yakinlastir(3f, yer.x, yer.y)
        val yeni = son.yansit(yuzey)
        assertEquals(yer.x * ilk.olcek, yeni.x * son.olcek, 0.0001f)
        assertEquals(yer.y * ilk.olcek, yeni.y * son.olcek, 0.0001f)
        val geri = son.yakinlastir(1f / 3f, yeni.x, yeni.y)
        assertEquals(ilk.enlem, geri.enlem, 0.0001f)
        assertEquals(ilk.boylam, geri.boylam, 0.0001f)
    }

    @Test fun uzaydaMerkezKorunurVeKutupAcisiSonluKalir() {
        val yakin = kamera.yakinlastir(20f, 1.2f, -0.4f)
        assertEquals(kamera.copy(olcek = 7f), yakin)
        assertEquals(0.09f, kamera.yakinlastir(0.001f).olcek)
        val kutup = Kamera(1.55f, 2.8f, 0.9f).yakinlastir(1.5f, 0f, 0.04f)
        assertTrue(kutup.enlem.isFinite() && kutup.boylam.isFinite())
        assertEquals(kutup, kutup.yakinlastir(1f, 0.4f, -0.45f))
    }

    @Test fun doguVeKuzeyDogruYonde() {
        assertEquals(1.0f, kamera.yansit(Nokta(1.0, 0.0, 0.0)).x)
        assertEquals(1.0f, kamera.yansit(Nokta(0.0, 1.0, 0.0)).y)
    }
}
