package com.demirelint.yorunge.globe

import android.content.res.AssetManager
import android.graphics.BitmapFactory
import android.opengl.GLES20.*
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

// Dünya ve uydu ayrıntısı aynı yüzey yaşam döngüsünü kullanır.
@Composable
fun CizimYuzeyi(cizici: GLSurfaceView.Renderer, guncelle: (GLSurfaceView) -> Unit) {
    val baglam = LocalContext.current
    val yuzey = remember(cizici) {
        GLSurfaceView(baglam).apply {
            setEGLContextClientVersion(2)
            preserveEGLContextOnPause = true
            setRenderer(cizici)
            renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
        }
    }
    LifecycleResumeEffect(yuzey) {
        yuzey.onResume()
        onPauseOrDispose { yuzey.onPause() }
    }
    AndroidView(factory = { yuzey }, modifier = Modifier.fillMaxSize(), update = guncelle)
}

private fun derle(tur: Int, kod: String): Int {
    val id = glCreateShader(tur)
    glShaderSource(id, kod)
    glCompileShader(id)
    val durum = IntArray(1)
    glGetShaderiv(id, GL_COMPILE_STATUS, durum, 0)
    check(durum[0] == GL_TRUE) { glGetShaderInfoLog(id) }
    return id
}

fun programHazirla(tepeKodu: String, renkKodu: String, vararg alanlar: String): Int {
    val tepe = derle(GL_VERTEX_SHADER, tepeKodu)
    val renk = derle(GL_FRAGMENT_SHADER, renkKodu)
    val program = glCreateProgram()
    glAttachShader(program, tepe)
    glAttachShader(program, renk)
    alanlar.forEachIndexed { i, ad -> glBindAttribLocation(program, i, ad) }
    glLinkProgram(program)
    val durum = IntArray(1)
    glGetProgramiv(program, GL_LINK_STATUS, durum, 0)
    check(durum[0] == GL_TRUE) { glGetProgramInfoLog(program) }
    glDeleteShader(tepe)
    glDeleteShader(renk)
    glUseProgram(program)
    return program
}

fun AssetManager.metin(dosya: String) = open(dosya).bufferedReader().use { it.readText() }

fun AssetManager.dokuYukle(dosya: String, sira: Int = 0, tekrar: Boolean = false): Int {
    // Eski cihazlarda desteklenmeyen bir dokuyu GPU'ya göndermeden önce küçült.
    val sinir = IntArray(1)
    glGetIntegerv(GL_MAX_TEXTURE_SIZE, sinir, 0)
    val ayar = BitmapFactory.Options()
    if (sinir[0] in 1 until 4096) {
        ayar.inJustDecodeBounds = true
        open(dosya).use { BitmapFactory.decodeStream(it, null, ayar) }
        ayar.inJustDecodeBounds = false
        ayar.inSampleSize = 1
        while (maxOf(ayar.outWidth, ayar.outHeight) / ayar.inSampleSize > sinir[0]) {
            ayar.inSampleSize *= 2
        }
    }
    val resim = open(dosya).use { BitmapFactory.decodeStream(it, null, ayar) } ?: error(dosya)
    val id = IntArray(1)
    glGenTextures(1, id, 0)
    glActiveTexture(GL_TEXTURE0 + sira)
    glBindTexture(GL_TEXTURE_2D, id[0])
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR)
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR)
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT)
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, if (tekrar) GL_REPEAT else GL_CLAMP_TO_EDGE)
    GLUtils.texImage2D(GL_TEXTURE_2D, 0, resim, 0)
    glGenerateMipmap(GL_TEXTURE_2D)
    resim.recycle()
    return id[0]
}

internal const val EKRAN_TEPE = "attribute vec2 nokta; void main() { gl_Position = vec4(nokta, 0.0, 1.0); }"

// Modelden sonra tekrar Dünya veya yıldızlar çizileceğinde köşe düzenini geri kur.
internal fun arkaPlaniCiz(koseler: FloatBuffer) {
    glDisable(GL_DEPTH_TEST)
    glBindBuffer(GL_ARRAY_BUFFER, 0)
    glEnableVertexAttribArray(0)
    glDisableVertexAttribArray(1)
    glDisableVertexAttribArray(2)
    glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, koseler)
    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4)
}

internal fun ekranKoseleri() = ByteBuffer.allocateDirect(8 * 4).order(ByteOrder.nativeOrder())
        .asFloatBuffer().apply {
            put(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f))
            position(0)
        }
