package com.demirelint.yorunge.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.demirelint.yorunge.data.FavoriDeposu
import com.demirelint.yorunge.data.Uydu
import java.io.IOException
import com.demirelint.yorunge.data.UyduDeposu
import com.demirelint.yorunge.orbit.Konum
import com.demirelint.yorunge.orbit.Nokta
import com.demirelint.yorunge.orbit.SimulasyonSaati
import com.demirelint.yorunge.orbit.YorungeHesabi
import java.time.Instant
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EkranDurumu(
    val uydular: List<Uydu> = emptyList(),
    val seciliNo: Int = 25544,
    val saat: SimulasyonSaati = SimulasyonSaati(),
    val an: Instant = Instant.now(),
    val konumlar: Map<Int, Konum> = emptyMap(),
    val iz: List<Nokta> = emptyList(),
    val favoriler: Set<Int> = emptySet(),
    val favoriHatasi: Boolean = false,
    val referansAni: Instant? = null,
    val kaynak: String? = null,
    val turDakika: Double? = null,
    val odakSayisi: Int = 0,
    val hazir: Boolean = false,
    val okumaHatasi: Boolean = false
) {
    val secili get() = uydular.find { it.no == seciliNo }
    val konum get() = konumlar[seciliNo]
}

class YorungeViewModel(
    private val depo: UyduDeposu,
    private val favoriDeposu: FavoriDeposu
) : ViewModel() {
    private val _durum = MutableStateFlow(EkranDurumu())
    val durum = _durum.asStateFlow()

    private var hesaplar = emptyMap<Int, YorungeHesabi>()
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
                hesaplar = withContext(Dispatchers.IO) { depo.yorungeleriOku() }
                _durum.value = _durum.value.copy(uydular = uydular)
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
        val kayitlar = hesaplar
        val secili = kayitlar[no]
        hesapIsi = viewModelScope.launch {
            while (isActive) {
                val an = zaman.an(SystemClock.elapsedRealtime(), Instant.now())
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
                delay(when (zaman.carpan) {
                    600 -> 40L
                    60 -> 80L
                    10 -> 160L
                    else -> 500L
                })
            }
        }
    }
}
