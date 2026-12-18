package com.demirelint.yorunge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.demirelint.yorunge.data.UyduDeposu
import com.demirelint.yorunge.data.FavoriDeposu
import com.demirelint.yorunge.ui.YorungeTemasi
import com.demirelint.yorunge.ui.YorungeUygulamasi
import com.demirelint.yorunge.ui.YorungeViewModel

class MainActivity : ComponentActivity() {
    private val model by viewModels<YorungeViewModel> {
        viewModelFactory {
            initializer {
                YorungeViewModel(UyduDeposu(applicationContext), FavoriDeposu(applicationContext))
            }
        }
    }

    override fun onStart() {
        super.onStart()
        model.ekranaDon()
    }

    override fun onStop() {
        model.ekrandanAyril(isChangingConfigurations)
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Koyu zemin üzerinde sistem simgeleri açık renkte kalmalı.
        val cubuk = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = cubuk, navigationBarStyle = cubuk)
        setContent {
            YorungeTemasi {
                YorungeUygulamasi(model)
            }
        }
    }
}
