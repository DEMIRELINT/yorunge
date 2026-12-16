package com.demirelint.yorunge.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.demirelint.yorunge.R

@Composable
fun YorungeTemasi(icerik: @Composable () -> Unit) {
    val uzay = colorResource(R.color.uzay)
    val kehribar = colorResource(R.color.kehribar)
    val metin = Color(0xFFF5F8FC)
    val renkler = darkColorScheme(
        primary = kehribar,
        onPrimary = uzay,
        background = uzay,
        onBackground = metin,
        surface = Color(0xFF112337),
        onSurface = metin,
        surfaceVariant = Color(0xFF193550),
        onSurfaceVariant = Color(0xFFADC1D6),
        outline = Color(0xFF849CB2)
    )
    MaterialTheme(colorScheme = renkler, content = icerik)
}
