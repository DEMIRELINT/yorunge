package com.demirelint.yorunge.globe

import android.content.res.AssetManager
import android.graphics.BitmapFactory
import android.opengl.GLES20.*
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import java.nio.ByteBuffer
import java.nio.ByteOrder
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
    private val koseler = ByteBuffer.allocateDirect(8 * 4).order(ByteOrder.nativeOrder())
        .asFloatBuffer().apply {
            put(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f))
            position(0)
        }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        val tepe = derle(GL_VERTEX_SHADER,
            "attribute vec2 nokta; void main() { gl_Position = vec4(nokta, 0.0, 1.0); }")
        val renk = derle(GL_FRAGMENT_SHADER,
            dosyalar.open("dunya.frag").bufferedReader().use { it.readText() })
        program = glCreateProgram()
        glAttachShader(program, tepe)
        glAttachShader(program, renk)
        glBindAttribLocation(program, 0, "nokta")
        glLinkProgram(program)
        val durum = IntArray(1)
        glGetProgramiv(program, GL_LINK_STATUS, durum, 0)
        check(durum[0] == GL_TRUE) { glGetProgramInfoLog(program) }
        glDeleteShader(tepe)
        glDeleteShader(renk)
        glUseProgram(program)
        glEnableVertexAttribArray(0)
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, koseler)
        doku(0, "yuzey", "dunya.png")
        doku(1, "bulut", "bulut.jpg")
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

    private fun derle(tur: Int, kod: String): Int {
        val id = glCreateShader(tur)
        glShaderSource(id, kod)
        glCompileShader(id)
        val durum = IntArray(1)
        glGetShaderiv(id, GL_COMPILE_STATUS, durum, 0)
        check(durum[0] == GL_TRUE) { glGetShaderInfoLog(id) }
        return id
    }

    private fun doku(sira: Int, ad: String, dosya: String) {
        val resim = dosyalar.open(dosya).use(BitmapFactory::decodeStream)
        val id = IntArray(1)
        glGenTextures(1, id, 0)
        glActiveTexture(GL_TEXTURE0 + sira)
        glBindTexture(GL_TEXTURE_2D, id[0])
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GL_TEXTURE_2D, 0, resim, 0)
        glGenerateMipmap(GL_TEXTURE_2D)
        glUniform1i(adres(ad), sira)
        resim.recycle()
    }
}
