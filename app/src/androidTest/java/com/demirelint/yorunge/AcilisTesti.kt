package com.demirelint.yorunge

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class AcilisTesti {
    @get:Rule val ekran = createAndroidComposeRule<MainActivity>()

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
