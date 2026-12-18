package com.demirelint.yorunge.globe

import android.content.res.AssetManager
import android.opengl.GLES20.*
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder

// Ayrıntıda ve Dünya üzerinde aynı model kullanılır. Yalnızca OpenGL iş parçacığı çağırır.
internal class UyduCizimi(private val dosyalar: AssetManager, val ad: String) {
    private val klasor = "modeller/$ad"
    private val program = programHazirla(dosyalar.metin("model.vert"),
        dosyalar.metin("model.frag"), "nokta", "normal", "koordinat")
    private val bakis = FloatArray(16)
    private val izdusum = FloatArray(16)
    private val parcalar = mutableListOf<Parca>()

    private data class Parca(
        val doku: Int, val renk: FloatArray,
        val koseler: Int, val indisler: Int, val adet: Int
    )

    init {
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

    fun ciz(aci: ModelBakisi, en: Float = 1f, boy: Float = 1f) {
        glActiveTexture(GL_TEXTURE0)
        glClear(GL_DEPTH_BUFFER_BIT)
        glUseProgram(program)
        glEnable(GL_DEPTH_TEST)
        glEnableVertexAttribArray(1)
        glEnableVertexAttribArray(2)
        val olcek = 1.13f / aci.olcek
        Matrix.orthoM(izdusum, 0, -en * olcek, en * olcek, -boy * olcek, boy * olcek, -3f, 3f)
        Matrix.setIdentityM(bakis, 0)
        Matrix.translateM(bakis, 0, 2 * olcek * aci.x, -2 * olcek * aci.y, 0f)
        Matrix.rotateM(bakis, 0, 26f, 0f, 0f, 1f)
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
    }

    // Aynı yüzeyde başka bir uyduya geçmeden önce eskisinin GPU belleğini bırak.
    fun birak() {
        val tamponlar = parcalar.flatMap { listOf(it.koseler, it.indisler) }.toIntArray()
        val dokular = parcalar.map { it.doku }.filter { it != 0 }.distinct().toIntArray()
        glDeleteBuffers(tamponlar.size, tamponlar, 0)
        if (dokular.isNotEmpty()) glDeleteTextures(dokular.size, dokular, 0)
        glDeleteProgram(program)
    }

    private fun adres(ad: String) = glGetUniformLocation(program, ad)
}
