package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.BantPaleti
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BantPaletiTest {

    @Test
    fun `kat 0 ile 9 arasi birinci bantta`() {
        assertEquals(0, BantPaleti.index(0))
        assertEquals(0, BantPaleti.index(9))
    }

    @Test
    fun `her 10 katta bant degisir`() {
        assertEquals(1, BantPaleti.index(10))
        assertEquals(2, BantPaleti.index(20))
        assertEquals(3, BantPaleti.index(30))
        assertEquals(4, BantPaleti.index(40))
    }

    @Test
    fun `cok yuksek katlar son bantta kalir`() {
        assertEquals(4, BantPaleti.index(50))
        assertEquals(4, BantPaleti.index(137))
        assertEquals(4, BantPaleti.index(9999))
    }

    @Test
    fun `negatif kat cokmemeli`() {
        assertEquals(0, BantPaleti.index(-1))
        assertEquals(0, BantPaleti.index(-500))
    }

    @Test
    fun `bes bant var ve her birinde en az uc blok tonu`() {
        assertEquals(5, BantPaleti.bantlar.size)
        BantPaleti.bantlar.forEach { bant ->
            assertTrue("blok tonu yetersiz", bant.blokTonlari.size >= 3)
        }
    }

    @Test
    fun `blok tonu kat ile dongusel secilir ve tasmaz`() {
        val bant = BantPaleti.bant(0)
        assertTrue(BantPaleti.blokTonu(0, 0) in bant.blokTonlari)
        assertTrue(BantPaleti.blokTonu(0, 999) in bant.blokTonlari)
    }
}
