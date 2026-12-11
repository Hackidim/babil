package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.Gokyuzu
import com.ysfworks.babil.ui.cizim.KayanYildiz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GokyuzuTest {

    @Test
    fun `yildiz titreşimi sifir ile bir arasi`() {
        repeat(20) { i ->
            val t = i * 0.37f
            val v = Gokyuzu.titresim(t, 0.5f)
            assertTrue("titresim 0..1 disina cikti: $v", v in 0f..1f)
        }
    }

    @Test
    fun `titresim farkli yildizlarda farkli fazda`() {
        // Tohum farkliysa ayni anda farkli parlaklik -> canli gorunum
        val a = Gokyuzu.titresim(1.0f, 0.1f)
        val b = Gokyuzu.titresim(1.0f, 0.9f)
        assertTrue("farkli tohumlar farkli deger vermeli", a != b)
    }

    @Test
    fun `yildiz alfa bantla degisir`() {
        assertEquals(0f, Gokyuzu.bantAlfa(0), 0.001f)
        assertEquals(0f, Gokyuzu.bantAlfa(9), 0.001f)
        assertTrue("10. katta gorunmeli", Gokyuzu.bantAlfa(10) > 0f)
        assertTrue("ust bantta daha parlak", Gokyuzu.bantAlfa(40) > Gokyuzu.bantAlfa(10))
    }

    @Test
    fun `kayan yildiz belli araliklarla dogar`() {
        // Ayni tohumla ayni zamanlama -> deterministik test
        val ilk = Gokyuzu.kayanYildiz(0f, 1.0f)
        assertNotNull("baslangicta dogmali", ilk)
        // Omru boyunca canli, sonra yok
        assertNotNull("omur icinde canli", Gokyuzu.kayanYildiz(0.8f, 1.0f))
        assertNull("omur bitince olmamali", Gokyuzu.kayanYildiz(1.7f, 1.0f))
        // Bir sonraki dongude yeniden dogar
        assertNotNull("sonraki dongude yeniden", Gokyuzu.kayanYildiz(11.1f, 1.0f))
    }

    @Test
    fun `kayan yildiz omru biter`() {
        val k = Gokyuzu.kayanYildiz(0f, 1.0f)
        assertNotNull(k)
        assertTrue("omur pozitif", k!!.omur > 0f)
        // Omur bittikten sonra null
        assertNull(Gokyuzu.kayanYildiz(k.omur + 0.01f, 1.0f))
    }

    @Test
    fun `kayan yildiz ilerlemesi sifir ile bir arasi`() {
        val k = Gokyuzu.kayanYildiz(0f, 1.0f)!!
        assertEquals(0f, k.ilerleme(0f), 0.001f)
        val yari = k.ilerleme(k.omur / 2f)
        assertTrue("yari yolda 0..1 arasi", yari in 0f..1f)
        assertEquals(1f, k.ilerleme(k.omur), 0.001f)
    }

    @Test
    fun `bulut ofseti sinirli`() {
        val o = Gokyuzu.bulutOfset(1000f, 0.3f, 200f)
        assertTrue("bulut ofseti sonlu", o.isFinite())
        assertTrue("ekran genisligini asmamali", o <= 200f)
    }

    @Test
    fun `cok buyuk zaman degeri cokme yapmaz`() {
        val v = Gokyuzu.titresim(1e9f, 0.5f)
        assertTrue(v.isFinite())
        assertTrue(v in 0f..1f)
    }
}
