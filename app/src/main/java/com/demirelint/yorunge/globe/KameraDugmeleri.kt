package com.demirelint.yorunge.globe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R

@Composable
internal fun BoxScope.KameraDugmeleri(
    olcek: Float, enUzak: Float, enYakin: Float, adim: Float,
    yakinlik: (Float) -> Unit, odakAdi: String, odak: () -> Unit, dikey: Boolean = false
) {
    val zemin = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    Surface(Modifier.align(Alignment.BottomStart).padding(12.dp), shape = CircleShape, color = zemin) {
        val arti: @Composable () -> Unit = {
            IconButton(onClick = { yakinlik(adim) }, enabled = olcek < enYakin) {
                Icon(painterResource(R.drawable.arti), stringResource(R.string.yakinlastir))
            }
        }
        val eksi: @Composable () -> Unit = {
            IconButton(onClick = { yakinlik(1f / adim) }, enabled = olcek > enUzak) {
                Icon(painterResource(R.drawable.eksi), stringResource(R.string.uzaklastir))
            }
        }
        if (dikey) Column { arti(); eksi() } else Row { eksi(); arti() }
    }
    FilledIconButton(
        onClick = odak, modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).size(48.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = zemin, contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(painterResource(R.drawable.odak), odakAdi)
    }
}
