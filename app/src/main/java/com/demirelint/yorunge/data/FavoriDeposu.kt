package com.demirelint.yorunge.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// Aynı dosya için uygulama boyunca tek DataStore örneği kullanılır.
private val Context.tercihler by preferencesDataStore("tercihler")

class FavoriDeposu(baglam: Context) {
    private val depo = baglam.applicationContext.tercihler
    private val anahtar = stringSetPreferencesKey("favoriler")

    val favoriler = depo.data.map { tercihler ->
        tercihler[anahtar].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }.catch { hata ->
        if (hata is IOException) emit(emptySet()) else throw hata
    }

    suspend fun degistir(no: Int) {
        // Güncel küme edit içinde okunduğu için hızlı dokunuşlar birbirini ezmez.
        depo.edit { tercihler ->
            val onceki = tercihler[anahtar].orEmpty()
            val id = no.toString()
            tercihler[anahtar] = if (id in onceki) onceki - id else onceki + id
        }
    }
}
