package com.demirelint.yorunge.orbit

import com.demirelint.yorunge.data.YorungeKaydi
import java.time.Instant
import kotlin.math.*
import sgp4.SGP4
import sgp4.TLE

// Dünya merkezli nokta. Boylam 0° iken +z, doğu +x, kuzey +y yönüdür.
data class Nokta(val x: Double, val y: Double, val z: Double)

data class Konum(
    val enlem: Double,
    val boylam: Double,
    val irtifaKm: Double,
    val hizKmSn: Double,
    val nokta: Nokta
)

class YorungeHesabi private constructor(val kayit: YorungeKaydi, private val tle: TLE) {
    val referansAni: Instant = tle.epoch.toInstant()
    val turDakika = 1440.0 / tle.n

    // SGP4 her çağrıda kendi ara değerlerini değiştirdiği için aynı nesnede hesaplar sıralıdır.
    @Synchronized
    private fun vektorler(an: Instant): Array<DoubleArray>? {
        val dakika = (an.toEpochMilli() - referansAni.toEpochMilli()) / 60000.0
        val sonuc = tle.getRV(dakika)
        if (tle.sgp4Error != 0 || sonuc.any { v -> v.any { !it.isFinite() } }) return null
        return sonuc
    }

    fun konum(an: Instant): Konum? {
        val (yer, hiz) = vektorler(an) ?: return null
        // Önce Dünya'nın dönüşünü hesaba kat, sonra boylamı Greenwich'e göre ölç.
        val boylam = atan2(yer[1], yer[0]) - donusAcisi(an)
        val yatay = hypot(yer[0], yer[1])
        val z = yer[2]

        // WGS84 elipsoidi üzerinde enlem ve yükseklik birbirine bağlıdır.
        var enlem = atan2(z, yatay)
        repeat(6) {
            enlem = atan2(z + E2 * yaricap(enlem) * sin(enlem), yatay)
        }
        val irtifa = if (yatay > 0.001) {
            yatay / cos(enlem) - yaricap(enlem)
        } else {
            abs(z) - EKVATOR_KM * sqrt(1 - E2)
        }
        if (irtifa < 0 || !irtifa.isFinite()) return null
        return Konum(
            Math.toDegrees(enlem),
            Math.toDegrees(atan2(sin(boylam), cos(boylam))),
            irtifa,
            sqrt(hiz.sumOf { it * it }),
            dunyaNoktasi(yer, donusAcisi(an))
        )
    }

    // Tek bir andaki yörüngeyi çizmek için bütün noktaları aynı Dünya açısıyla döndür.
    // Her örnekte Dünya'yı da döndürmek uydunun yerdeki izini verir.
    fun yorunge(an: Instant): List<Nokta> {
        val aci = donusAcisi(an)
        val adimMs = turDakika * 60_000 / 120
        return (-60..60).map { sira ->
            val yer = vektorler(an.plusMillis((sira * adimMs).roundToLong()))?.first()
                ?: return emptyList()
            dunyaNoktasi(yer, aci)
        }
    }

    private fun dunyaNoktasi(yer: DoubleArray, aci: Double) = Nokta(
        (yer[1] * cos(aci) - yer[0] * sin(aci)) / EKVATOR_KM,
        yer[2] / EKVATOR_KM,
        (yer[0] * cos(aci) + yer[1] * sin(aci)) / EKVATOR_KM
    )

    private fun yaricap(enlem: Double) = EKVATOR_KM / sqrt(1 - E2 * sin(enlem).pow(2))
    private fun donusAcisi(an: Instant) = SGP4.gstime(an.toEpochMilli() / 86400000.0 + 2440587.5)

    companion object {
        const val EKVATOR_KM = 6378.137
        private const val E2 = 0.00669437999014
        private val ustelAlan = Regex("[ +\\-][0-9]{5}[+\\-][0-9]")

        fun olustur(kayit: YorungeKaydi): YorungeHesabi? = runCatching {
            val ilk = kayit.ilkSatir
            val ikinci = kayit.ikinciSatir
            require(satirGecerli(ilk, 1, kayit.no) && satirGecerli(ikinci, 2, kayit.no))
            require(kayit.kaynak.isNotBlank() && kayit.kaynak.length <= 80)
            val yil = ilk.substring(18, 20).toInt()
            val tamYil = if (yil < 57) 2000 + yil else 1900 + yil
            val gunSayisi = java.time.Year.of(tamYil).length()
            require(ilk.substring(20, 32).toDouble() in 1.0..<(gunSayisi + 1.0))
            // Java okuyucu boş veya bozuk sayıları sıfıra çevirebilir. Önce doğrula.
            require(ilk.substring(33, 43).trim().toDouble().isFinite())
            require(ustelAlan.matches(ilk.substring(44, 52)))
            require(ustelAlan.matches(ilk.substring(53, 61)))
            for (indis in listOf(17, 34, 43)) {
                require(ikinci.substring(indis, indis + 8).trim().toDouble() in 0.0..<360.0)
            }
            require(ikinci.substring(8, 16).trim().toDouble() in 0.0..180.0)
            require(ikinci.substring(26, 33).all { it.isDigit() })
            require(ikinci.substring(52, 63).trim().toDouble() in 0.1..18.0)
            val tle = TLE(ilk, ikinci)
            require(tle.parseErrors == null)
            val hesap = YorungeHesabi(kayit, tle)
            require(hesap.konum(hesap.referansAni) != null)
            hesap
        }.getOrNull()

        private fun satirGecerli(satir: String, sira: Int, no: Int): Boolean {
            if (satir.length != 69 || !satir.startsWith("$sira ")) return false
            if (satir.substring(2, 7).trim().toIntOrNull() != no) return false
            // TLE kontrol basamağında her eksi işareti bir, diğer simgeler sıfır sayılır.
            val toplam = satir.take(68).sumOf { if (it == '-') 1 else it.digitToIntOrNull() ?: 0 }
            return toplam % 10 == satir.last().digitToIntOrNull()
        }
    }
}
