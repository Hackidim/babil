package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.ArkaPlanSistemi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.exp

/**
 * Arka plan sisteminin saf matematigi.
 *
 * Kurallar:
 *  - 5 bant, her bant 10 kat
 *  - bant gecisi SUREKLI (sert atlama yok)
 *  - kayma ustel doyar, tasma sinirini asmaz
 */
class ArkaPlanSistemiTest {

    // ---------------------------------------------------------------- bant gecisi

    @Test
    fun `kat 0 birinci bantta, gecis yok`() {
        val g = ArkaPlanSistemi.bantGecis(0)
        assertEquals(0, g.alt)
        assertEquals(1, g.ust)
        assertEquals(0f, g.alfa, 0.0001f)
    }

    @Test
    fun `kat 9 birinci bantta ama gecis neredeyse tamam`() {
        val g = ArkaPlanSistemi.bantGecis(9)
        assertEquals(0, g.alt)
        assertEquals(1, g.ust)
        // smoothstep(0.9) = 0.9^2 * (3 - 2*0.9) = 0.81 * 1.2 = 0.972
        assertEquals(0.972f, g.alfa, 0.001f)
    }

    @Test
    fun `kat 10 ikinci banda tam gecer`() {
        val g = ArkaPlanSistemi.bantGecis(10)
        assertEquals(1, g.alt)
        assertEquals(2, g.ust)
        assertEquals(0f, g.alfa, 0.0001f)
    }

    @Test
    fun `kat 15 iki bant arasinda yari yariya`() {
        val g = ArkaPlanSistemi.bantGecis(15)
        assertEquals(1, g.alt)
        assertEquals(2, g.ust)
        assertEquals(0.5f, g.alfa, 0.001f)
    }

    @Test
    fun `kat 39 ucuncu bantta gecis tamam`() {
        val g = ArkaPlanSistemi.bantGecis(39)
        assertEquals(3, g.alt)
        assertEquals(4, g.ust)
        assertEquals(0.972f, g.alfa, 0.001f)
    }

    @Test
    fun `kat 40 son bantta, sonraki bant yok`() {
        val g = ArkaPlanSistemi.bantGecis(40)
        assertEquals(4, g.alt)
        assertEquals(4, g.ust)
        assertEquals(0f, g.alfa, 0.0001f)
    }

    @Test
    fun `kat 100 son bantta kalir`() {
        val g = ArkaPlanSistemi.bantGecis(100)
        assertEquals(4, g.alt)
        assertEquals(4, g.ust)
        assertEquals(0f, g.alfa, 0.0001f)
    }

    @Test
    fun `negatif kat cokme yapmaz`() {
        val g = ArkaPlanSistemi.bantGecis(-50)
        assertEquals(0, g.alt)
        assertTrue("alfa 0..1 arasi", g.alfa in 0f..1f)
    }

    @Test
    fun `gecis alfa her zaman sifir ile bir arasi`() {
        for (kat in -20..200) {
            val g = ArkaPlanSistemi.bantGecis(kat)
            assertTrue("alfa sinir disi: kat=$kat alfa=${g.alfa}", g.alfa in 0f..1f)
            assertTrue("alt>=0", g.alt >= 0)
            assertTrue("ust < SAYI", g.ust < ArkaPlanSistemi.BANT_SAYISI)
            assertTrue("alt <= ust", g.alt <= g.ust)
        }
    }

    // ---------------------------------------------------------------- smoothstep

    @Test
    fun `smoothstep sinirlari`() {
        assertEquals(0f, ArkaPlanSistemi.smoothstep(0f), 0.0001f)
        assertEquals(1f, ArkaPlanSistemi.smoothstep(1f), 0.0001f)
        assertEquals(0.5f, ArkaPlanSistemi.smoothstep(0.5f), 0.0001f)
    }

    @Test
    fun `smoothstep disari tasan girdiyi kirpar`() {
        assertEquals(0f, ArkaPlanSistemi.smoothstep(-5f), 0.0001f)
        assertEquals(1f, ArkaPlanSistemi.smoothstep(9f), 0.0001f)
    }

    // ---------------------------------------------------------------- kayma

    @Test
    fun `kayma kat sifirda sifir`() {
        assertEquals(0f, ArkaPlanSistemi.kaymaOrani(0f), 0.0001f)
    }

    @Test
    fun `kayma ustel doyar`() {
        // 1 - exp(-kat/40)
        assertEquals(0.6321f, ArkaPlanSistemi.kaymaOrani(40f), 0.001f)
        assertEquals(0.9179f, ArkaPlanSistemi.kaymaOrani(100f), 0.001f)
        // Cok buyuk katta 1'e yaklasir ama tasmaz (float'ta 1.0 olabilir)
        assertTrue("1'e yaklasmali", ArkaPlanSistemi.kaymaOrani(1000f) > 0.99f)
    }

    @Test
    fun `kayma orani hicbir zaman biri asmaz`() {
        for (kat in listOf(0f, 1f, 10f, 40f, 100f, 500f, 10000f)) {
            val o = ArkaPlanSistemi.kaymaOrani(kat)
            assertTrue("oran 0..1 disi: $o", o in 0f..1f)
            assertTrue("sinirli", o < 1.0001f)
        }
    }

    @Test
    fun `kayma miktari maksimumu asmaz`() {
        val maks = 180f
        for (kat in listOf(0f, 5f, 40f, 100f, 9999f)) {
            val m = ArkaPlanSistemi.kaymaMiktari(kat, maks)
            assertTrue("maks asildi: kat=$kat m=$m", m <= maks + 0.01f)
            assertTrue("negatif", m >= 0f)
        }
        assertEquals(maks, ArkaPlanSistemi.kaymaMiktari(9999f, maks), 0.01f)
    }

    @Test
    fun `negatif kat kayma yapmaz`() {
        assertEquals(0f, ArkaPlanSistemi.kaymaOrani(-10f), 0.0001f)
        assertEquals(0f, ArkaPlanSistemi.kaymaMiktari(-10f, 180f), 0.0001f)
    }

    // ---------------------------------------------------------------- tasma siniri

    @Test
    fun `buyutme tasma payini dogru hesaplar`() {
        // Ekran 1080x2400, gorsel 1080x2400, olcek 1.15
        // => gorsel 1242x2760, dikey tasma = (2760-2400)/2 = 180
        val t = ArkaPlanSistemi.tasmaPayi(
            ekranYuk = 2400f, gorselYuk = 2400f, olcek = 1.15f
        )
        assertEquals(180f, t, 0.01f)
    }

    @Test
    fun `olcek birden kucukse tasma sifir`() {
        val t = ArkaPlanSistemi.tasmaPayi(2400f, 2400f, 1.0f)
        assertEquals(0f, t, 0.01f)
    }

    @Test
    fun `tasma payi negatif olmaz`() {
        val t = ArkaPlanSistemi.tasmaPayi(2400f, 2000f, 0.5f)
        assertEquals(0f, t, 0.01f)
    }

    // ---------------------------------------------------------------- ortam parcalari

    @Test
    fun `toplam ortam parcacigi kirki asmaz`() {
        val toplam = ArkaPlanSistemi.ORTAM_TOZ +
            ArkaPlanSistemi.ORTAM_KUS +
            ArkaPlanSistemi.ORTAM_BOCEK +
            ArkaPlanSistemi.ORTAM_YILDIZ +
            ArkaPlanSistemi.ORTAM_HUZME
        assertTrue("parcacik butcesi asildi: $toplam", toplam <= 40)
    }

    @Test
    fun `toz gunduzde var gecede yok`() {
        assertTrue("bant 0", ArkaPlanSistemi.tozAlfa(0f) > 0.8f)
        assertEquals("bant 4", 0f, ArkaPlanSistemi.tozAlfa(4f), 0.001f)
    }

    @Test
    fun `ates bocegi gecede var gunduzde yok`() {
        assertEquals("bant 0", 0f, ArkaPlanSistemi.bocekAlfa(0f), 0.001f)
        assertTrue("bant 4", ArkaPlanSistemi.bocekAlfa(4f) > 0.8f)
    }

    @Test
    fun `yildiz gecede var gunduzde yok`() {
        assertEquals("bant 0", 0f, ArkaPlanSistemi.yildizAlfa(0f), 0.001f)
        assertTrue("bant 4", ArkaPlanSistemi.yildizAlfa(4f) > 0.8f)
    }

    @Test
    fun `kus gunduzde var gecede yok`() {
        assertTrue("bant 0", ArkaPlanSistemi.kusAlfa(0f) > 0.8f)
        assertEquals("bant 4", 0f, ArkaPlanSistemi.kusAlfa(4f), 0.001f)
    }

    @Test
    fun `isik huzmesi gunduzde var gecede yok`() {
        assertTrue("bant 0", ArkaPlanSistemi.huzmeAlfa(0f) > 0.5f)
        assertEquals("bant 4", 0f, ArkaPlanSistemi.huzmeAlfa(4f), 0.001f)
    }

    @Test
    fun `tum ortam alfalari sifir ile bir arasi`() {
        var p = 0f
        while (p <= 4f) {
            for (f in listOf(
                ArkaPlanSistemi::tozAlfa,
                ArkaPlanSistemi::kusAlfa,
                ArkaPlanSistemi::bocekAlfa,
                ArkaPlanSistemi::yildizAlfa,
                ArkaPlanSistemi::huzmeAlfa,
            )) {
                val a = f(p)
                assertTrue("alfa sinir disi: p=$p a=$a", a in 0f..1f)
            }
            p += 0.1f
        }
    }

    @Test
    fun `bant pozisyonu dogru`() {
        assertEquals(0f, ArkaPlanSistemi.bantPozisyonu(0), 0.0001f)
        assertEquals(1.5f, ArkaPlanSistemi.bantPozisyonu(15), 0.0001f)
        assertEquals(4f, ArkaPlanSistemi.bantPozisyonu(40), 0.0001f)
        assertEquals(4f, ArkaPlanSistemi.bantPozisyonu(500), 0.0001f)
        assertEquals(0f, ArkaPlanSistemi.bantPozisyonu(-5), 0.0001f)
    }
}
