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

    fun hareket(dx: Float, dy: Float, yakinlik: Float) = Kamera(
        (enlem + dy).coerceIn(-1.56f, 1.56f),
        (boylam - dx) % (2f * PI.toFloat()),
        (olcek * yakinlik).coerceIn(0.09f, 3.5f)
    )

    companion object {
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
