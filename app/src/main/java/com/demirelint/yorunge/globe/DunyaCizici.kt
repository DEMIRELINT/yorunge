package com.demirelint.yorunge.globe

import android.content.res.AssetManager
import android.opengl.GLES20.*
import android.opengl.GLSurfaceView
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class DunyaCizici(
    private val dosyalar: AssetManager,
    private val ilkKare: () -> Unit
) : GLSurfaceView.Renderer {
    private var cizildi = false
    // Arayüz dokunmayı işlerken çizici son tamamlanmış kamera değerini okur.
    @Volatile var kamera = Kamera(0f, 0f, 0.88f)
    private var genislik = 1
    private var yukseklik = 1
    private var program = 0
    private val koseler = ekranKoseleri()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        program = programHazirla(
            EKRAN_TEPE, dosyalar.metin("uzay.glsl") + dosyalar.metin("dunya.frag"), "nokta"
        )
        glEnableVertexAttribArray(0)
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, koseler)
        doku(0, "yuzey", "dunya.webp")
        doku(1, "bulut", "bulut.webp")
        doku(2, "gece", "gece.jpg")
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        genislik = width
        yukseklik = height
        glViewport(0, 0, width, height)
        glUniform2f(adres("boyut"), width.toFloat(), height.toFloat())
    }

    override fun onDrawFrame(gl: GL10?) {
        val bakis = kamera
        glUniform1f(adres("yaricap"), min(genislik, yukseklik) * bakis.olcek / 2)
        glUniform1f(adres("boylam"), bakis.boylam)
        glUniform2f(adres("enlem"), sin(bakis.enlem), cos(bakis.enlem))
        // Ekranı kaplayan iki üçgenin her pikselinde küre kesişimi hesaplanır.
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4)
        if (!cizildi) {
            cizildi = true
            ilkKare()
        }
    }

    private fun adres(ad: String) = glGetUniformLocation(program, ad)

    private fun doku(sira: Int, ad: String, dosya: String) {
        dosyalar.dokuYukle(dosya, sira)
        glUniform1i(adres(ad), sira)
    }
}
