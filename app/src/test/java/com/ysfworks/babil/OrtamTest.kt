package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.Ortam
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Ortam efektleri: mangal kivilcimi, ates bocegi, isik nefesi.
 *
 * Hepsi kodla uretilir, gorsel gerektirmez. Saf matematik oldugu icin
 * birim testi yazilabilir.
 */
class OrtamTest {

    // --- Isik nefesi ---

    @Test
    fun `isik nefesi sifir ile bir arasi`() {
        repeat(30) { i ->
            val v = Ortam.nefes(i * 0.17f)
            assertTrue("nefes 0..1 disina cikti: $v", v in 0f..1f)
        }
    }

    @Test
    fun `nefes tekduze degil`() {
        // Zamanla degismeli, sabit kalmamali
        val a = Ortam.nefes(0f)
        val b = Ortam.nefes(1.5f)
        assertTrue("nefes zamanla degismeli", a != b)
    }

    @Test
    fun `nefes cok buyuk zamanda cokme yapmaz`() {
        val v = Ortam.nefes(1e9f)
        assertTrue(v.isFinite())
        assertTrue(v in 0f..1f)
    }

    // --- Kivilcim ---

    @Test
    fun `kivilcim yukari cikar`() {
        val k = Ortam.kivilcim(0.5f, 0.3f, 1.0f)
        assertTrue("kivilcim yukari gitmeli (y azalmali)", k.y < 0.5f)
    }

    @Test
    fun `kivilcim yatayda sallanir`() {
        // Ayni yukseklik, farkli zaman -> farkli x (salınım)
        val a = Ortam.kivilcim(0.5f, 0.1f, 0.2f)
        val b = Ortam.kivilcim(0.5f, 0.9f, 0.2f)
        assertTrue("yatay sallanim olmali", a.x != b.x)
    }

    @Test
    fun `kivilcim omru dolunca gorunmez`() {
        val omur = Ortam.KIVILCIM_OMUR
        assertTrue("omur basinda gorunur", Ortam.kivilcimAlfa(0f, omur) > 0f)
        assertEquals(0f, Ortam.kivilcimAlfa(omur, omur), 0.001f)
        assertEquals(0f, Ortam.kivilcimAlfa(omur + 1f, omur), 0.001f)
    }

    @Test
    fun `kivilcim alfasi solarak azalir`() {
        val omur = Ortam.KIVILCIM_OMUR
        val bas = Ortam.kivilcimAlfa(0.05f, omur)
        val orta = Ortam.kivilcimAlfa(omur * 0.5f, omur)
        val son = Ortam.kivilcimAlfa(omur * 0.9f, omur)
        assertTrue("alfa azalmali", bas > orta)
        assertTrue("alfa azalmali", orta > son)
    }

    // --- Ates bocegi ---

    @Test
    fun `ates bocegi sadece gece gorunur`() {
        assertEquals(0f, Ortam.bocekAlfa(0), 0.001f)
        assertEquals(0f, Ortam.bocekAlfa(15), 0.001f)
        assertTrue("gece bantinda gorunmeli", Ortam.bocekAlfa(30) > 0f)
        assertTrue("en gece bantinda daha cok", Ortam.bocekAlfa(45) > Ortam.bocekAlfa(30))
    }

    @Test
    fun `ates bocegi yumusakca parlar`() {
        // Ani yanip sonme yok — sinüs egrisi
        repeat(20) { i ->
            val v = Ortam.bocekParlaklik(i * 0.31f, 0.4f)
            assertTrue("parlaklik 0..1 arasi: $v", v in 0f..1f)
        }
    }

    @Test
    fun `bocek konumu ekran icinde kalir`() {
        repeat(15) { i ->
            val x = Ortam.bocekX(i.toFloat(), 0.6f)
            assertTrue("x 0..1 arasi: $x", x in 0f..1f)
        }
    }

    // --- Toz ---

    @Test
    fun `toz yogunlugu bantla degisir`() {
        // Gunduz az, gece cok
        assertTrue(Ortam.tozYogunlugu(40) > Ortam.tozYogunlugu(0))
    }

    // --- Genel ---

    @Test
    fun `tum degerler sonlu`() {
        assertTrue(Ortam.nefes(0f).isFinite())
        assertTrue(Ortam.kivilcim(0.5f, 0.5f, 0.5f).x.isFinite())
        assertTrue(Ortam.kivilcim(0.5f, 0.5f, 0.5f).y.isFinite())
    }
}
