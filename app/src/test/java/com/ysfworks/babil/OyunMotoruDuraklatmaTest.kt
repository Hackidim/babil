package com.ysfworks.babil

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OyunMotoruDuraklatmaTest {

    @Test
    fun `duraklatinca zaman ilerlemez`() {
        val m = OyunMotoru()
        m.basla()
        m.duraklat()
        val oncekiSure = m.gecenSure
        val oncekiX = m.aktifX
        repeat(10) { m.guncelle(0.016f) }
        assertEquals(oncekiSure, m.gecenSure, 0.0001f)
        assertEquals(oncekiX, m.aktifX, 0.0001f)
    }

    @Test
    fun `duraklatma fazi degistirmez`() {
        val m = OyunMotoru()
        m.basla()
        val oncekiFaz = m.faz
        m.duraklat()
        assertEquals(oncekiFaz, m.faz)
        assertTrue(m.duraklatildi)
    }

    @Test
    fun `devam edince zaman yeniden akar`() {
        val m = OyunMotoru()
        m.basla()
        m.duraklat()
        repeat(5) { m.guncelle(0.016f) }
        m.devamEt()
        assertFalse(m.duraklatildi)
        repeat(5) { m.guncelle(0.016f) }
        assertTrue("zaman akmali", m.gecenSure > 0f)
    }

    @Test
    fun `duraklatmada dokunma blok birakmaz`() {
        val m = OyunMotoru()
        m.basla()
        repeat(6) { m.guncelle(0.016f) }
        m.duraklat()
        val blokSayisi = m.bloklar.size
        m.dokun()
        m.dokun()
        assertEquals("duraklatmada blok eklenmemeli", blokSayisi, m.bloklar.size)
    }

    @Test
    fun `hazir fazinda duraklatma etkisiz`() {
        val m = OyunMotoru()
        m.duraklat()
        assertFalse("menude duraklatma anlamsiz", m.duraklatildi)
    }

    @Test
    fun `cokus zaman damgasi baslangicta sifir`() {
        val m = OyunMotoru()
        m.basla()
        assertEquals(0L, m.cokusBaslangicZamani)
    }

    @Test
    fun `cokus ile bitince zaman damgasi yazilir`() {
        val m = OyunMotoru()
        m.basla()
        var adim = 0
        while (m.faz == Faz.OYNANIYOR && adim < 20_000) {
            m.guncelle(0.016f)
            adim++
        }
        if (m.bitisSebebi == BitisSebebi.COKUS) {
            assertTrue("cokus zamani yazilmali", m.cokusBaslangicZamani > 0L)
        }
    }
}
