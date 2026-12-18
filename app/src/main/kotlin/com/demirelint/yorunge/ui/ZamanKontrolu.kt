package com.demirelint.yorunge.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R
import com.demirelint.yorunge.orbit.SimulasyonSaati
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

val TarihBicimi: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Turkce)
    .withZone(ZoneOffset.UTC)

@Composable
fun ZamanKontrolu(
    durum: EkranDurumu,
    oynat: () -> Unit,
    hizSec: (Int) -> Unit,
    simdiyeDon: () -> Unit
) {
    val saat = durum.saat
    val durdu = saat.duraklatildi
    val buyukYazi = LocalDensity.current.fontScale > 1.2f
    if (!saat.simdi) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(if (durdu) R.string.durdu else R.string.simulasyon),
                Modifier.weight(1f), color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold)
            TextButton(onClick = simdiyeDon) { Text(stringResource(R.string.simdiye_don)) }
        }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!buyukYazi && saat.simdi) {
            Icon(painterResource(R.drawable.saat), null, Modifier.size(21.dp))
        }
        Column(Modifier.weight(1f)) {
            if (!saat.simdi) {
                Text(TarihBicimi.format(durum.an), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge)
            }
            Text(SaatBicimi.format(durum.an),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"))
        }
        FilledIconButton(onClick = oynat, modifier = Modifier.size(48.dp)) {
            Icon(painterResource(if (durdu) R.drawable.oynat_dolu else R.drawable.duraklat_dolu),
                stringResource(if (durdu) R.string.surdur else R.string.duraklat))
        }
        var menuAcik by remember { mutableStateOf(false) }
        val aciklama = stringResource(R.string.hiz_sec)
        Box {
            OutlinedButton(onClick = { menuAcik = true },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = aciklama },
                contentPadding = PaddingValues(horizontal = 10.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)) {
                Text("${saat.carpan}×", style = MaterialTheme.typography.titleMedium)
                Icon(painterResource(R.drawable.asagi), null, Modifier.size(20.dp))
            }
            DropdownMenu(menuAcik, onDismissRequest = { menuAcik = false },
                containerColor = MaterialTheme.colorScheme.surface) {
                for (hiz in SimulasyonSaati.hizlar) {
                    DropdownMenuItem(
                        text = { Text("$hiz×", color = if (hiz == saat.carpan)
                            MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) },
                        onClick = {
                            menuAcik = false
                            hizSec(hiz)
                        }
                    )
                }
            }
        }
    }
}
