package com.demirelint.yorunge.data

import android.content.Context
import com.google.gson.Gson
import com.demirelint.yorunge.orbit.YorungeHesabi

class UyduDeposu(private val baglam: Context) {
    private val json = Gson()

    fun katalogOku(): List<Uydu> =
        baglam.assets.open("catalog.json").bufferedReader().use {
            json.fromJson(it, Array<Uydu>::class.java).toList()
        }

    fun yorungeleriOku(): Map<Int, YorungeHesabi> {
        val kayitlar = baglam.assets.open("orbits.json").bufferedReader().use {
            json.fromJson(it, Array<YorungeKaydi>::class.java)
        }
        return kayitlar.mapNotNull { YorungeHesabi.olustur(it) }.associateBy { it.kayit.no }
    }
}
