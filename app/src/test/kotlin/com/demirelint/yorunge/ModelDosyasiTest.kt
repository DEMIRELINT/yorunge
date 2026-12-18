package com.demirelint.yorunge

import com.demirelint.yorunge.data.Uydu
import com.google.gson.Gson
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.*
import org.junit.Test

class ModelDosyasiTest {
    private val dosyalar = File("src/main/assets")
    private val uydular = Gson().fromJson(dosyalar.resolve("catalog.json").readText(),
        Array<Uydu>::class.java)

    @Test fun herUydununOnizlemesiVeModeliVar() {
        val onizlemeler = dosyalar.resolve("onizleme").listFiles()!!.map { it.name }.toSet()
        assertEquals(uydular.map { "${it.no}.webp" }.toSet(), onizlemeler)
        val modeller = dosyalar.resolve("modeller").listFiles()!!.map { it.name }.toSet()
        assertEquals(uydular.map { it.model }.toSet(), modeller)
        // Aynı serinin iki uydusu aynı geometriyi kullanır.
        assertEquals(setOf(51850, 60133), uydular.filter { it.model == "goesr" }.map { it.no }.toSet())
        uydular.forEach { uydu ->
            listOfNotNull(uydu.modelKaynagi, uydu.onizlemeKaynagi).forEach {
                assertTrue(it.startsWith("https://"))
            }
        }
    }

    @Test fun ucgenlerGecerliKoselereBagliVeDokularEksiksiz() {
        for (ad in uydular.map { it.model }.distinct()) {
            val klasor = dosyalar.resolve("modeller/$ad")
            val veri = ByteBuffer.wrap(klasor.resolve("model.bin").readBytes())
                .order(ByteOrder.LITTLE_ENDIAN)
            val parcaSayisi = veri.int
            assertTrue(ad, parcaSayisi > 0)
            repeat(parcaSayisi) {
                val doku = veri.int
                if (doku >= 0) assertTrue(ad, klasor.resolve("$doku.webp").isFile)
                repeat(3) { assertTrue(ad, veri.float in 0f..1f) }
                val kose = veri.int
                val indis = veri.int
                assertTrue(ad, kose in 3..65535)
                assertTrue(ad, indis > 0 && indis % 3 == 0)
                veri.position(veri.position() + kose * 16)
                repeat(indis) { assertTrue(ad, (veri.short.toInt() and 0xffff) < kose) }
            }
            assertFalse(ad, veri.hasRemaining())
        }
    }
}
