package com.demirelint.yorunge.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

val Turkce = Locale.forLanguageTag("tr-TR")
val SaatBicimi: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss 'UTC'", Turkce)
    .withZone(ZoneOffset.UTC)

@Composable
fun UyduPaneli(durum: EkranDurumu, modifier: Modifier = Modifier) {
    val uydu = durum.secili ?: return
    val konum = durum.konum
    Surface(modifier, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp)) {
            Text(uydu.ad, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text(uydu.digerAdlar.firstOrNull { "İstasyonu" in it } ?: uydu.grup,
                style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(17.dp))
            if (konum != null) {
                DegerCifti(stringResource(R.string.irtifa), "%,.0f km".format(Turkce, konum.irtifaKm),
                    stringResource(R.string.hiz), "%.2f km/s".format(Turkce, konum.hizKmSn))
            } else {
                Text(stringResource(R.string.hesap_hatasi), color = MaterialTheme.colorScheme.error)
            }
            HorizontalDivider(Modifier.padding(vertical = 18.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.42f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.saat), null, Modifier.size(21.dp))
                Spacer(Modifier.width(10.dp))
                Text(SaatBicimi.format(durum.an), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun DegerCifti(sol: String, solDeger: String, sag: String, sagDeger: String) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Deger(sol, solDeger, Modifier.weight(1f))
        VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.48f))
        Deger(sag, sagDeger, Modifier.weight(1f).padding(start = 20.dp))
    }
}

@Composable
private fun Deger(baslik: String, deger: String, modifier: Modifier) {
    Column(modifier) {
        Text(baslik, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(deger, style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.SemiBold)
    }
}
