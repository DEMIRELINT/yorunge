package com.demirelint.yorunge

import com.demirelint.yorunge.data.YorungeKaydi
import com.demirelint.yorunge.orbit.YorungeHesabi
import com.demirelint.yorunge.globe.Kamera
import java.time.Instant
import java.util.TimeZone
import org.junit.Assert.*
import org.junit.Test
import sgp4.TLE

class YorungeHesabiTest {
    // SatNOGS arşivindeki 2 Kasım 2026 kayıtları sabit tutularak aynı hesap tekrarlanır.
    private val iss = YorungeKaydi(25544,
        "1 25544U 98067A   26306.75682168  .00005437  00000-0  10620-3 0  9991",
        "2 25544  51.6331 334.3796 0007124 340.7366  19.3352 15.49154261593232",
        "Space-Track.org")
    private val goes = YorungeKaydi(51850,
        "1 51850U 22021A   26306.72796676  .00000000  00000-0  00000+0 0  9992",
        "2 51850   0.0162  82.4437 0000595 210.4703 234.1547  1.00270685  7983",
        "Space-Track.org")
    private val an = Instant.parse("2026-11-03T12:00:00Z")

    @Test fun standartSgp4Vektoru() {
        val tle = TLE(
            "1 00005U 58002B   00179.78495062  .00000023  00000-0  28098-4 0  4753",
            "2 00005  34.2682 348.7242 1859667 331.7664  19.3264 10.82419157413667"
        )
        val (yer, hiz) = tle.getRV(0.0)
        assertArrayEquals(doubleArrayOf(7022.46529266, -1400.08296755, 0.03995155), yer, 1e-6)
        assertArrayEquals(doubleArrayOf(1.893841015, 6.405893759, 4.534807250), hiz, 1e-7)
    }

    @Test fun issReferansKonumu() {
        val konum = requireNotNull(YorungeHesabi.olustur(iss)?.konum(an))
        assertEquals(425.30, konum.irtifaKm, 0.1)
        assertEquals(7.6546, konum.hizKmSn, 0.001)
        assertEquals(-67.3496, konum.boylam, 0.01)
        assertEquals(-5.957, konum.enlem, 0.01)
    }

    @Test fun goesYereGoreSabitKalir() {
        val hesap = requireNotNull(YorungeHesabi.olustur(goes))
        val ilk = requireNotNull(hesap.konum(an))
        val son = requireNotNull(hesap.konum(an.plusSeconds(600)))
        assertEquals(35788.54, ilk.irtifaKm, 0.1)
        assertEquals(3.0745, ilk.hizKmSn, 0.001)
        assertEquals(-137.0218, ilk.boylam, 0.01)
        assertEquals(ilk.boylam, son.boylam, 0.01)
    }

    @Test fun uyusmayanVeBozukKayitReddedilir() {
        assertNull(YorungeHesabi.olustur(iss.copy(ikinciSatir = goes.ikinciSatir)))
        assertNull(YorungeHesabi.olustur(iss.copy(ilkSatir = iss.ilkSatir.dropLast(1) + "9")))
        assertNull(YorungeHesabi.olustur(iss.copy(ilkSatir = "")))
    }

    @Test fun isaretCizgiUzerindeVeOdakta() {
        for (kayit in listOf(iss, goes)) {
            val hesap = requireNotNull(YorungeHesabi.olustur(kayit))
            val konum = requireNotNull(hesap.konum(an))
            val iz = hesap.yorunge(an)
            assertEquals(121, iz.size)
            assertEquals(konum.nokta, iz[60])
            val kamera = Kamera.odak(konum, iz)
            assertTrue(kamera.yansit(konum.nokta).gorunur)
            assertTrue(iz.all {
                val p = kamera.yansit(it)
                kotlin.math.hypot(p.x, p.y) * kamera.olcek < 1f
            })
        }
    }

    @Test fun saatDilimiHesabiEtkilemez() {
        val onceki = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Europe/Istanbul"))
            val konum = requireNotNull(YorungeHesabi.olustur(iss)?.konum(an))
            assertEquals("Europe/Istanbul", TimeZone.getDefault().id)
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            assertEquals(konum, YorungeHesabi.olustur(iss)?.konum(an))
        } finally {
            TimeZone.setDefault(onceki)
        }
    }
}
