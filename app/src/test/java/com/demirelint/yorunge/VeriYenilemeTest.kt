package com.demirelint.yorunge

import com.demirelint.yorunge.data.*
import com.demirelint.yorunge.orbit.YorungeHesabi
import com.demirelint.yorunge.ui.EkranDurumu
import com.google.gson.Gson
import java.io.File
import java.io.IOException
import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class VeriYenilemeTest {
    private val liste = Gson().fromJson(File("src/main/assets/orbits.json").readText(),
        Array<YorungeKaydi>::class.java).toList()
    private val ilk = YorungeVerisi(liste.associate { it.no to requireNotNull(YorungeHesabi.olustur(it)) })

    // Testte referans gününü değiştirdikten sonra 69. karakteri yeniden hesapla.
    private fun kontrolEkle(satir: String): String {
        val toplam = satir.take(68).sumOf { if (it == '-') 1 else it.digitToIntOrNull() ?: 0 }
        return satir.take(68) + toplam % 10
    }

    private fun gunKaydir(kayit: YorungeKaydi, fark: Int): YorungeKaydi {
        val satir = kayit.ilkSatir
        val gun = satir.substring(20, 23).toInt() + fark
        return kayit.copy(ilkSatir = kontrolEkle(satir.replaceRange(20, 23, gun.toString())))
    }

    @Test fun yirmiSekizYeniBirEskiBirBozukVeTekrar() {
        val gelen = liste.mapIndexed { i, kayit ->
            when (i) {
                0 -> gunKaydir(kayit, -1)
                1 -> kayit.copy(ikinciSatir = "bozuk")
                else -> gunKaydir(kayit, 1)
            }
        }
        var yazmaSayisi = 0
        val yeni = yeniVeriyiKaydet(ilk, gelen) { yazmaSayisi++ }
        assertEquals(30, yeni.hesaplar.size)
        assertEquals(28, yeni.hesaplar.count { (no, hesap) -> ilk.hesaplar[no] != hesap })
        for (kayit in liste.take(2)) assertEquals(kayit, yeni.hesaplar[kayit.no]?.kayit)
        val tekrar = yeniVeriyiKaydet(yeni, gelen) { yazmaSayisi++ }
        assertEquals(yeni.sonKayit, tekrar.sonKayit)
        assertEquals(1, yazmaSayisi)
    }

    @Test fun kayitYazilmazsaBasariYok() {
        val gelen = listOf(gunKaydir(liste.first(), 1))
        assertThrows(IOException::class.java) {
            yeniVeriyiKaydet(ilk, gelen) { throw IOException("Yazma hatası") }
        }
        assertNull(ilk.sonKayit)
        assertEquals(liste.first(), ilk.hesaplar[25544]?.kayit)
    }

    @Test fun sayisalAlaniBozukTleReddedilir() {
        val kayit = liste.first()
        val satir = kontrolEkle(kayit.ikinciSatir.replaceRange(17, 25, "abcd.xyz"))
        assertNull(YorungeHesabi.olustur(kayit.copy(ikinciSatir = satir)))
        assertThrows(IllegalArgumentException::class.java) {
            yeniVeriyiKaydet(ilk, emptyList()) { fail("Boş yanıt yazıldı") }
        }
    }

    @Test fun yediGunSiniriHerIkiYondeGecerli() {
        val an = Instant.parse("2026-12-16T12:00:00Z")
        val durum = EkranDurumu(referansAni = an, an = an)
        assertFalse(durum.copy(an = an.plusSeconds(604799)).eskiVeri)
        assertTrue(durum.copy(an = an.plusSeconds(604800)).eskiVeri)
        assertTrue(durum.copy(an = an.minusSeconds(604800)).eskiVeri)
    }
}
