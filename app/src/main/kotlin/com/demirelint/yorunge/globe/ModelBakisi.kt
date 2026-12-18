package com.demirelint.yorunge.globe

data class ModelBakisi(
    val yatay: Float = -22f,
    val dikey: Float = -32f,
    val olcek: Float = 1f,
    val x: Float = 0f,
    val y: Float = 0f
) {
    fun dondur(dx: Float, dy: Float) = copy(yatay = (yatay + dx) % 360, dikey = (dikey + dy) % 360)

    // Odak ve kayma, ekranın kısa kenarına oranlanır. Pozitif y aşağı doğrudur.
    fun yakinlastir(
        oran: Float, odakX: Float = 0f, odakY: Float = 0f, dx: Float = 0f, dy: Float = 0f
    ): ModelBakisi {
        val yeni = (olcek * oran).coerceIn(EN_UZAK, EN_YAKIN)
        val sinir = (yeni - 1f).coerceAtLeast(0f) / 2
        // Merkez kaymasını da ölçekle ki parmakların arasındaki parça yerinde kalsın.
        fun kaydir(yer: Float, odak: Float, fark: Float) =
            (odak + (yer - odak) * yeni / olcek + fark).coerceIn(-sinir, sinir)
        return copy(olcek = yeni, x = kaydir(x, odakX, dx), y = kaydir(y, odakY, dy))
    }

    companion object {
        const val EN_UZAK = 0.65f
        const val EN_YAKIN = 8f
    }
}
