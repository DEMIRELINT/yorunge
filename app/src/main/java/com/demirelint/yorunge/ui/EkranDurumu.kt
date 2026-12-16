package com.demirelint.yorunge.ui

import com.demirelint.yorunge.data.Uydu
import com.demirelint.yorunge.orbit.Konum
import com.demirelint.yorunge.orbit.Nokta
import com.demirelint.yorunge.orbit.SimulasyonSaati
import java.time.Instant

enum class Yenileme { BEKLIYOR, SURUYOR, GUNCELLENDI, AYNI, HATA }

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
    val yenileme: Yenileme = Yenileme.BEKLIYOR,
    val sonKayit: Instant? = null,
    val guncellenen: Int = 0,
    val hazir: Boolean = false,
    val okumaHatasi: Boolean = false
) {
    val secili get() = uydular.find { it.no == seciliNo }
    val konum get() = konumlar[seciliNo]
    val eskiVeri get() = referansAni != null &&
        java.time.Duration.between(referansAni, an).abs().toDays() >= 7
}
