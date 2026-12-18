package com.demirelint.yorunge.orbit

import java.time.Instant

// Şimdi modunda cihaz saatini izleriz. Simülasyonda ise seçilen başlangıca
// yalnızca geçen süreyi ekleriz. Böylece yavaş bir çizim saati geri bırakmaz.
data class SimulasyonSaati(
    val carpan: Int = 1,
    val duraklatildi: Boolean = false,
    private val baslangic: Instant? = null,
    private val baslangicMs: Long = 0
) {
    val simdi get() = baslangic == null

    fun an(gecenMs: Long, cihazAni: Instant): Instant {
        val ilk = baslangic ?: return cihazAni
        if (duraklatildi) return ilk
        return ilk.plusMillis((gecenMs - baslangicMs) * carpan)
    }

    // Yeni hız, başlangıçtan beri geçen bütün süreye uygulanmaz.
    fun hizSec(yeniHiz: Int, gecenMs: Long, cihazAni: Instant): SimulasyonSaati {
        require(yeniHiz in hizlar)
        if (simdi && yeniHiz == 1) return this
        return SimulasyonSaati(yeniHiz, false, an(gecenMs, cihazAni), gecenMs)
    }

    fun duraklat(gosterilenAn: Instant) = SimulasyonSaati(carpan, true, gosterilenAn)

    companion object {
        val hizlar = listOf(1, 10, 60, 600)
    }
}
