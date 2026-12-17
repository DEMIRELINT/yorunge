package com.demirelint.yorunge

import android.opengl.GLES20.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.demirelint.yorunge.data.UyduDeposu
import com.demirelint.yorunge.globe.CizimYuzeyi
import com.demirelint.yorunge.globe.ModelCizici
import java.nio.ByteBuffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CizimTesti {
    @get:Rule val ekran = createComposeRule()

    @Test fun herModelIlkKaredeGorunur() {
        val uygulama = InstrumentationRegistry.getInstrumentation().targetContext
        val modeller = UyduDeposu(uygulama).katalogOku().map { it.model }.distinct()
        var secim by mutableStateOf(modeller.first())
        var cizilen by mutableStateOf("")
        var hata = GL_NO_ERROR
        var binde = 0
        ekran.setContent {
            val ad = secim
            key(ad) {
                val cizici = remember {
                    ModelCizici(uygulama.assets, ad) {
                        // İlk karede yıldızlardan fazla aydınlık piksel olmalı.
                        val boyut = IntArray(4)
                        glGetIntegerv(GL_VIEWPORT, boyut, 0)
                        val toplam = boyut[2] * boyut[3]
                        val alan = ByteBuffer.allocateDirect(toplam * 4)
                        glReadPixels(0, 0, boyut[2], boyut[3], GL_RGBA, GL_UNSIGNED_BYTE, alan)
                        hata = glGetError()
                        binde = (0 until toplam).count {
                            (alan.get(it * 4 + 1).toInt() and 255) > 55
                        } * 1000 / toplam
                        cizilen = ad
                    }
                }
                Box(Modifier.size(180.dp)) { CizimYuzeyi(cizici) {} }
            }
        }
        for (ad in modeller) {
            ekran.runOnIdle { secim = ad }
            ekran.waitUntil(10000) { cizilen == ad }
            assertEquals(ad, GL_NO_ERROR, hata)
            assertTrue("$ad, binde $binde aydınlık piksel", binde > 10)
        }
    }
}
