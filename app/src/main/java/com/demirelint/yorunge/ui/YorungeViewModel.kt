package com.demirelint.yorunge.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.demirelint.yorunge.data.FavoriDeposu
import java.io.IOException
import com.demirelint.yorunge.data.UyduDeposu
import com.demirelint.yorunge.orbit.SimulasyonSaati
import com.demirelint.yorunge.data.YorungeVerisi
import java.time.Instant
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class YorungeViewModel(
    private val depo: UyduDeposu,
    private val favoriDeposu: FavoriDeposu
) : ViewModel() {
    private val _durum = MutableStateFlow(EkranDurumu())
    val durum = _durum.asStateFlow()

    private var veri = YorungeVerisi(emptyMap())
    private var saat = SimulasyonSaati()
    private var seciliNo = 25544
    private var odakSayisi = 0
    private var gorunur = false
    private var hesapIsi: Job? = null

    init {
        viewModelScope.launch {
            favoriDeposu.favoriler.collect { numaralar ->
                _durum.value = _durum.value.copy(favoriler = numaralar)
            }
        }
        viewModelScope.launch {
            try {
                val uydular = withContext(Dispatchers.IO) { depo.katalogOku() }
                veri = withContext(Dispatchers.IO) { depo.yorungeleriOku() }
                _durum.value = _durum.value.copy(uydular = uydular, sonKayit = veri.sonKayit)
                hesaplamayiBaslat()
            } catch (iptal: CancellationException) {
                throw iptal
            } catch (hata: Exception) {
                _durum.value = EkranDurumu(okumaHatasi = true)
            }
        }
    }

    fun ekranaDon() {
        gorunur = true
        hesaplamayiBaslat()
    }

    fun ekrandanAyril(donuyor: Boolean) {
        gorunur = false
        hesapIsi?.cancel()
        if (!donuyor && !saat.simdi) saat = saat.duraklat(_durum.value.an)
    }

    fun uyduSec(no: Int) {
        seciliNo = no
        odakSayisi++
        hesaplamayiBaslat()
    }

    fun favoriDegistir(no: Int) {
        viewModelScope.launch {
            try {
                favoriDeposu.degistir(no)
            } catch (hata: IOException) {
                _durum.value = _durum.value.copy(favoriHatasi = true)
            }
        }
    }

    fun favoriHatasiniKapat() {
        _durum.value = _durum.value.copy(favoriHatasi = false)
    }

    fun duraklatVeyaSurdur() {
        if (saat.duraklatildi) hizSec(saat.carpan)
        else {
            saat = saat.duraklat(_durum.value.an)
            hesaplamayiBaslat()
        }
    }

    fun hizSec(hiz: Int) {
        saat = saat.hizSec(hiz, SystemClock.elapsedRealtime(), Instant.now())
        hesaplamayiBaslat()
    }

    fun veriZamaninaGit() {
        val referans = _durum.value.referansAni ?: return
        saat = SimulasyonSaati().duraklat(referans)
        odakSayisi++
        hesaplamayiBaslat()
    }

    fun verileriYenile() {
        if (_durum.value.yenileme == Yenileme.SURUYOR) return
        _durum.value = _durum.value.copy(yenileme = Yenileme.SURUYOR)
        viewModelScope.launch {
            try {
                val yeni = withContext(Dispatchers.IO) { depo.yenile(veri) }
                val adet = yeni.hesaplar.count { (no, hesap) -> veri.hesaplar[no] != hesap }
                veri = yeni
                _durum.value = _durum.value.copy(
                    yenileme = if (adet > 0) Yenileme.GUNCELLENDI else Yenileme.AYNI,
                    sonKayit = veri.sonKayit, guncellenen = adet
                )
                if (adet > 0) hesaplamayiBaslat()
            } catch (iptal: CancellationException) {
                throw iptal
            } catch (hata: Exception) {
                _durum.value = _durum.value.copy(yenileme = Yenileme.HATA)
            }
        }
    }

    fun simdiyeDon() {
        saat = SimulasyonSaati()
        hesaplamayiBaslat()
    }

    private fun hesaplamayiBaslat() {
        // Uydu veya hız değiştiğinde eski hesap yeni sonucu ezmemeli.
        hesapIsi?.cancel()
        if (!gorunur || _durum.value.uydular.isEmpty()) return
        val no = seciliNo
        val zaman = saat
        val kayitlar = veri.hesaplar
        val secili = kayitlar[no]
        hesapIsi = viewModelScope.launch {
            val aralikMs = when (zaman.carpan) {
                600 -> 33L
                60 -> 66L
                10 -> 150L
                else -> 500L
            }
            while (isActive) {
                val baslangicMs = SystemClock.elapsedRealtime()
                val an = zaman.an(baslangicMs, Instant.now())
                val (konumlar, iz) = withContext(Dispatchers.Default) {
                    val konumlar = kayitlar.mapNotNull { (no, hesap) ->
                        hesap.konum(an)?.let { no to it }
                    }.toMap()
                    konumlar to secili?.yorunge(an).orEmpty()
                }
                // Saat, çizgi, işaret ve panel tek güncellemeyle aynı ana geçer.
                _durum.value = _durum.value.copy(seciliNo = no, saat = zaman, an = an,
                    konumlar = konumlar, iz = iz, hazir = true, odakSayisi = odakSayisi,
                    referansAni = secili?.referansAni, kaynak = secili?.kayit?.kaynak,
                    turDakika = secili?.turDakika)
                if (zaman.duraklatildi) break
                // Hesap için geçen süreyi ikinci kez bekleme.
                val hesapMs = SystemClock.elapsedRealtime() - baslangicMs
                delay((aralikMs - hesapMs).coerceAtLeast(1L))
            }
        }
    }
}
