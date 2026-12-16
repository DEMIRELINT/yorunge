package com.demirelint.yorunge.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
fun UyduPaneli(durum: EkranDurumu, model: YorungeViewModel, modifier: Modifier = Modifier) {
    val uydu = durum.secili ?: return
    val konum = durum.konum
    Surface(modifier, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 16.dp)) {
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
            HorizontalDivider(Modifier.padding(top = 16.dp, bottom = 10.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.42f))
            ZamanKontrolu(durum, model::duraklatVeyaSurdur, model::hizSec, model::simdiyeDon)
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
