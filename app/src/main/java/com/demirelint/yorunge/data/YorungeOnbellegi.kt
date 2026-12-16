package com.demirelint.yorunge.data

import android.util.AtomicFile
import com.google.gson.Gson
import java.io.File
import java.io.IOException

data class SaklananVeri(val kayitZamaniMs: Long, val kayitlar: List<YorungeKaydi>)

class YorungeOnbellegi(dosya: File) {
    private val dosya = AtomicFile(dosya)
    private val json = Gson()

    fun oku(): SaklananVeri? = runCatching {
        val metin = dosya.readFully().decodeToString()
        val veri = json.fromJson(metin, SaklananVeri::class.java)
        require(veri.kayitZamaniMs > 0 && veri.kayitlar.isNotEmpty())
        veri
    }.getOrNull()

    fun yaz(veri: SaklananVeri) {
        // AtomicFile, yarım kalan bir yazmanın önceki dosyayı bozmasını önler.
        val akis = dosya.startWrite()
        try {
            akis.write(json.toJson(veri).encodeToByteArray())
            dosya.finishWrite(akis)
        } catch (hata: IOException) {
            dosya.failWrite(akis)
            throw hata
        }
        if (oku() != veri) throw IOException("Yörünge dosyası doğrulanamadı.")
    }
}
