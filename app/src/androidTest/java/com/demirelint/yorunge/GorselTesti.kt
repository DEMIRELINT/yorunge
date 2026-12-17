package com.demirelint.yorunge

import android.graphics.BitmapFactory
import androidx.test.platform.app.InstrumentationRegistry
import com.demirelint.yorunge.data.UyduDeposu
import org.junit.Assert.*
import org.junit.Test

class GorselTesti {
    @Test fun tumOnizlemelerVeDokularCevrimdisiAcilir() {
        val uygulama = InstrumentationRegistry.getInstrumentation().targetContext
        val dosyalar = uygulama.assets
        val katalog = UyduDeposu(uygulama).katalogOku()
        assertEquals(30, katalog.size)
        for (uydu in katalog) {
            val resim = dosyalar.open("onizleme/${uydu.no}.webp").use(BitmapFactory::decodeStream)
            assertEquals(uydu.ad, 256, resim.width)
            assertEquals(uydu.ad, 256, resim.height)
            assertTrue(uydu.ad, resim.hasAlpha())
            resim.recycle()
        }
        for (model in katalog.map { it.model }.distinct()) {
            val klasor = "modeller/$model"
            for (ad in dosyalar.list(klasor)!!.filter { it.endsWith(".webp") }) {
                val resim = dosyalar.open("$klasor/$ad").use(BitmapFactory::decodeStream)
                assertNotNull("$model/$ad", resim)
                resim.recycle()
            }
        }
    }
}
