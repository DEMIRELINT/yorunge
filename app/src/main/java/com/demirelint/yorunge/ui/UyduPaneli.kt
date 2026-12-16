package com.demirelint.yorunge.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R
import com.demirelint.yorunge.data.Uydu
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.abs

val SaatBicimi: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss 'UTC'", Turkce)
    .withZone(ZoneOffset.UTC)

@Composable
fun UyduPaneli(
    durum: EkranDurumu,
    model: YorungeViewModel,
    acik: Boolean,
    genislet: (Boolean) -> Unit,
    ara: () -> Unit,
    kaynaklar: () -> Unit,
    yakinAc: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uydu = durum.secili ?: return
    val konum = durum.konum
    val kaydirma = rememberScrollState()
    LaunchedEffect(acik, uydu.no) { kaydirma.scrollTo(0) }
    Surface(modifier, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(Modifier.verticalScroll(kaydirma).padding(horizontal = 20.dp).padding(bottom = 14.dp)) {
            Column(Modifier.fillMaxWidth().pointerInput(acik) {
                var mesafe = 0f
                detectVerticalDragGestures(
                    onDragStart = { mesafe = 0f },
                    onVerticalDrag = { _, dy -> mesafe += dy },
                    onDragEnd = { if (abs(mesafe) > 20.dp.toPx()) genislet(mesafe < 0f) }
                )
            }) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 11.dp, bottom = 6.dp)
                    .size(40.dp, 4.dp).background(MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp)))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(uydu.ad, Modifier.weight(1f).clickable { genislet(!acik) },
                        style = if (uydu.ad.length > 10) MaterialTheme.typography.headlineSmall
                            else MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold)
                    FavoriDugmesi(uydu, uydu.no in durum.favoriler, model::favoriDegistir)
                    IconButton(onClick = { genislet(!acik) }) {
                        Icon(painterResource(if (acik) R.drawable.asagi else R.drawable.yukari),
                            stringResource(if (acik) R.string.ayrinti_kapat else R.string.ayrinti_ac))
                    }
                }
                Text(uydu.tamAd ?: uydu.grup, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(16.dp))
            if (konum != null) {
                DegerCifti(stringResource(R.string.irtifa), "%,.0f km".format(Turkce, konum.irtifaKm),
                    stringResource(R.string.hiz), "%.2f km/s".format(Turkce, konum.hizKmSn))
                if (acik) {
                    Spacer(Modifier.height(14.dp))
                    DegerCifti(stringResource(R.string.enlem), derece(konum.enlem, "K", "G"),
                        stringResource(R.string.boylam), derece(konum.boylam, "D", "B"))
                }
            } else {
                Text(stringResource(R.string.hesap_hatasi), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = ara) { Text(stringResource(R.string.baska_uydu)) }
                TextButton(onClick = kaynaklar) { Text(stringResource(R.string.yenile)) }
            }
            if (durum.eskiVeri) {
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.eski_veri), color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = model::veriZamaninaGit) {
                    Text(stringResource(R.string.veri_zamani))
                }
            }
            Ayirici()
            ZamanKontrolu(durum, model::duraklatVeyaSurdur, model::hizSec, model::simdiyeDon)
            if (acik) {
                if (uydu.no == 25544) {
                    OutlinedButton(onClick = yakinAc, modifier = Modifier.fillMaxWidth()
                        .padding(top = 10.dp).heightIn(min = 48.dp)) {
                        Icon(painterResource(R.drawable.kup), null)
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.yakin_gorunum))
                    }
                }
                Ayrintilar(durum, uydu)
                OutlinedButton(onClick = kaynaklar, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.kaynaklar))
                }
            }
        }
    }
}

private fun derece(deger: Double, arti: String, eksi: String): String =
    "%.2f° %s".format(Turkce, abs(deger), if (deger < 0) eksi else arti)

@Composable
private fun Ayirici() {
    HorizontalDivider(Modifier.padding(top = 15.dp, bottom = 10.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.42f))
}

@Composable
private fun Ayrintilar(durum: EkranDurumu, uydu: Uydu) {
    Ayirici()
    Text(stringResource(R.string.gorevi), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(uydu.gorev, Modifier.padding(top = 6.dp, bottom = 12.dp))
    BilgiSatiri(R.string.kurum, uydu.kurum)
    BilgiSatiri(R.string.firlatma, uydu.tarih)
    BilgiSatiri(R.string.filtre_gorev, uydu.grup)
    BilgiSatiri(R.string.filtre_tur, stringResource(when (uydu.tur) {
        "LEO" -> R.string.leo_ad
        "MEO" -> R.string.meo_ad
        else -> R.string.geo_ad
    }))
    durum.turDakika?.let { BilgiSatiri(R.string.tur_suresi, stringResource(R.string.dakika, "%,.1f".format(Turkce, it))) }
    BilgiSatiri(R.string.norad, uydu.no.toString())
    Ayirici()
    Text(stringResource(R.string.veri_baslik), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    durum.referansAni?.let {
        BilgiSatiri(R.string.referans, TarihBicimi.format(it) + " · " + SaatBicimi.format(it))
    }
    durum.kaynak?.let { BilgiSatiri(R.string.kaynak, it) }
}

@Composable
fun BilgiSatiri(etiket: Int, deger: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(stringResource(etiket), color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium)
        Text(deger, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun DegerCifti(sol: String, solDeger: String, sag: String, sagDeger: String) {
    if (LocalDensity.current.fontScale > 1.25f) {
        Deger(sol, solDeger, Modifier.fillMaxWidth())
        Deger(sag, sagDeger, Modifier.fillMaxWidth())
        return
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Deger(sol, solDeger, Modifier.weight(1f))
        VerticalDivider(Modifier.height(48.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.48f))
        Deger(sag, sagDeger, Modifier.weight(1f).padding(start = 13.dp))
    }
}

@Composable
private fun Deger(baslik: String, deger: String, modifier: Modifier) {
    Column(modifier) {
        Text(baslik, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(deger, style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.SemiBold)
    }
}
