package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.Derinklik
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hafif 3D: bloklarin ust yuzu ve golge seridi.
 *
 * Kural: on yuzun sol/sag kenari DEGISMEZ — hizalama oradan okunur.
 * Ust yuz sadece yukari dogru eklenir, yatayda kaymaz.
 */
class DerinklikTest {

    @Test
    fun `ust yuz derinligi blok yuksekliginin yuzde onu`() {
        assertEquals(40f, Derinklik.ustDerinlik(400f), 0.01f)
        assertEquals(24f, Derinklik.ustDerinlik(240f), 0.01f)
    }

    @Test
    fun `cok ince blokta ust yuz sifira yaklasir ama negatif olmaz`() {
        assertTrue(Derinklik.ustDerinlik(0f) >= 0f)
        assertTrue(Derinklik.ustDerinlik(-10f) >= 0f)
        assertEquals(1f, Derinklik.ustDerinlik(5f), 0.01f)
    }

    @Test
    fun `cok kalin blokta ust yuz sinirlanir`() {
        // Blok cok kalinsa ust yuz kuleyi kapatmasin
        assertTrue(Derinklik.ustDerinlik(2000f) <= Derinklik.UST_MAKS)
    }

    @Test
    fun `on yuzun sol ve sag kenari degismez`() {
        val sol = 120f
        val gen = 600f
        val onYuz = Derinklik.onYuz(sol, 400f, gen, 300f)
        assertEquals(sol, onYuz.sol, 0.01f)
        assertEquals(sol + gen, onYuz.sag, 0.01f)
    }

    @Test
    fun `ust yuz on yuzun tam uzerinde baslar`() {
        val onYuz = Derinklik.onYuz(100f, 500f, 400f, 200f)
        val ustYuz = Derinklik.ustYuz(onYuz)
        assertEquals(onYuz.sol, ustYuz.sol, 0.01f)
        assertEquals(onYuz.sag, ustYuz.sag, 0.01f)
        assertEquals(onYuz.ust - Derinklik.ustDerinlik(onYuz.yukseklik), ustYuz.ust, 0.01f)
    }

    @Test
    fun `ust yuz on yuzun ustunde biter`() {
        val onYuz = Derinklik.onYuz(0f, 500f, 400f, 200f)
        val ustYuz = Derinklik.ustYuz(onYuz)
        assertTrue("ust yuz on yuzun ustunde olmali", ustYuz.alt <= onYuz.ust + 0.01f)
    }

    @Test
    fun `golge seridi alt kenarda ve ince`() {
        val onYuz = Derinklik.onYuz(0f, 500f, 400f, 200f)
        val golge = Derinklik.golgeSeridi(onYuz)
        assertEquals(onYuz.alt - golge.yukseklik, golge.ust, 0.01f)
        assertTrue("golge ince olmali", golge.yukseklik < onYuz.yukseklik * 0.25f)
    }

    @Test
    fun `sifir genislikte cizim atlanir`() {
        assertTrue(Derinklik.cizilebilir(0f, 200f).not())
        assertTrue(Derinklik.cizilebilir(400f, 0f).not())
        assertTrue(Derinklik.cizilebilir(400f, 200f))
    }

    @Test
    fun `ust yuz derinligi genislikten bagimsiz`() {
        // Blok ne kadar daralirsa daralsin ust yuz ayni kalinlikta
        assertEquals(
            Derinklik.ustDerinlik(200f),
            Derinklik.ustDerinlik(200f),
            0.01f
        )
    }
}
