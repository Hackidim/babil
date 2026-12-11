package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.ParcacikSistemi
import com.ysfworks.babil.ui.cizim.ParcacikTuru
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParcacikTest {

    @Test
    fun `kil efekti istenen sayida parca uretir`() {
        val s = ParcacikSistemi()
        s.kil(100f, 200f, 5)
        assertEquals(5, s.sayi())
    }

    @Test
    fun `parcaciklar omru dolunca silinir`() {
        val s = ParcacikSistemi()
        s.kil(100f, 200f, 5)
        s.guncelle(1.0f)
        assertEquals(0, s.sayi())
    }

    @Test
    fun `parcaciklar asagi duser`() {
        val s = ParcacikSistemi()
        s.kil(100f, 0f, 1)
        val ilkY = s.parcalar[0].y
        s.guncelle(0.1f)
        assertTrue("parcacik asagi dusmeli", s.parcalar[0].y > ilkY)
    }

    @Test
    fun `altin parcacik turu ALTIN olur`() {
        val s = ParcacikSistemi()
        s.altin(0f, 0f, 3)
        assertTrue(s.parcalar.all { it.tur == ParcacikTuru.ALTIN })
    }

    @Test
    fun `temizle hepsini siler`() {
        val s = ParcacikSistemi()
        s.moloz(0f, 0f, 10)
        s.temizle()
        assertEquals(0, s.sayi())
    }

    @Test
    fun `buyuk dt parcacik firlatmasina yol acmaz`() {
        val s = ParcacikSistemi()
        s.kil(100f, 100f, 1)
        s.guncelle(10f)
        assertTrue(s.sayi() <= 1)
        assertTrue(s.parcalar.all { it.y.isFinite() })
    }

    @Test
    fun `adet ust siniri asmaz`() {
        val s = ParcacikSistemi()
        repeat(50) { s.kil(0f, 0f, 20) }
        assertTrue("parcacik sayisi sinirsiz buyumemeli", s.sayi() <= ParcacikSistemi.UST_SINIR)
    }
}
