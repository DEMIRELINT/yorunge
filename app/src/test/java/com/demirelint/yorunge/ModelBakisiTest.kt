package com.demirelint.yorunge

import com.demirelint.yorunge.globe.ModelBakisi
import org.junit.Assert.assertEquals
import org.junit.Test

class ModelBakisiTest {
    @Test fun odakBuyuturkenYerindeKalirVeGeriDonunceMerkezlenir() {
        val yakin = ModelBakisi().yakinlastir(2f, 0.2f, -0.1f)
        assertEquals(0.2f, 0.2f * yakin.olcek + yakin.x, 0.001f)
        assertEquals(-0.1f, -0.1f * yakin.olcek + yakin.y, 0.001f)
        val kaydi = yakin.yakinlastir(1f, dx = 0.3f, dy = -0.1f)
        assertEquals(0.1f, kaydi.x, 0.001f)
        assertEquals(0f, kaydi.yakinlastir(0.5f).x, 0.001f)
    }

    @Test fun donusVeKaydirmaSinirlariAsmaz() {
        val bakis = ModelBakisi().yakinlastir(15f, dx = 12f, dy = -7f).dondur(365f, 370f)
        assertEquals(343f, bakis.yatay)
        assertEquals(338f, bakis.dikey)
        assertEquals(8f, bakis.olcek)
        assertEquals(3.5f, bakis.x)
        assertEquals(-3.5f, bakis.y)
        assertEquals(0.65f, bakis.yakinlastir(0.01f).olcek)
    }
}
