package com.demirelint.yorunge

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import org.junit.Rule
import org.junit.Test

class ZamanTesti {
    @get:Rule val ekran = createAndroidComposeRule<MainActivity>()

    private fun bekle(ad: String) {
        ekran.waitUntil(6000) { ekran.onAllNodesWithText(ad).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun duranSaatKameraVeSecimleDegismez() {
        bekle("ISS")
        ekran.onNodeWithContentDescription("Duraklat").performClick()
        bekle("Duraklatıldı")
        val saat = ekran.onNodeWithText("UTC", substring = true)
            .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].first().text
        ekran.onNodeWithContentDescription("Üç boyutlu Dünya", substring = true)
            .performTouchInput { swipeLeft() }
        ekran.onNodeWithText("Uydu ara").performClick()
        ekran.onNode(hasSetTextAction()).performTextReplacement("goes 18")
        ekran.onNodeWithText("GOES-18").performClick()
        bekle("Meteoroloji")
        ekran.onNodeWithText(saat).assertIsDisplayed()
        ekran.onNodeWithContentDescription("Sürdür").performClick()
        bekle("Simülasyon")
        ekran.onNodeWithText("Şimdiye dön").performClick()
        ekran.waitUntil(5000) {
            ekran.onAllNodesWithText("Şimdiye dön").fetchSemanticsNodes().isEmpty()
        }
        ekran.onNodeWithText("1×").assertIsDisplayed()
    }

    @Test fun donusHiziKorurArkaPlanDuraklatir() {
        bekle("ISS")
        ekran.onNodeWithContentDescription("Zaman hızını seç").performClick()
        ekran.onNodeWithText("60×").performClick()
        bekle("Simülasyon")
        ekran.activityRule.scenario.recreate()
        ekran.onNodeWithText("60×").assertIsDisplayed()
        ekran.onNodeWithText("Simülasyon").assertIsDisplayed()
        ekran.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        ekran.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        bekle("Duraklatıldı")
        ekran.onNodeWithContentDescription("Sürdür").assertIsDisplayed()
    }
}
