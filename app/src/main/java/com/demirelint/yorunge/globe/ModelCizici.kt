package com.demirelint.yorunge.globe

import android.content.res.AssetManager
import android.opengl.GLES20.*
import android.opengl.GLSurfaceView
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.min

class ModelCizici(
    private val dosyalar: AssetManager,
    private val model: String,
    private val ilkKare: () -> Unit
) : GLSurfaceView.Renderer {
    @Volatile var kamera = ModelBakisi()
    private var hazir = false
    private lateinit var uydu: UyduCizimi
    private var arkaPlan = 0
    private val koseler = ekranKoseleri()
    private var en = 1f
    private var boy = 1f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        arkaPlan = programHazirla(EKRAN_TEPE, dosyalar.metin("uzay.glsl") +
            "void main() { gl_FragColor = vec4(uzay(gl_FragCoord.xy), 1.0); }", "nokta")
        uydu = UyduCizimi(dosyalar, model)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        glViewport(0, 0, width, height)
        val kisa = min(width, height).toFloat()
        en = width / kisa
        boy = height / kisa
    }

    override fun onDrawFrame(gl: GL10?) {
        glUseProgram(arkaPlan)
        arkaPlaniCiz(koseler)
        uydu.ciz(kamera, en, boy)
        if (!hazir) {
            hazir = true
            ilkKare()
        }
    }
}
