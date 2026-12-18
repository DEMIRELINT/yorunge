package com.demirelint.yorunge

import com.demirelint.yorunge.orbit.SimulasyonSaati
import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class SimulasyonSaatiTest {
    private val ilk = Instant.parse("2026-12-16T23:59:00Z")
    private val saat = SimulasyonSaati()

    @Test fun onSaniyeSonraDortHizVeGunGecisi() {
        for ((hiz, saniye) in listOf(1 to 10L, 10 to 100L, 60 to 600L, 600 to 6000L)) {
            val secilen = saat.hizSec(hiz, 2000, ilk)
            assertEquals(ilk.plusSeconds(saniye), secilen.an(12000, ilk.plusSeconds(10)))
        }
    }

    @Test fun duraklatVeKaldigiYerdenSurdur() {
        val duran = saat.hizSec(10, 0, ilk).duraklat(ilk)
        assertEquals(ilk, duran.an(80000, ilk.plusSeconds(80)))
        val devam = duran.hizSec(duran.carpan, 80000, ilk.plusSeconds(80))
        assertEquals(ilk.plusSeconds(20), devam.an(82000, ilk.plusSeconds(82)))
    }

    @Test fun normalHizZamaniSifirlamaz() {
        val hizli = saat.hizSec(60, 0, ilk)
        val normal = hizli.hizSec(1, 10000, ilk.plusSeconds(10))
        assertFalse(normal.simdi)
        assertEquals(ilk.plusSeconds(600), normal.an(10000, ilk.plusSeconds(10)))
        assertEquals(ilk.plusSeconds(605), normal.an(15000, ilk.plusSeconds(15)))
    }

    @Test fun simdiCihazSaatiniIzler() {
        val yeni = SimulasyonSaati()
        assertTrue(yeni.simdi)
        assertEquals(1, yeni.carpan)
        assertEquals(ilk, yeni.an(30000, ilk))
    }
}
