package com.demirelint.yorunge.globe

import android.content.res.AssetManager
import android.opengl.GLES20.*
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.min

data class ModelBakisi(val yatay: Float = -22f, val dikey: Float = -32f, val olcek: Float = 1f) {
    fun hareket(dx: Float, dy: Float, oran: Float) =
        ModelBakisi((yatay + dx) % 360, (dikey + dy) % 360, (olcek * oran).coerceIn(0.65f, 5f))
}

class ModelCizici(
    private val dosyalar: AssetManager,
    model: String,
    private val ilkKare: () -> Unit
) : GLSurfaceView.Renderer {
    private val klasor = "modeller/$model"
    @Volatile var kamera = ModelBakisi()
    private var hazir = false
    private var program = 0
    private var arkaPlan = 0
    private val koseler = ekranKoseleri()
    private var en = 1f
    private var boy = 1f
    private val bakis = FloatArray(16)
    private val izdusum = FloatArray(16)
    private val parcalar = mutableListOf<Parca>()

    private data class Parca(
        val doku: Int, val renk: FloatArray,
        val koseler: Int, val indisler: Int, val adet: Int
    )

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        arkaPlan = programHazirla(EKRAN_TEPE, dosyalar.metin("uzay.glsl") +
            "void main() { gl_FragColor = vec4(uzay(gl_FragCoord.xy), 1.0); }", "nokta")
        program = programHazirla(dosyalar.metin("model.vert"),
            dosyalar.metin("model.frag"), "nokta", "normal", "koordinat")
        glEnableVertexAttribArray(0)
        glUniform1i(adres("doku"), 0)
        modeliYukle()
    }

    private fun modeliYukle() {
        // Modelin dönüşümleri önceden uygulandı. Telefonda yalnızca
        // her parçanın rengi, dokusu, köşeleri ve üçgen indisleri okunur.
        val veri = ByteBuffer.wrap(dosyalar.open("$klasor/model.bin").use { it.readBytes() })
            .order(ByteOrder.LITTLE_ENDIAN)
        val dokular = mutableMapOf<Int, Int>()
        parcalar.clear()
        repeat(veri.int) {
            val no = veri.int
            val doku = if (no < 0) 0 else dokular.getOrPut(no) {
                dosyalar.dokuYukle("$klasor/$no.webp", tekrar = true)
            }
            val renk = FloatArray(3) { veri.float }
            val koseSayisi = veri.int
            val indisSayisi = veri.int
            val koseler = aktar(veri, GL_ARRAY_BUFFER, koseSayisi * 16)
            val indisler = aktar(veri, GL_ELEMENT_ARRAY_BUFFER, indisSayisi * 2)
            parcalar.add(Parca(doku, renk, koseler, indisler, indisSayisi))
        }
    }

    private fun aktar(veri: ByteBuffer, tur: Int, uzunluk: Int): Int {
        val id = IntArray(1)
        glGenBuffers(1, id, 0)
        glBindBuffer(tur, id[0])
        glBufferData(tur, uzunluk, veri, GL_STATIC_DRAW)
        veri.position(veri.position() + uzunluk)
        return id[0]
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        glViewport(0, 0, width, height)
        val kisa = min(width, height).toFloat()
        en = width / kisa
        boy = height / kisa
    }

    override fun onDrawFrame(gl: GL10?) {
        val aci = kamera
        // Önce yıldızlar, ardından derinlik testiyle uydunun görünen yüzleri.
        glClear(GL_DEPTH_BUFFER_BIT)
        glDisable(GL_DEPTH_TEST)
        glUseProgram(arkaPlan)
        glBindBuffer(GL_ARRAY_BUFFER, 0)
        glDisableVertexAttribArray(1)
        glDisableVertexAttribArray(2)
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, koseler)
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4)

        glUseProgram(program)
        glEnable(GL_DEPTH_TEST)
        glEnableVertexAttribArray(1)
        glEnableVertexAttribArray(2)
        val olcek = (if (en > boy) 1.16f else 1.02f) / aci.olcek
        Matrix.orthoM(izdusum, 0, -en * olcek, en * olcek, -boy * olcek, boy * olcek, -3f, 3f)
        Matrix.setRotateM(bakis, 0, 26f, 0f, 0f, 1f)
        Matrix.rotateM(bakis, 0, aci.dikey, 1f, 0f, 0f)
        Matrix.rotateM(bakis, 0, aci.yatay, 0f, 1f, 0f)
        glUniformMatrix4fv(adres("bakis"), 1, false, bakis, 0)
        glUniformMatrix4fv(adres("izdusum"), 1, false, izdusum, 0)
        for (parca in parcalar) {
            glUniform3fv(adres("renk"), 1, parca.renk, 0)
            glUniform1i(adres("dokulu"), if (parca.doku == 0) 0 else 1)
            if (parca.doku != 0) glBindTexture(GL_TEXTURE_2D, parca.doku)
            glBindBuffer(GL_ARRAY_BUFFER, parca.koseler)
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, parca.indisler)
            // 16 baytlık köşede sırasıyla konum, yüzey normali ve doku koordinatı bulunur.
            glVertexAttribPointer(0, 3, GL_SHORT, true, 16, 0)
            glVertexAttribPointer(1, 3, GL_SHORT, true, 16, 6)
            glVertexAttribPointer(2, 2, GL_SHORT, true, 16, 12)
            glDrawElements(GL_TRIANGLES, parca.adet, GL_UNSIGNED_SHORT, 0)
        }
        if (!hazir) {
            hazir = true
            ilkKare()
        }
    }

    private fun adres(ad: String) = glGetUniformLocation(program, ad)
}
