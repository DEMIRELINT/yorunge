package com.demirelint.yorunge.globe

import com.demirelint.yorunge.orbit.Konum
import com.demirelint.yorunge.orbit.Nokta
import com.demirelint.yorunge.orbit.YorungeHesabi
import kotlin.math.*

data class Gorunum(val x: Float, val y: Float, val z: Float) {
    // Arkadaki bir uydu ancak Dünya'nın silueti dışına çıktığında görünür.
    val gorunur get() = z >= 0f || x * x + y * y >= 1f

    // Görüş alanı dışındaki bir merkez, kenara yakın dokunmalarda aday olamaz.
    fun kadrajda(yaricap: Float, en: Int, boy: Int): Boolean =
        gorunur && abs(x * yaricap) <= en / 2f && abs(y * yaricap) <= boy / 2f
}

data class Kamera(val enlem: Float, val boylam: Float, val olcek: Float) {
    private val sinEnlem = sin(enlem)
    private val cosEnlem = cos(enlem)
    private val sinBoylam = sin(boylam)
    private val cosBoylam = cos(boylam)

    // Aynı dönüşüm hem işaretlere hem yörünge çizgisine uygulanır. Açılar radyandır.
    fun yansit(nokta: Nokta): Gorunum {
        val x = nokta.x * cosBoylam - nokta.z * sinBoylam
        val z = nokta.z * cosBoylam + nokta.x * sinBoylam
        return Gorunum(
            x.toFloat(),
            (nokta.y * cosEnlem - z * sinEnlem).toFloat(),
            (nokta.y * sinEnlem + z * cosEnlem).toFloat()
        )
    }

    fun dondur(dx: Float, dy: Float) = copy(
        enlem = (enlem + dy).coerceIn(-1.56f, 1.56f),
        boylam = (boylam - dx) % (2f * PI.toFloat())
    )

    // x ve y, ekran merkezine göre Dünya yarıçapı cinsinden dokunma noktasıdır.
    fun yakinlastir(oran: Float, x: Float = 0f, y: Float = 0f): Kamera {
        val yeni = copy(olcek = (olcek * oran).coerceIn(EN_UZAK, EN_YAKIN))
        if (olcek == yeni.olcek || (x == 0f && y == 0f)) return yeni

        // Piksel değişmeden kalır, yeni yarıçapa oranı değişir.
        val x2 = x * olcek / yeni.olcek
        val y2 = y * olcek / yeni.olcek
        val r = x * x + y * y
        val r2 = x2 * x2 + y2 * y2
        if (r >= 1f || r2 >= 1f) return yeni // Boş uzayda merkezden büyüt.

        // Ön yüzdeki noktayı bul. Dünya'yı, bu noktanın enlemi ve boylamı
        // yakınlaştırmadan sonra da parmakların altında kalacak kadar döndür.
        val z = sqrt(1f - r)
        val kuzey = y * cosEnlem + z * sinEnlem
        val ileri = z * cosEnlem - y * sinEnlem
        val kalan = 1f - kuzey * kuzey - x2 * x2
        if (kalan <= 0f) return yeni // Kutup çevresinde bu açı mümkün olmayabilir.
        val yeniIleri = sqrt(kalan).withSign(ileri)
        val enlem2 = atan2(kuzey, yeniIleri) - atan2(y2, sqrt(1f - r2))
        val boylamFarki = atan2(x2, yeniIleri) - atan2(x, ileri)
        return yeni.dondur(boylamFarki, enlem2 - enlem)
    }

    companion object {
        const val EN_UZAK = 0.09f
        const val EN_YAKIN = 7f

        fun odak(konum: Konum, iz: List<Nokta>): Kamera {
            val uzaklik = 1.0 + konum.irtifaKm / YorungeHesabi.EKVATOR_KM
            if (uzaklik < 2 && iz.isNotEmpty()) {
                // Kamerayı yörünge düzleminden hafifçe yukarı al. Böylece halka
                // tam yandan bakıldığında olduğu gibi tek çizgiye dönüşmez.
                val a = konum.nokta
                val b = iz[iz.size * 3 / 4]
                val x = a.x + 0.28 * (a.y * b.z - a.z * b.y)
                val y = a.y + 0.28 * (a.z * b.x - a.x * b.z)
                val z = a.z + 0.28 * (a.x * b.y - a.y * b.x)
                return Kamera(atan2(y, hypot(x, z)).toFloat(), atan2(x, z).toFloat(),
                    (0.94 / uzaklik).toFloat())
            }
            // Yüksek yörüngelerde Dünya ve uydunun arasındaki boşluk da görülsün.
            return Kamera(
                Math.toRadians(24.0).toFloat(),
                Math.toRadians(konum.boylam - 53.0).toFloat(),
                (0.94 / uzaklik).toFloat()
            )
        }
    }
}
