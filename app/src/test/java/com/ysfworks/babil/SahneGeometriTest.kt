package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.SahneGeometri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sahne koordinat modeli — TEK KAYNAK.
 *
 * Tum dikey olculer blok yuksekliginden (bh) turer. Baska hicbir sabit
 * yok. Bu, "bloklar ust uste binmiyor / bosluk var" sorununun kok cozumu.
 */
class SahneGeometriTest {

    @Test
    fun `blok yuksekligi ekranin on birde biri`() {
        val g = SahneGeometri(ekranGen = 1080f, ekranYuk = 2400f)
        assertEquals(2400f / 11f, g.bh, 0.01f)
    }

    @Test
    fun `ust yuz blok yuksekliginden turer`() {
        val g = SahneGeometri(1080f, 2400f)
        assertEquals(g.bh * 0.12f, g.ustYuz, 0.01f)
    }

    @Test
    fun `on yuz ust yuz cikarilarak bulunur`() {
        val g = SahneGeometri(1080f, 2400f)
        assertEquals(g.bh - g.ustYuz, g.onYuz, 0.01f)
    }

    @Test
    fun `bloklar tam bitisik - bosluk yok`() {
        val g = SahneGeometri(1080f, 2400f)
        // 0. kat ve 1. kat
        val b0 = g.blok(0, kamera = 0f)
        val b1 = g.blok(1, kamera = 0f)
        // 1. blok, 0. blogun tam ustunde bitmeli
        assertEquals(b0.ust, b1.alt, 0.01f)
    }

    @Test
    fun `bloklar ust uste binmez`() {
        val g = SahneGeometri(1080f, 2400f)
        val b0 = g.blok(0, kamera = 0f)
        val b1 = g.blok(1, kamera = 0f)
        // 1. blogun alt kenari, 0. blogun ust kenarindan yukarida
        assertTrue("1. blok 0'in ustunde olmali", b1.alt <= b0.ust + 0.01f)
    }

    @Test
    fun `en alt blok taban cizgisinde biter`() {
        val g = SahneGeometri(1080f, 2400f)
        val b0 = g.blok(0, kamera = 0f)
        assertEquals(g.tabanY, b0.alt, 0.01f)
    }

    @Test
    fun `kamera kayinca bloklar asagi kayar`() {
        val g = SahneGeometri(1080f, 2400f)
        val b0k0 = g.blok(5, kamera = 0f)
        val b0k2 = g.blok(5, kamera = 2f)
        assertTrue("kamera artinca blok asagi", b0k2.alt > b0k0.alt)
        assertEquals(2f * g.bh, b0k2.alt - b0k0.alt, 0.01f)
    }

    @Test
    fun `genislik sanal birimden ekrana dogru olceklenir`() {
        val g = SahneGeometri(1080f, 2400f)
        // SANAL_GENISLIK = 1000 birim -> 1080 px
        assertEquals(1080f / 1000f, g.olcekX, 0.0001f)
        assertEquals(540f, g.x(500f), 0.01f)
        assertEquals(1080f, g.gen(1000f), 0.01f)
    }

    @Test
    fun `sifir ekran boyutunda cokme yok`() {
        val g = SahneGeometri(0f, 0f)
        assertTrue(g.bh.isFinite())
        assertTrue(g.olcekX.isFinite())
        val b = g.blok(0, 0f)
        assertTrue(b.alt.isFinite())
    }

    @Test
    fun `yuksek katlarda da tutarli`() {
        val g = SahneGeometri(1080f, 2400f)
        val b100 = g.blok(100, kamera = 95f)
        val b101 = g.blok(101, kamera = 95f)
        assertEquals(b100.ust, b101.alt, 0.01f)
    }

    @Test
    fun `kilavuz cizgisi hedefe tam deger`() {
        val g = SahneGeometri(1080f, 2400f)
        // Gezinen blok kat 3'te olacak; hedef kat 2'nin ust yuzeyi
        val hedef = g.blok(2, kamera = 0f)
        val gezinen = g.blok(3, kamera = 0f)
        // Kilavuz: gezinen blogun alt kenarindan hedefin ust kenarina
        assertEquals(hedef.ust, gezinen.alt, 0.01f)
    }
}
