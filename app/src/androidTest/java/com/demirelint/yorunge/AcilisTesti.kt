package com.demirelint.yorunge

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class AcilisTesti {
    @get:Rule val ekran = createAndroidComposeRule<MainActivity>()

    @Test
    fun uyduSecimiSayilariDegistirir() {
        ekran.waitUntil(5000) { ekran.onAllNodesWithText("GOES-18").fetchSemanticsNodes().isNotEmpty() }
        ekran.onNodeWithText("GOES-18").performClick()
        ekran.onNodeWithText("35", substring = true).assertIsDisplayed()
        ekran.onNodeWithText("ISS").performClick()
        ekran.onNodeWithText("km/s", substring = true).assertIsDisplayed()
    }

    @Test
    fun bilgiPenceresiYenidenOlusturmadaKorunur() {
        ekran.onNodeWithText("Yörünge türleri").performClick()
        ekran.activityRule.scenario.recreate()
        ekran.onNodeWithText("LEO", substring = true).assertExists()
        ekran.onNodeWithText("Kapat").performClick()
        ekran.onNodeWithText("Kapat").assertDoesNotExist()
        ekran.onNodeWithText("Yörünge").assertIsDisplayed()
    }
}
