package com.demirelint.yorunge.data

import com.demirelint.yorunge.orbit.YorungeHesabi
import java.time.Instant

// Her uydu kendi referans zamanı ile karşılaştırılır. Eksik veya hatalı bir
// kayıt, başka bir uyduya ait geçerli güncellemeyi engellemez.
fun guncelleriSec(
    onceki: Map<Int, YorungeHesabi>,
    gelen: List<YorungeKaydi?>
): Map<Int, YorungeHesabi> {
    val birlesik = onceki.toMutableMap()
    for (kayit in gelen) {
        if (kayit == null) continue
        val eski = birlesik[kayit.no] ?: continue
        val yeni = YorungeHesabi.olustur(kayit) ?: continue
        if (yeni.referansAni > eski.referansAni) birlesik[kayit.no] = yeni
    }
    return birlesik
}

fun yeniVeriyiKaydet(
    onceki: YorungeVerisi,
    gelen: List<YorungeKaydi?>,
    yaz: (SaklananVeri) -> Unit
): YorungeVerisi {
    require(gelen.any { it != null && it.no in onceki.hesaplar && YorungeHesabi.olustur(it) != null })
    val yeni = guncelleriSec(onceki.hesaplar, gelen)
    if (yeni == onceki.hesaplar) return onceki
    val zaman = System.currentTimeMillis()
    // Yazma başarısız olursa çağıran ekran eski verisini ve tarihini korur.
    yaz(SaklananVeri(zaman, yeni.values.map { it.kayit }))
    return YorungeVerisi(yeni, Instant.ofEpochMilli(zaman))
}
