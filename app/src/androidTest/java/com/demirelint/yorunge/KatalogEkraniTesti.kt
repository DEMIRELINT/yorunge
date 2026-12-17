package com.demirelint.yorunge

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import org.junit.Rule
import org.junit.Test

class KatalogEkraniTesti {
    @get:Rule val ekran = createAndroidComposeRule<MainActivity>()

    private fun bekle(eslesme: SemanticsMatcher) {
        ekran.waitUntil(6000) { ekran.onAllNodes(eslesme).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun katalogAc(sorgu: String) {
        bekle(hasText("Uydu ara"))
        ekran.onNodeWithText("Uydu ara").performClick()
        ekran.onNode(hasSetTextAction()).performTextReplacement(sorgu)
    }

    @Test fun bosSonucuTemizleVeGeriDon() {
        katalogAc("deneme123")
        ekran.onNodeWithText("Bu seçimle eşleşen uydu yok.").assertIsDisplayed()
        ekran.onNodeWithText("Aramayı ve filtreleri temizle").performClick()
        ekran.onNodeWithText("30 uydu").assertIsDisplayed()
        ekran.onNodeWithText("Görev").performClick()
        ekran.onNodeWithText("Meteoroloji").performClick()
        ekran.onNodeWithText("5 uydu").assertIsDisplayed()
        ekran.onNodeWithText("Yörünge").performClick()
        ekran.onNodeWithText("MEO").performClick()
        ekran.onNodeWithText("0 uydu").assertIsDisplayed()
        pressBack()
        ekran.onNodeWithText("ISS").assertIsDisplayed()
        ekran.onNodeWithText("Uydu ara").performClick()
        ekran.onNodeWithText("0 uydu").assertIsDisplayed()
    }

    @Test fun yildizSecimiDegistirmez() {
        katalogAc("turkiye")
        ekran.onNodeWithText("3 uydu").assertIsDisplayed()
        val ekle = hasContentDescription("TÜRKSAT-3USAT favorilere ekle")
        val kaldir = hasContentDescription("TÜRKSAT-3USAT favorilerden çıkar")
        if (ekran.onAllNodes(kaldir).fetchSemanticsNodes().isNotEmpty()) {
            ekran.onNode(kaldir).performClick()
            bekle(ekle)
        }
        ekran.onNode(ekle).performClick()
        bekle(kaldir)
        ekran.onNodeWithContentDescription("Geri").performClick()
        ekran.onNodeWithText("ISS").assertIsDisplayed()
        ekran.activityRule.scenario.recreate()
        ekran.onNodeWithText("Uydu ara").performClick()
        ekran.onNodeWithText("Favoriler").performClick()
        ekran.onNode(kaldir).performClick()
        bekle(hasText("Henüz favorin yok.", substring = true))
        ekran.onNodeWithText("Tüm uyduları gör").performClick()
        ekran.onNodeWithText("30 uydu").assertIsDisplayed()
    }

    @Test fun ayniAndaUcYorungeVeAyrinti() {
        bekle(hasText("ISS"))
        ekran.onNodeWithContentDescription("Duraklat").performClick()
        bekle(hasText("Duraklatıldı"))
        val an = ekran.onNodeWithText("UTC", substring = true).fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.Text].first().text
        for ((no, ad) in listOf("28474" to "GPS BIIR-13", "51850" to "GOES-18")) {
            katalogAc(no)
            ekran.onNodeWithText(ad).performClick()
            bekle(hasText(an))
            bekle(hasText(ad))
            ekran.onNodeWithText(an).assertIsDisplayed()
        }
        ekran.onNodeWithContentDescription("Ayrıntıları aç").performClick()
        ekran.onNodeWithText("Enlem").assertIsDisplayed()
        ekran.onNodeWithContentDescription("GOES-18 üç boyutlu modeli", substring = true).assertIsDisplayed()
        ekran.onNodeWithText("51850").performScrollTo().assertIsDisplayed()
        pressBack()
        ekran.onNodeWithText("Enlem").assertDoesNotExist()
        ekran.onNodeWithText("GOES-18").assertIsDisplayed()
    }
}
