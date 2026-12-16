package com.demirelint.yorunge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.globe.Kure
import com.demirelint.yorunge.orbit.Nokta
import com.demirelint.yorunge.ui.EkranDurumu
import com.demirelint.yorunge.ui.YorungeTemasi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class KureTesti {
    @get:Rule val ekran = createComposeRule()

    @Test fun yorungeBasligaVePaneleTasmaz() {
        // Çizgiyi kürenin hem üstünden hem altından geçecek kadar uzun tut.
        val durum = EkranDurumu(iz = listOf(Nokta(0.0, -2.0, 1.0), Nokta(0.0, 2.0, 1.0)))
        ekran.setContent {
            YorungeTemasi {
                Box(Modifier.size(280.dp).background(Color.Black).testTag("cerceve"),
                    contentAlignment = Alignment.Center) {
                    Kure(durum, {}, Modifier.size(200.dp))
                }
            }
        }
        val cerceve = ekran.onNodeWithTag("cerceve")
        ekran.waitUntil(8000) {
            val resim = cerceve.captureToImage().toPixelMap()
            resim[resim.width / 2, resim.height / 2].red > 0.95f
        }
        val resim = cerceve.captureToImage().toPixelMap()
        assertEquals(Color.Black, resim[resim.width / 2, resim.height / 12])
        assertEquals(Color.Black, resim[resim.width / 2, resim.height * 11 / 12])
    }
}
