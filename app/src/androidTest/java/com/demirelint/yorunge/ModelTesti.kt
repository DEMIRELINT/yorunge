package com.demirelint.yorunge

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import org.junit.Rule
import org.junit.Test

class ModelTesti {
    @get:Rule val ekran = createAndroidComposeRule<MainActivity>()

    private fun bekle(metin: String) {
        ekran.waitUntil(7000) { ekran.onAllNodesWithText(metin).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun issModeliDonusteOlcegiVeSecimiKorur() {
        bekle("ISS")
        ekran.onNodeWithContentDescription("Duraklat").performClick()
        bekle("Duraklatıldı")
        val an = ekran.onNodeWithText("UTC", substring = true).fetchSemanticsNode()
            .config[SemanticsProperties.Text].first().text
        ekran.onNodeWithContentDescription("Ayrıntıları aç").performClick()
        ekran.onNodeWithText("Yakın görünüm").performScrollTo().performClick()
        val model = ekran.onNodeWithContentDescription("üç boyutlu modeli", substring = true)
        fun olcek(yuzde: Int) {
            ekran.waitUntil(12000) {
                ekran.onAllNodes(hasStateDescription("Yakınlık $yuzde%")).fetchSemanticsNodes().isNotEmpty()
            }
        }
        olcek(100)
        model.performTouchInput { swipeLeft() }
        ekran.onNodeWithContentDescription("Yakınlaştır").performClick()
        olcek(125)
        ekran.activityRule.scenario.recreate()
        olcek(125)
        ekran.onNodeWithContentDescription("İlk görünüme dön").performClick()
        olcek(100)
        pressBack()
        ekran.onNodeWithText("ISS").assertIsDisplayed()
        ekran.onNodeWithText(an).assertIsDisplayed()
        ekran.onNodeWithContentDescription("Ayrıntıları küçült").assertIsDisplayed()
    }
}
