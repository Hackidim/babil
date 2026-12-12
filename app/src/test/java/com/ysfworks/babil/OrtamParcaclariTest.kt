package com.ysfworks.babil

import com.ysfworks.babil.ui.cizim.ArkaPlanSistemi
import com.ysfworks.babil.ui.cizim.OrtamParcaclari
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Ortam parcaciklari: butce, determinizm, sinirlar.
 */
class OrtamParcaclariTest {

    @Test
    fun `parcacik butcesi kirki asmaz`() {
        val o = OrtamParcaclari()
        assertTrue("toplam ${o.toplam}", o.toplam <= 40)
    }

    @Test
    fun `ayni tohum ayni baslangic dagilimini verir`() {
        val a = OrtamParcaclari(42)
        val b = OrtamParcaclari(42)
        for (i in 0 until 5) {
            val (ax, ay) = a.tozKonumu(i, 1.5f)
            val (bx, by) = b.tozKonumu(i, 1.5f)
            assertEquals("toz x[$i]", ax, bx, 0.00001f)
            assertEquals("toz y[$i]", ay, by, 0.00001f)
        }
    }

    @Test
    fun `farkli tohum farkli dagilim verir`() {
        val a = OrtamParcaclari(1)
        val b = OrtamParcaclari(999)
        var fark = 0
        for (i in 0 until 5) {
            val (ax, _) = a.tozKonumu(i, 0f)
            val (bx, _) = b.tozKonumu(i, 0f)
            if (kotlin.math.abs(ax - bx) > 0.001f) fark++
        }
        assertTrue("en az bir parca farkli olmali", fark > 0)
    }

    @Test
    fun `toz konumu her zaman sifir ile bir arasi`() {
        val o = OrtamParcaclari()
        var t = 0f
        while (t < 120f) {
            for (i in 0 until ArkaPlanSistemi.ORTAM_TOZ) {
                val (x, y) = o.tozKonumu(i, t)
                // x hafif salinimla 0..1 disina cikabilir, kucuk pay birakilir
                assertTrue("toz x[$i] t=$t -> $x", x > -0.1f && x < 1.1f)
                assertTrue("toz y[$i] t=$t -> $y", y in 0f..1f)
            }
            t += 3.7f
        }
    }

    @Test
    fun `toz zamanla yukari suzulur`() {
        val o = OrtamParcaclari()
        // Ayni parçacik: y zamanla azalir (yukari), sarma olmadan once
        val (_, y0) = o.tozKonumu(0, 0f)
        val (_, y1) = o.tozKonumu(0, 20f)
        // 20 sn'de 0.15 birim yukari (0.0075/sn)
        val beklenen = y0 - 0.15f
        if (beklenen >= 0f) {
            assertEquals(beklenen, y1, 0.01f)
        } else {
            assertTrue("sarma calismali", y1 >= 0f)
        }
    }

    @Test
    fun `bocek parlakligi sifir ile bir arasi`() {
        val o = OrtamParcaclari()
        var t = 0f
        while (t < 30f) {
            for (i in 0 until ArkaPlanSistemi.ORTAM_BOCEK) {
                val p = o.bocekParlakligi(i, t)
                assertTrue("parlaklik a[$i] t=$t -> $p", p in 0f..1f)
            }
            t += 0.37f
        }
    }

    @Test
    fun `cok buyuk zaman cokme yapmaz`() {
        val o = OrtamParcaclari()
        val (x, y) = o.tozKonumu(0, 1_000_000f)
        assertTrue(x.isFinite())
        assertTrue(y.isFinite())
        assertTrue(y in 0f..1f)
    }
}
