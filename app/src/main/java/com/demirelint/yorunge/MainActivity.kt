package com.demirelint.yorunge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.demirelint.yorunge.ui.YorungeTemasi
import com.demirelint.yorunge.ui.YorungeUygulamasi

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Koyu zemin üzerinde sistem simgeleri açık renkte kalmalı.
        val cubuk = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = cubuk, navigationBarStyle = cubuk)
        setContent {
            YorungeTemasi {
                YorungeUygulamasi()
            }
        }
    }
}
