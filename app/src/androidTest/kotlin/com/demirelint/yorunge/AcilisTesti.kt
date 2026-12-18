package com.demirelint.yorunge

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AcilisTesti {
    @get:Rule val ekran = createAndroidComposeRule<MainActivity>()

    @Test
    fun uyduSecimiSayilariDegistirir() {
        ekran.waitUntil(5000) { ekran.onAllNodesWithText("ISS").fetchSemanticsNodes().isNotEmpty() }
        ekran.onNodeWithText("Uydu ara").performClick()
        ekran.onNode(hasSetTextAction()).performTextReplacement("goes 18")
        ekran.onNodeWithText("GOES-18").performClick()
        ekran.waitUntil(5000) {
            ekran.onAllNodes(hasText("35.", substring = true) and hasText(" km", substring = true))
                .fetchSemanticsNodes().isNotEmpty()
        }
        ekran.onNodeWithText("Uydu ara").performClick()
        ekran.onNode(hasSetTextAction()).performTextReplacement("25544")
        ekran.onNodeWithText("ISS").performClick()
        ekran.onNodeWithText("km/s", substring = true).assertIsDisplayed()
    }

    @Test
    fun ikiParmakVeOdaklamaSecimiKorur() {
        ekran.waitUntil(5000) { ekran.onAllNodesWithText("ISS").fetchSemanticsNodes().isNotEmpty() }
        val kure = ekran.onNodeWithContentDescription("Üç boyutlu Dünya", substring = true)
        fun kamera() = kure.fetchSemanticsNode().config[SemanticsProperties.StateDescription]
        val baslangic = kamera()
        kure.performTouchInput {
            pinch(start0 = percentOffset(0.4f, 0.5f), end0 = percentOffset(0.1f, 0.5f),
                start1 = percentOffset(0.6f, 0.5f), end1 = percentOffset(0.9f, 0.5f))
        }
        assertNotEquals(baslangic.substringBefore(","), kamera().substringBefore(","))
        kure.performTouchInput { swipeLeft() }
        val son = kamera()
        ekran.onNodeWithText("Uydu ara").performClick()
        ekran.onNodeWithContentDescription("Geri").performClick()
        assertEquals(son, kamera())
        ekran.onNodeWithContentDescription("Uyduya odaklan").performClick()
        ekran.waitUntil(5000) { kamera().substringBefore(",") == baslangic.substringBefore(",") }
        ekran.onNodeWithText("ISS").assertIsDisplayed()
    }

    @Test
    fun bilgiPenceresiYenidenOlusturmadaKorunur() {
        ekran.waitUntil(5000) { ekran.onAllNodesWithText("ISS").fetchSemanticsNodes().isNotEmpty() }
        ekran.onNodeWithContentDescription("Ayarlar ve hakkında").performClick()
        ekran.onNodeWithText("Yörünge türleri").performScrollTo().performClick()
        ekran.activityRule.scenario.recreate()
        ekran.onNodeWithText("LEO", substring = true).assertExists()
        ekran.onNodeWithText("Kapat").performClick()
        ekran.onNodeWithText("Kapat").assertDoesNotExist()
        ekran.onNodeWithContentDescription("Geri").performClick()
        ekran.onNodeWithText("Yörünge").assertIsDisplayed()
    }
}
