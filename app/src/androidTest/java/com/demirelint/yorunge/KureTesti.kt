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
import com.demirelint.yorunge.globe.Kamera
import com.demirelint.yorunge.globe.Kure
import com.demirelint.yorunge.globe.KureBakisi
import com.demirelint.yorunge.data.Uydu
import com.demirelint.yorunge.orbit.Konum
import com.demirelint.yorunge.orbit.Nokta
import com.demirelint.yorunge.ui.EkranDurumu
import com.demirelint.yorunge.ui.YorungeTemasi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class KureTesti {
    @get:Rule val ekran = createComposeRule()

    @Test fun cakisanIkiNoktayiHaritadaAyirVeEtikettenSec() {
        val tiangong = Uydu(48274, "Tiangong", "", "", "", "", "", emptyList(), "", "tiangong")
        val pace = tiangong.copy(no = 58928, ad = "PACE", model = "pace")
        val konum = Konum(0.0, 0.0, 420.0, 7.6, Nokta(0.0, 0.0, 1.0))
        val durum = EkranDurumu(
            uydular = listOf(tiangong, pace),
            konumlar = mapOf(tiangong.no to konum, pace.no to konum)
        )
        var secilen = 0
        ekran.setContent {
            YorungeTemasi { Kure(durum, { secilen = it }, Modifier.size(320.dp).testTag("kure")) }
        }
        val kure = ekran.onNodeWithTag("kure")
        fun etiketleriAc() {
            kure.performTouchInput { click(center) }
            ekran.waitUntil(3000) { ekran.onAllNodesWithText("PACE").fetchSemanticsNodes().isNotEmpty() }
            ekran.onNodeWithText("Tiangong").assertIsDisplayed()
            ekran.onNode(isDialog()).assertDoesNotExist()
        }
        etiketleriAc()
        androidx.test.espresso.Espresso.pressBack()
        ekran.onNodeWithText("PACE").assertDoesNotExist()
        assertEquals(0, secilen)
        etiketleriAc()
        ekran.onNodeWithText("PACE").performClick()
        ekran.onNodeWithText("Tiangong").assertDoesNotExist()
        assertEquals(58928, secilen)
    }

    @Test fun ikiParmaklaBuyutVeDugmelerleSiniraUlas() {
        ekran.setContent {
            YorungeTemasi { Kure(EkranDurumu(), {}, Modifier.size(320.dp).testTag("kure")) }
        }
        val kure = ekran.onNodeWithTag("kure")
        kure.performTouchInput {
            pinch(center.copy(x = width * 0.35f), center.copy(x = width * 0.65f),
                center.copy(x = width * 0.15f), center.copy(x = width * 0.85f))
        }
        val yakin = ekran.onNodeWithContentDescription("Yakınlaştır")
        val uzak = ekran.onNodeWithContentDescription("Uzaklaştır")
        // Yalnızca dört düğme basışı, başlangıç ölçeğinden üst sınıra ulaşamaz.
        repeat(4) { yakin.performClick() }
        yakin.assertIsNotEnabled()
        uzak.performClick()
        yakin.assertIsEnabled()
    }

    @Test fun buyukModelinKenarinaDokununcaDaDogruUyduSecilir() {
        val uydu = Uydu(25544, "ISS", "", "", "", "", "", emptyList(), "", "iss")
        val konum = Konum(0.0, 0.0, 420.0, 7.6, Nokta(0.0, 0.0, 1.06))
        val durum = EkranDurumu(uydular = listOf(uydu), konumlar = mapOf(uydu.no to konum))
        val bakis = KureBakisi(Kamera(0f, 0f, 7f), 0)
        var secilen = 0
        ekran.setContent {
            YorungeTemasi { Kure(durum, { secilen = it }, Modifier.size(320.dp).testTag("kure"), bakis) }
        }
        // Merkezden yaklaşık 45 dp uzakta, normal dokunma payının dışında.
        ekran.onNodeWithTag("kure").performTouchInput { click(percentOffset(0.64f, 0.5f)) }
        ekran.waitUntil(4000) { secilen == 25544 }
        ekran.onNode(isDialog()).assertDoesNotExist()
    }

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
