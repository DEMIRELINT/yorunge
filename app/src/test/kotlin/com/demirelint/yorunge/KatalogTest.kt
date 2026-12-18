package com.demirelint.yorunge

import com.demirelint.yorunge.data.Uydu
import com.demirelint.yorunge.data.YorungeKaydi
import com.demirelint.yorunge.orbit.YorungeHesabi
import com.demirelint.yorunge.ui.katalogFiltrele
import com.google.gson.Gson
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class KatalogTest {
    private val uydular = Gson().fromJson(File("src/main/assets/catalog.json").readText(),
        Array<Uydu>::class.java).toList()
    private val kayitlar = Gson().fromJson(File("src/main/assets/orbits.json").readText(),
        Array<YorungeKaydi>::class.java)

    @Test fun otuzBenzersizUyduVeGecerliKayit() {
        val numaralar = uydular.map { it.no }.toSet()
        assertEquals(30, uydular.size)
        assertEquals(30, numaralar.size)
        assertEquals(30, kayitlar.size)
        assertEquals(numaralar, kayitlar.map { it.no }.toSet())
        assertEquals(7, uydular.map { it.grup }.distinct().size)
        assertEquals(mapOf("LEO" to 23, "MEO" to 4, "GEO" to 3),
            uydular.groupingBy { it.tur }.eachCount())
        kayitlar.forEach {
            val hesap = requireNotNull(YorungeHesabi.olustur(it)) { "Geçersiz kayıt: ${it.no}" }
            assertNotNull(hesap.konum(hesap.referansAni))
        }
    }

    @Test fun turkceVeAlternatifAdlar() {
        fun ara(ad: String) = katalogFiltrele(uydular, ad).map { it.no }.toSet()
        assertEquals(setOf(39152, 60472, 35935), ara("turkiye"))
        for (ad in listOf("iss", "25544", "Zarya", "uluslararası uzay", "ISS")) {
            assertEquals(setOf(25544), ara(ad))
        }
        assertEquals(setOf(28474), ara("gps biir 13"))
        assertEquals(setOf(39152), ara("TURKSAT3Usat"))
    }

    @Test fun filtrelerBirlikteCalisir() {
        fun say(tur: String?) = katalogFiltrele(uydular, grup = "Meteoroloji", tur = tur).size
        assertEquals(listOf(5, 2, 3, 0), listOf(null, "GEO", "LEO", "MEO").map(::say))
        val favori = katalogFiltrele(uydular, grup = "Meteoroloji", favoriler = setOf(25544, 51850))
        assertEquals("GOES-18", favori.single().ad)
        assertTrue(katalogFiltrele(uydular, favoriler = emptySet()).isEmpty())
    }
}
