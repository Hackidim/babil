package com.ysfworks.babil

import com.ysfworks.babil.ui.theme.ZamanAdimi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Delta time hesabi.
 *
 * Animasyon dongusunun kalbi: iki kare arasindaki sureyi saniyeye cevirir
 * ve sinirlar. Yanlis hesap -> animasyon sicrar veya donar.
 */
class ZamanAdimiTest {

    @Test
    fun `ilk karede sifir doner`() {
        // onceki = 0 -> henuz kare gecmemis
        assertEquals(0f, ZamanAdimi.hesapla(1_000_000_000L, 0L), 0.0001f)
    }

    @Test
    fun `normal kare suresi dogru hesaplanir`() {
        // 16.67 ms = 60 FPS
        val dt = ZamanAdimi.hesapla(1_016_666_667L, 1_000_000_000L)
        assertEquals(0.0166667f, dt, 0.0001f)
    }

    @Test
    fun `yuz ms dogru hesaplanir`() {
        val dt = ZamanAdimi.hesapla(1_100_000_000L, 1_000_000_000L)
        assertEquals(0.05f, dt, 0.0001f) // 0.1 -> kirpilmis 0.05
    }

    @Test
    fun `buyuk bosluk kirpilir - arka plandan donus`() {
        // Uygulama 10 saniye arka planda kaldi; animasyon sicramamali
        val dt = ZamanAdimi.hesapla(11_000_000_000L, 1_000_000_000L)
        assertEquals(ZamanAdimi.MAKS, dt, 0.0001f)
        assertTrue("kirpilmis deger kucuk olmali", dt <= 0.05f)
    }

    @Test
    fun `negatif zaman farki sifir doner`() {
        // Bozuk saat / geri sayim: cokme yok, ilerleme yok
        assertEquals(0f, ZamanAdimi.hesapla(999_000_000L, 1_000_000_000L), 0.0001f)
    }

    @Test
    fun `ayni zaman sifir doner`() {
        assertEquals(0f, ZamanAdimi.hesapla(1_000_000_000L, 1_000_000_000L), 0.0001f)
    }

    @Test
    fun `negatif onceki deger sifir doner`() {
        assertEquals(0f, ZamanAdimi.hesapla(1_000_000_000L, -5L), 0.0001f)
    }

    @Test
    fun `sonuc her zaman sonlu ve pozitif`() {
        val ornekler = listOf(
            0L to 0L,
            1L to 0L,
            Long.MAX_VALUE to 1L,
            1_000L to 999L,
            -1L to -2L,
        )
        for ((simdi, onceki) in ornekler) {
            val dt = ZamanAdimi.hesapla(simdi, onceki)
            assertTrue("sonlu olmali: $dt", dt.isFinite())
            assertTrue("negatif olmamali: $dt", dt >= 0f)
            assertTrue("ust siniri asmamali: $dt", dt <= ZamanAdimi.MAKS)
        }
    }
}
