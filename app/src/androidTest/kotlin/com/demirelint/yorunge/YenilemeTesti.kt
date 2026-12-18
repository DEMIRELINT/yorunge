package com.demirelint.yorunge

import androidx.lifecycle.viewModelScope
import androidx.test.platform.app.InstrumentationRegistry
import com.demirelint.yorunge.data.*
import com.demirelint.yorunge.ui.Yenileme
import com.demirelint.yorunge.ui.YorungeViewModel
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class YenilemeTesti {
    private val baglam = InstrumentationRegistry.getInstrumentation().targetContext
    private val dosya = File(baglam.cacheDir, "test-yorungeler.json")
    private val onbellek = YorungeOnbellegi(dosya)

    @After fun temizle() { dosya.delete() }

    @Test fun bozukDosyaPaketliVeriyeDoner() {
        dosya.writeText("{bozuk")
        val veri = UyduDeposu(baglam, onbellek).yorungeleriOku()
        assertNull(veri.sonKayit)
        assertEquals(30, veri.hesaplar.size)
    }

    @Test fun yazilanKopyaTekrarOkunur() {
        val depo = UyduDeposu(baglam, onbellek)
        val ilk = depo.yorungeleriOku()
        val kayit = ilk.hesaplar.getValue(25544).kayit
        val yeniSatir = kayit.ilkSatir.replaceRange(20, 23, "351")
        val toplam = yeniSatir.take(68).sumOf { if (it == '-') 1 else it.digitToIntOrNull() ?: 0 }
        val yeni = kayit.copy(ilkSatir = yeniSatir.take(68) + toplam % 10)
        val sonuc = yeniVeriyiKaydet(ilk, listOf(yeni), onbellek::yaz)
        val okunan = depo.yorungeleriOku()
        assertEquals(sonuc.sonKayit, okunan.sonKayit)
        assertEquals(30, okunan.hesaplar.size)
        assertEquals(yeni, okunan.hesaplar[25544]?.kayit)
    }

    @Test fun ciftDokunmaTekIstekBaslatirVeHataVeriyiKorur() = runBlocking {
        val sayac = AtomicInteger()
        val yanit = CompletableDeferred<Unit>()
        val servis = SatNogsApi {
            sayac.incrementAndGet()
            yanit.await()
            throw IOException("Bağlantı kesildi")
        }
        val depo = UyduDeposu(baglam, onbellek, lazyOf(servis))
        val model = YorungeViewModel(depo, FavoriDeposu(baglam))
        try {
            withContext(Dispatchers.Main) { model.ekranaDon() }
            val once = withTimeout(6000) { model.durum.first { it.hazir } }
            withContext(Dispatchers.Main) {
                model.verileriYenile()
                model.verileriYenile()
            }
            yanit.complete(Unit)
            val sonra = withTimeout(6000) { model.durum.first { it.yenileme == Yenileme.HATA } }
            assertEquals(1, sayac.get())
            assertEquals(once.referansAni, sonra.referansAni)
            assertEquals(once.sonKayit, sonra.sonKayit)
            assertEquals(30, sonra.konumlar.size)
        } finally {
            model.viewModelScope.cancel()
        }
    }
}
