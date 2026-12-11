package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.Izgara
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IzgaraTest {

    @Test
    fun `otur asagi yuvarlar`() {
        assertEquals(12f, Izgara.otur(15f, 4f), 0.001f)
        assertEquals(12f, Izgara.otur(12f, 4f), 0.001f)
        assertEquals(0f, Izgara.otur(3.9f, 4f), 0.001f)
    }

    @Test
    fun `otur negatif degeri de dogru yuvarlar`() {
        assertEquals(-4f, Izgara.otur(-2f, 4f), 0.001f)
        assertEquals(-8f, Izgara.otur(-5f, 4f), 0.001f)
    }

    @Test
    fun `genislik en yakin piksel katina oturur`() {
        assertEquals(16f, Izgara.oturGenislik(15f, 4f), 0.001f)
        assertEquals(16f, Izgara.oturGenislik(17f, 4f), 0.001f)
        assertEquals(152f, Izgara.oturGenislik(150f, 4f), 0.001f)
    }

    @Test
    fun `genislik en az bir piksel kalir`() {
        assertEquals(4f, Izgara.oturGenislik(0.5f, 4f), 0.001f)
        assertEquals(4f, Izgara.oturGenislik(0f, 4f), 0.001f)
        assertEquals(4f, Izgara.oturGenislik(-10f, 4f), 0.001f)
    }

    @Test
    fun `piksel sayisi sifirdan kucuk olmaz`() {
        assertTrue(Izgara.pikselSayisi(0f, 4f) >= 0)
        assertTrue(Izgara.pikselSayisi(-5f, 4f) >= 0)
        assertEquals(10, Izgara.pikselSayisi(40f, 4f))
    }

    @Test
    fun `piksel sifir veya negatifse cokme yok`() {
        assertEquals(15f, Izgara.otur(15f, 0f), 0.001f)
        assertEquals(4f, Izgara.oturGenislik(4f, -1f), 0.001f)
    }
}
