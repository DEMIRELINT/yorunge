package com.demirelint.yorunge.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.demirelint.yorunge.data.Uydu
import com.demirelint.yorunge.data.UyduDeposu
import com.demirelint.yorunge.orbit.Konum
import com.demirelint.yorunge.orbit.YorungeHesabi
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class EkranDurumu(
    val uydular: List<Uydu> = emptyList(),
    val seciliNo: Int = 25544,
    val an: Instant = Instant.now(),
    val konumlar: Map<Int, Konum> = emptyMap(),
    val okumaHatasi: Boolean = false
) {
    val secili get() = uydular.find { it.no == seciliNo }
    val konum get() = konumlar[seciliNo]
}

class YorungeViewModel(private val depo: UyduDeposu) : ViewModel() {
    private val _durum = MutableStateFlow(EkranDurumu())
    val durum = _durum.asStateFlow()
    private var hesaplar = emptyMap<Int, YorungeHesabi>()

    init {
        viewModelScope.launch {
            try {
                val uydular = withContext(Dispatchers.IO) { depo.katalogOku() }
                hesaplar = withContext(Dispatchers.IO) { depo.yorungeleriOku() }
                val an = Instant.now()
                val konumlar = hesaplar.mapNotNull { (no, hesap) ->
                    hesap.konum(an)?.let { no to it }
                }.toMap()
                _durum.value = EkranDurumu(uydular = uydular, an = an, konumlar = konumlar)
            } catch (hata: Exception) {
                _durum.value = EkranDurumu(okumaHatasi = true)
            }
        }
    }

    fun uyduSec(no: Int) {
        _durum.value = _durum.value.copy(seciliNo = no)
    }
}
