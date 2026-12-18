package com.demirelint.yorunge.ui

import com.demirelint.yorunge.data.Uydu
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

val Turkce = Locale.forLanguageTag("tr-TR")

// İTÜ, itu ve İ-T-Ü aynı sorgu kabul edilir.
private fun String.aramaAnahtari() = Normalizer.normalize(lowercase(Turkce), Normalizer.Form.NFD)
    .replace('ı', 'i').filter { it.isLetterOrDigit() }

fun katalogFiltrele(
    uydular: List<Uydu>,
    sorgu: String = "",
    grup: String? = null,
    tur: String? = null,
    favoriler: Set<Int>? = null
): List<Uydu> {
    val aranan = sorgu.aramaAnahtari()
    val siralama = Collator.getInstance(Turkce).apply { strength = Collator.PRIMARY }
    return uydular.filter { uydu ->
        val alanlar = listOf(uydu.ad, uydu.no.toString(), uydu.kurum, uydu.tamAd.orEmpty()) +
            uydu.digerAdlar
        (grup == null || uydu.grup == grup) &&
            (tur == null || uydu.tur == tur) &&
            (favoriler == null || uydu.no in favoriler) &&
            alanlar.any { aranan in it.aramaAnahtari() }
    }.sortedWith { a, b -> siralama.compare(a.ad, b.ad) }
}
