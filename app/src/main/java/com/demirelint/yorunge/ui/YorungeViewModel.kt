package com.demirelint.yorunge.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.demirelint.yorunge.data.Uydu
import com.demirelint.yorunge.data.UyduDeposu
import com.demirelint.yorunge.orbit.Konum
import com.demirelint.yorunge.orbit.Nokta
import com.demirelint.yorunge.orbit.YorungeHesabi
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class EkranDurumu(
    val uydular: List<Uydu> = emptyList(),
    val seciliNo: Int = 25544,
    val an: Instant = Instant.now(),
    val konumlar: Map<Int, Konum> = emptyMap(),
    val iz: List<Nokta> = emptyList(),
    val okumaHatasi: Boolean = false
) {
    val secili get() = uydular.find { it.no == seciliNo }
    val konum get() = konumlar[seciliNo]
}

class YorungeViewModel(private val depo: UyduDeposu) : ViewModel() {
    private val _durum = MutableStateFlow(EkranDurumu())
    val durum = _durum.asStateFlow()
    private var secimIsi: Job? = null
    private var hesaplar = emptyMap<Int, YorungeHesabi>()

    init {
        viewModelScope.launch {
            try {
                val uydular = withContext(Dispatchers.IO) { depo.katalogOku() }
                hesaplar = withContext(Dispatchers.IO) { depo.yorungeleriOku() }
                _durum.value = hesapla(EkranDurumu(uydular = uydular))
            } catch (hata: Exception) {
                _durum.value = EkranDurumu(okumaHatasi = true)
            }
        }
    }

    private suspend fun hesapla(durum: EkranDurumu) = withContext(Dispatchers.Default) {
        val konumlar = hesaplar.mapNotNull { (no, hesap) ->
            hesap.konum(durum.an)?.let { no to it }
        }.toMap()
        val iz = hesaplar[durum.seciliNo]?.yorunge(durum.an).orEmpty()
        durum.copy(konumlar = konumlar, iz = iz)
    }

    fun uyduSec(no: Int) {
        // Art arda seçimlerde eski sonuç yeni uydunun üzerine yazılmasın.
        secimIsi?.cancel()
        secimIsi = viewModelScope.launch {
            _durum.value = hesapla(_durum.value.copy(seciliNo = no))
        }
    }
}
