package com.demirelint.yorunge.data

import android.content.Context
import com.demirelint.yorunge.orbit.YorungeHesabi
import com.google.gson.Gson
import java.io.File
import java.time.Instant

data class YorungeVerisi(
    val hesaplar: Map<Int, YorungeHesabi>,
    val sonKayit: Instant? = null
)

class UyduDeposu(
    private val baglam: Context,
    private val onbellek: YorungeOnbellegi = YorungeOnbellegi(File(baglam.filesDir, "yorungeler.json")),
    private val servis: Lazy<SatNogsApi> = lazy { SatNogsApi.olustur() }
) {
    private val json = Gson()

    fun katalogOku(): List<Uydu> =
        baglam.assets.open("catalog.json").bufferedReader().use {
            json.fromJson(it, Array<Uydu>::class.java).toList()
        }

    fun yorungeleriOku(): YorungeVerisi {
        val kayitlar = baglam.assets.open("orbits.json").bufferedReader().use {
            json.fromJson(it, Array<YorungeKaydi>::class.java)
        }
        val paket = kayitlar.mapNotNull { YorungeHesabi.olustur(it) }.associateBy { it.kayit.no }
        val yerel = onbellek.oku() ?: return YorungeVerisi(paket)
        val birlesik = guncelleriSec(paket, yerel.kayitlar)
        return if (birlesik == paket) YorungeVerisi(paket)
        else YorungeVerisi(birlesik, Instant.ofEpochMilli(yerel.kayitZamaniMs))
    }

    suspend fun yenile(onceki: YorungeVerisi): YorungeVerisi {
        val gelen = servis.value.kayitlariGetir()
        return yeniVeriyiKaydet(onceki, gelen, onbellek::yaz)
    }
}
