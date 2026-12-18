package com.demirelint.yorunge.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R
import com.demirelint.yorunge.data.Uydu
import kotlinx.coroutines.launch

@Composable
fun KatalogEkrani(
    uydular: List<Uydu>,
    seciliNo: Int,
    favoriler: Set<Int>,
    favoriDegistir: (Int) -> Unit,
    sec: (Int) -> Unit,
    geri: () -> Unit
) {
    var sorgu by rememberSaveable { mutableStateOf("") }
    var grup by rememberSaveable { mutableStateOf<String?>(null) }
    var tur by rememberSaveable { mutableStateOf<String?>(null) }
    var yildizli by rememberSaveable { mutableStateOf(false) }
    val gruplar = remember(uydular) { uydular.map { it.grup }.distinct() }
    val sonuc = remember(uydular, sorgu, grup, tur, yildizli, favoriler) {
        katalogFiltrele(uydular, sorgu, grup, tur, if (yildizli) favoriler else null)
    }
    val liste = rememberLazyListState()
    val kapsam = rememberCoroutineScope()
    val odak = LocalFocusManager.current
    fun basaDon() { kapsam.launch { liste.scrollToItem(0) } }
    fun temizle() {
        sorgu = ""
        grup = null
        tur = null
        odak.clearFocus()
        basaDon()
    }

    val klavye = WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        val yanYana = maxWidth >= 530.dp && maxHeight < 480.dp
        val sadeceArama = klavye && maxHeight < 440.dp
        val kontroller: @Composable () -> Unit = {
            if (!sadeceArama) {
                Row(Modifier.fillMaxWidth().heightIn(min = 60.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = geri) { Icon(painterResource(R.drawable.geri), stringResource(R.string.geri)) }
                    Text(stringResource(R.string.uydular), Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(pluralStringResource(R.plurals.sonuc_sayisi, sonuc.size, sonuc.size),
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp))
                }
            }
            TextField(value = sorgu, onValueChange = { sorgu = it; basaDon() },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                leadingIcon = { Icon(painterResource(R.drawable.ara), null) },
                label = { Text(stringResource(R.string.ara)) },
                trailingIcon = {
                    if (sorgu.isNotEmpty()) {
                        IconButton(onClick = { sorgu = ""; basaDon() }) {
                            Icon(painterResource(R.drawable.temizle), stringResource(R.string.arama_sil))
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { odak.clearFocus() }),
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent
                )
            )
            if (!sadeceArama) {
                PrimaryTabRow(selectedTabIndex = if (yildizli) 1 else 0,
                    containerColor = MaterialTheme.colorScheme.background) {
                    listOf(R.string.tumu, R.string.favoriler).forEachIndexed { i, baslik ->
                        Tab(selected = yildizli == (i == 1), onClick = {
                            yildizli = i == 1
                            odak.clearFocus()
                            basaDon()
                        }, text = { Text(stringResource(baslik), style = MaterialTheme.typography.titleMedium) },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Filtre(stringResource(R.string.filtre_gorev), grup, gruplar) { grup = it; basaDon() }
                    Filtre(stringResource(R.string.filtre_tur), tur, listOf("LEO", "MEO", "GEO")) { tur = it; basaDon() }
                    if (grup != null || tur != null || sorgu.isNotEmpty()) {
                        IconButton(onClick = { temizle() }) {
                            Icon(painterResource(R.drawable.temizle), stringResource(R.string.temizle))
                        }
                    }
                }
            }
        }

        val sonuclar: @Composable () -> Unit = {
            LazyColumn(Modifier.fillMaxSize(), state = liste) {
                if (sonuc.isEmpty()) {
                    item {
                        val bosFavori = yildizli && favoriler.isEmpty()
                        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(if (bosFavori) R.string.bos_favori else R.string.bos_sonuc),
                                textAlign = TextAlign.Center)
                            TextButton(onClick = { if (bosFavori) yildizli = false; temizle() }) {
                                Text(stringResource(if (bosFavori) R.string.tum_uydular else R.string.temizle))
                            }
                        }
                    }
                }
                items(sonuc, key = { it.no }) { uydu ->
                    UyduSatiri(uydu, uydu.no == seciliNo, uydu.no in favoriler, favoriDegistir) {
                        odak.clearFocus()
                        sec(uydu.no)
                    }
                }
            }
        }

        // Kısa yatay pencerelerde filtreler, sonuç listesinin yüksekliğini azaltmaz.
        if (yanYana) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(0.47f).verticalScroll(rememberScrollState())) { kontroller() }
                Box(Modifier.weight(0.53f)) { sonuclar() }
            }
        } else {
            Column {
                kontroller()
                Box(Modifier.weight(1f)) { sonuclar() }
            }
        }
    }
}

@Composable
private fun Filtre(baslik: String, secili: String?, liste: List<String>, degistir: (String?) -> Unit) {
    var acik by remember { mutableStateOf(false) }
    Box {
        FilterChip(selected = secili != null, onClick = { acik = true },
            label = { Text(secili ?: baslik) },
            trailingIcon = { Icon(painterResource(R.drawable.asagi), null, Modifier.size(18.dp)) },
            colors = FilterChipDefaults.filterChipColors(labelColor = MaterialTheme.colorScheme.onSurface,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary))
        DropdownMenu(acik, onDismissRequest = { acik = false }, containerColor = MaterialTheme.colorScheme.surface) {
            (listOf(null) + liste).forEach { ad ->
                DropdownMenuItem(text = { Text(ad ?: stringResource(R.string.tumu)) },
                    onClick = { acik = false; degistir(ad) })
            }
        }
    }
}

@Composable
private fun UyduSatiri(
    uydu: Uydu, secili: Boolean, favori: Boolean, favoriDegistir: (Int) -> Unit, sec: () -> Unit
) {
    val renk = MaterialTheme.colorScheme
    val simge = when (uydu.grup) {
        "Uzay istasyonları" -> R.drawable.istasyon
        "Haberleşme" -> R.drawable.anten
        "Bilim" -> R.drawable.bilim
        "Meteoroloji" -> R.drawable.meteoroloji
        "Konumlama" -> R.drawable.konum
        "Yer gözlemi" -> R.drawable.gozlem
        else -> R.drawable.uydu
    }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
        .background(if (secili) renk.surfaceVariant else renk.background)
        .semantics { selected = secili }.clickable(onClick = sec)
        .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(simge), null, Modifier.size(30.dp), tint = renk.onSurfaceVariant)
        VerticalDivider(Modifier.padding(horizontal = 14.dp).height(36.dp), color = renk.outline.copy(alpha = 0.5f))
        Column(Modifier.weight(1f)) {
            Text(uydu.ad, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                color = if (secili) renk.primary else renk.onSurface)
            Text("${uydu.grup}  ·  ${uydu.tur}", color = renk.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium)
        }
        FavoriDugmesi(uydu, favori, favoriDegistir)
    }
    if (!secili) HorizontalDivider(color = renk.outline.copy(alpha = 0.26f))
}
