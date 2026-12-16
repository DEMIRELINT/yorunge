package com.demirelint.yorunge.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R
import com.demirelint.yorunge.globe.Kure

@Composable
fun KesifEkrani(durum: EkranDurumu, model: YorungeViewModel, bilgiAc: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp).heightIn(min = 64.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.yorunge), null, Modifier.size(38.dp))
            Spacer(Modifier.width(9.dp))
            Text(stringResource(R.string.app_name), Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            var ara by remember { mutableStateOf(false) }
            Box {
                TextButton(onClick = { ara = true }, colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                )) {
                    Icon(painterResource(R.drawable.ara), null)
                    Spacer(Modifier.width(7.dp))
                    Text(stringResource(R.string.ara), style = MaterialTheme.typography.titleMedium)
                }
                DropdownMenu(expanded = ara, onDismissRequest = { ara = false }) {
                    durum.uydular.forEach { uydu ->
                        DropdownMenuItem(text = { Text(uydu.ad) }, onClick = {
                            model.uyduSec(uydu.no)
                            ara = false
                        })
                    }
                }
            }
            IconButton(onClick = bilgiAc) {
                Icon(painterResource(R.drawable.bilgi), stringResource(R.string.turler))
            }
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth >= 620.dp && maxWidth > maxHeight) {
                Row {
                    Kure(durum, model::uyduSec, Modifier.weight(1f).fillMaxHeight())
                    UyduPaneli(durum, model, Modifier.width(326.dp).align(Alignment.CenterVertically))
                }
            } else {
                Column {
                    Kure(durum, model::uyduSec, Modifier.weight(1f).fillMaxWidth())
                    UyduPaneli(durum, model, Modifier.fillMaxWidth().heightIn(max = this@BoxWithConstraints.maxHeight * 0.65f))
                }
            }
        }
    }
}
