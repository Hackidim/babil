package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.DokuzBolme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 9-slice: cerceve gorselini bozmadan esnetme.
 *
 * Cercevenin koseleri sabit kalir, kenarlari tek yonde esner, ortasi
 * iki yonde esner. Bu sayede tek PNG ile her boyutta buton yapilir.
 */
class DokuzBolmeTest {

    @Test
    fun `kenar kalinligi gorsel boyutunu asmaz`() {
        val d = DokuzBolme(kenar = 500, kaynakGen = 400, kaynakYuk = 300)
        assertTrue("kenar yariyi asmamali", d.kenar <= 150)
    }

    @Test
    fun `sifir veya negatif kenar kabul edilmez`() {
        val d = DokuzBolme(kenar = 0, kaynakGen = 400, kaynakYuk = 300)
        assertTrue("kenar en az 1 olmali", d.kenar >= 1)
        val d2 = DokuzBolme(kenar = -10, kaynakGen = 400, kaynakYuk = 300)
        assertTrue(d2.kenar >= 1)
    }

    @Test
    fun `cok kucuk hedefte kenar kuculur`() {
        val d = DokuzBolme(kenar = 60, kaynakGen = 400, kaynakYuk = 300)
        // Hedef 100x80: kenar hedefin yarisini (40) asmamali
        val k = d.etkinKenar(hedefGen = 100f, hedefYuk = 80f)
        assertTrue("kucuk hedefte kenar kuculmeli: $k", k < 60)
        assertTrue("orta bolge icin yer kalmali", k <= 40)
    }

    @Test
    fun `hedef buyukse kenar sabit kalir`() {
        val d = DokuzBolme(kenar = 60, kaynakGen = 400, kaynakYuk = 300)
        val k = d.etkinKenar(hedefGen = 1200f, hedefYuk = 900f)
        assertEquals(60, k)
    }

    @Test
    fun `dokuz bolge dogru uretilir`() {
        val d = DokuzBolme(kenar = 50, kaynakGen = 400, kaynakYuk = 300)
        val bolgeler = d.bolgeler(hedefGen = 1000f, hedefYuk = 600f)
        assertEquals("9 bolge olmali", 9, bolgeler.size)
    }

    @Test
    fun `kose bolgeleri hedefte de kare kalir`() {
        val d = DokuzBolme(kenar = 50, kaynakGen = 400, kaynakYuk = 300)
        val b = d.bolgeler(hedefGen = 1000f, hedefYuk = 600f)
        // Sol ust kose: hedef boyutu kenar x kenar
        val solUst = b.first { it.satir == 0 && it.sutun == 0 }
        assertEquals(50f, solUst.hedefGenislik, 0.01f)
        assertEquals(50f, solUst.hedefYukseklik, 0.01f)
    }

    @Test
    fun `orta bolge esner`() {
        val d = DokuzBolme(kenar = 50, kaynakGen = 400, kaynakYuk = 300)
        val b = d.bolgeler(hedefGen = 1000f, hedefYuk = 600f)
        val orta = b.first { it.satir == 1 && it.sutun == 1 }
        // Orta bolge: hedef - 2*kenar
        assertEquals(900f, orta.hedefGenislik, 0.01f)
        assertEquals(500f, orta.hedefYukseklik, 0.01f)
    }

    @Test
    fun `cok kucuk hedefte cokme yok`() {
        val d = DokuzBolme(kenar = 50, kaynakGen = 400, kaynakYuk = 300)
        val b = d.bolgeler(hedefGen = 10f, hedefYuk = 10f)
        assertEquals(9, b.size)
        // Negatif boyut olmamali
        b.forEach {
            assertTrue("boyut negatif olmamali", it.hedefGenislik >= 0f)
            assertTrue("boyut negatif olmamali", it.hedefYukseklik >= 0f)
        }
    }

    @Test
    fun `kaynak bolgeleri dogru`() {
        val d = DokuzBolme(kenar = 50, kaynakGen = 400, kaynakYuk = 300)
        val b = d.bolgeler(hedefGen = 1000f, hedefYuk = 600f)
        val sagAlt = b.first { it.satir == 2 && it.sutun == 2 }
        assertEquals(350f, sagAlt.kaynakSol, 0.01f)
        assertEquals(250f, sagAlt.kaynakUst, 0.01f)
        assertEquals(50f, sagAlt.kaynakGenislik, 0.01f)
        assertEquals(50f, sagAlt.kaynakYukseklik, 0.01f)
    }

    @Test
    fun `orta bolge konumu kenar kadar`() {
        val d = DokuzBolme(kenar = 50, kaynakGen = 400, kaynakYuk = 300)
        val k = d.etkinKenar(1000f, 600f)
        // Orta bolge kenar kadar icerde baslamali (genisligi kadar degil)
        assertEquals(50f, k.toFloat(), 0.01f)
    }

    @Test
    fun `bolge konumlari toplami hedef boyutu verir`() {
        val d = DokuzBolme(kenar = 40, kaynakGen = 400, kaynakYuk = 300)
        val hedefGen = 1000f
        val k = d.etkinKenar(hedefGen, 600f).toFloat()
        val b = d.bolgeler(hedefGen, 600f)
        val sol = b.first { it.satir == 1 && it.sutun == 0 }
        val orta = b.first { it.satir == 1 && it.sutun == 1 }
        val sag = b.first { it.satir == 1 && it.sutun == 2 }
        // 0..k + k..k+orta + hedef-k..hedef  => toplam hedef
        assertEquals(hedefGen, sol.hedefGenislik + orta.hedefGenislik + sag.hedefGenislik, 0.01f)
        assertEquals(k, sol.hedefGenislik, 0.01f)
        assertEquals(k, sag.hedefGenislik, 0.01f)
    }
}
