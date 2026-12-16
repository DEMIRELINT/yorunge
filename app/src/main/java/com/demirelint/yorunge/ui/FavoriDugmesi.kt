package com.demirelint.yorunge.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.demirelint.yorunge.R
import com.demirelint.yorunge.data.Uydu

@Composable
fun FavoriDugmesi(uydu: Uydu, favori: Boolean, degistir: (Int) -> Unit) {
    IconToggleButton(checked = favori, onCheckedChange = { degistir(uydu.no) }) {
        Icon(
            painterResource(if (favori) R.drawable.yildiz_dolu else R.drawable.yildiz),
            stringResource(if (favori) R.string.favori_kaldir else R.string.favori_ekle, uydu.ad),
            tint = if (favori) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
