package com.demirelint.yorunge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.demirelint.yorunge.R
import com.demirelint.yorunge.globe.CizimYuzeyi
import com.demirelint.yorunge.globe.ModelCizici
import com.demirelint.yorunge.globe.ModelBakisi
import kotlin.math.min

private val bakisKaydi = listSaver<ModelBakisi, Float>(
    save = { listOf(it.yatay, it.dikey, it.olcek) },
    restore = { ModelBakisi(it[0], it[1], it[2]) }
)

@Composable
fun YakinGorunum(model: String, geri: () -> Unit) {
    val baglam = LocalContext.current
    var hazir by remember { mutableStateOf(false) }
    var kamera by rememberSaveable(stateSaver = bakisKaydi) { mutableStateOf(ModelBakisi()) }
    val cizici = remember(model) { ModelCizici(baglam.assets, model) { hazir = true } }
    val aciklama = stringResource(R.string.model_aciklama)
    val olcek = stringResource(R.string.model_olcegi, (kamera.olcek * 100).toInt())
    val saga = stringResource(R.string.saga)
    val sola = stringResource(R.string.sola)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val yatay = maxWidth > maxHeight
        Box(Modifier.fillMaxSize()
            .semantics {
                contentDescription = aciklama
                if (hazir) stateDescription = olcek
                customActions = listOf(
                    CustomAccessibilityAction(sola) { kamera = kamera.hareket(-25f, 0f, 1f); true },
                    CustomAccessibilityAction(saga) { kamera = kamera.hareket(25f, 0f, 1f); true }
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, kayma, oran, _ ->
                    val derece = 180f / min(size.width, size.height)
                    kamera = kamera.hareket(kayma.x * derece, kayma.y * derece, oran)
                }
            }) {
            CizimYuzeyi(cizici) {
                if (cizici.kamera != kamera) {
                    cizici.kamera = kamera
                    it.requestRender()
                }
            }
            if (!hazir) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
        }
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = geri) { Icon(painterResource(R.drawable.geri), stringResource(R.string.geri)) }
            Text(stringResource(R.string.model_baslik), style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
        }
        Column(Modifier.align(if (yatay) Alignment.BottomEnd else Alignment.BottomCenter)
            .padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (!yatay) Text(stringResource(R.string.model_ipucu),
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedIconButton(onClick = { kamera = kamera.hareket(0f, 0f, 0.8f) },
                    modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.eksi), stringResource(R.string.uzaklastir))
                }
                FilledIconButton(onClick = { kamera = ModelBakisi() }, modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.odak), stringResource(R.string.model_odak))
                }
                OutlinedIconButton(onClick = { kamera = kamera.hareket(0f, 0f, 1.25f) },
                    modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.arti), stringResource(R.string.yakinlastir))
                }
            }
            if (!yatay) Text(stringResource(R.string.model_kaynak), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
