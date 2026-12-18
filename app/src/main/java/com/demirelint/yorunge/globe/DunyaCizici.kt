package com.demirelint.yorunge.globe

import android.content.res.AssetManager
import android.opengl.GLES20.*
import android.opengl.GLSurfaceView
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.*

// Kamera ile işaretin aynı kareye ait olması için çiziciye birlikte verilir.
internal data class Sahne(val kamera: Kamera, val model: KureModeli? = null)
internal data class KureModeli(val ad: String, val x: Float, val y: Float, val cap: Float, val bakis: ModelBakisi)

internal class DunyaCizici(
    private val dosyalar: AssetManager,
    private val ilkKare: () -> Unit
) : GLSurfaceView.Renderer {
    @Volatile var sahne = Sahne(Kamera(0f, 0f, 0.88f))
    private var cizildi = false
    private var genislik = 1
    private var yukseklik = 1
    private var program = 0
    private var uydu: UyduCizimi? = null
    private var yuzey = 0
    private val koseler = ekranKoseleri()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        uydu = null
        program = programHazirla(
            EKRAN_TEPE, dosyalar.metin("uzay.glsl") + dosyalar.metin("dunya.frag"), "nokta"
        )
        yuzey = dosyalar.dokuYukle("dunya.webp", 0)
        dosyalar.dokuYukle("bulut.webp", 1)
        dosyalar.dokuYukle("gece.jpg", 2)
        glUniform1i(adres("yuzey"), 0)
        glUniform1i(adres("bulut"), 1)
        glUniform1i(adres("gece"), 2)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        genislik = width
        yukseklik = height
        glUseProgram(program)
        glUniform2f(adres("boyut"), width.toFloat(), height.toFloat())
    }

    override fun onDrawFrame(gl: GL10?) {
        val (bakis, model) = sahne
        glViewport(0, 0, genislik, yukseklik)
        glUseProgram(program)
        // Uydu da ilk doku birimini kullanır. Dünya için yüzey haritasını geri bağla.
        glActiveTexture(GL_TEXTURE0)
        glBindTexture(GL_TEXTURE_2D, yuzey)
        glUniform1f(adres("yaricap"), min(genislik, yukseklik) * bakis.olcek / 2)
        glUniform1f(adres("boylam"), bakis.boylam)
        glUniform2f(adres("enlem"), sin(bakis.enlem), cos(bakis.enlem))
        if (model == null) glUniform3f(adres("uydu"), 0f, 0f, 0f)
        else glUniform3f(adres("uydu"), model.x, yukseklik - model.y, model.cap / 2)
        arkaPlaniCiz(koseler)
        if (model != null) modeliCiz(model)
        if (!cizildi) {
            cizildi = true
            ilkKare()
        }
    }

    private fun modeliCiz(model: KureModeli) {
        if (uydu?.ad != model.ad) {
            uydu?.birak()
            uydu = UyduCizimi(dosyalar, model.ad)
        }
        // Android sol üstten, OpenGL sol alttan ölçer. Küçük kareyi işarete ortala.
        val cap = model.cap.roundToInt()
        glViewport((model.x - cap / 2f).roundToInt(),
            (yukseklik - model.y - cap / 2f).roundToInt(), cap, cap)
        uydu?.ciz(model.bakis)
    }

    private fun adres(ad: String) = glGetUniformLocation(program, ad)
}
