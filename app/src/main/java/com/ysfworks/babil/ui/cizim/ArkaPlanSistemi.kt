package com.ysfworks.babil.ui.cizim

import kotlin.math.exp
import kotlin.math.floor

/**
 * Canli arka planin saf matematigi.
 *
 * Cizim yapmaz; yalnizca "hangi bant, ne kadar gecis, ne kadar kayma,
 * hangi ortam parcacigi ne siddette" sorularini yanitlar. Boylece birim
 * testi yazilabilir ve cizim katmani degisse bile davranis bozulmaz.
 */
object ArkaPlanSistemi {

    /** Bant sayisi (BantGorselleri.SAYI ile ayni olmali). */
    const val BANT_SAYISI = 5

    /** Bir bant kac kat surer. */
    const val KAT_PER_BANT = 10

    /** Arka plan gorseli cover-fit olceginin kac kati cizilir (kayma payi). */
    const val BUYUTME = 1.15f

    /** Kaymanin doyma sabiti (kat). */
    private const val KAYMA_SABITI = 40f

    // --- Ortam parcacik butcesi (toplam <= 40) ---
    const val ORTAM_TOZ = 12
    const val ORTAM_KUS = 3
    const val ORTAM_BOCEK = 8
    const val ORTAM_YILDIZ = 12
    const val ORTAM_HUZME = 4

    // -----------------------------------------------------------------------
    // Bant gecisi
    // -----------------------------------------------------------------------

    /** Bir kattaki bant gecisi durumu. */
    data class BantGecis(
        /** Alttaki bant (tam opak cizilir). */
        val alt: Int,
        /** Ustteki bant (alfa ile bindirilir). */
        val ust: Int,
        /** Ust bandin opakligi, 0..1. */
        val alfa: Float,
    )

    /** 3t^2 - 2t^3 ; 0..1 arasi yumusak gecis. */
    fun smoothstep(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }

    /**
     * Kule yuksekliginin surekli bant konumu (0..4).
     *
     * 0 = bant 0, 1 = bant 1, 2.5 = bant 2 ile 3'un ortasi.
     */
    fun bantPozisyonu(kat: Int): Float =
        (kat.coerceAtLeast(0).toFloat() / KAT_PER_BANT)
            .coerceIn(0f, (BANT_SAYISI - 1).toFloat())

    /** Kattaki bant gecisi. Sert atlama yok, surekli crossfade. */
    fun bantGecis(kat: Int): BantGecis {
        val pozisyon = bantPozisyonu(kat)
        val alt = floor(pozisyon).toInt().coerceIn(0, BANT_SAYISI - 1)
        val ust = (alt + 1).coerceAtMost(BANT_SAYISI - 1)
        // Son bantta ust == alt; gecis yok.
        val alfa = if (ust == alt) 0f else smoothstep(pozisyon - alt)
        return BantGecis(alt = alt, ust = ust, alfa = alfa)
    }

    // -----------------------------------------------------------------------
    // Kayma (parallax)
    // -----------------------------------------------------------------------

    /**
     * Kayma orani, 0..1. Ustel doyar: 1 - exp(-kat/40).
     *
     * Boylece 100. katta bile 0.92'yi gecer, 1'e hic ulasmaz; tasma olmaz.
     */
    fun kaymaOrani(kat: Float): Float {
        if (!kat.isFinite() || kat <= 0f) return 0f
        val o = 1f - exp(-kat / KAYMA_SABITI)
        return if (o.isFinite()) o.coerceIn(0f, 1f) else 1f
    }

    /** Kayma miktari (piksel). [maksKayma] tasma payini asmaz. */
    fun kaymaMiktari(kat: Float, maksKayma: Float): Float {
        if (maksKayma <= 0f || !maksKayma.isFinite()) return 0f
        return (kaymaOrani(kat) * maksKayma).coerceIn(0f, maksKayma)
    }

    /**
     * Gorselin ekrandan tasan dikey payi (piksel).
     *
     * Ortalanmis cover-fit cizimde her iki yanda bu kadar pay kalir; kayma
     * en fazla bu deger kadar olabilir, yoksa kenarda bosluk gorunur.
     */
    fun tasmaPayi(ekranYuk: Float, gorselYuk: Float, olcek: Float): Float {
        if (ekranYuk <= 0f || gorselYuk <= 0f || olcek <= 0f) return 0f
        val cizilen = gorselYuk * olcek
        val fark = cizilen - ekranYuk
        if (fark <= 0f || !fark.isFinite()) return 0f
        return fark / 2f
    }

    // -----------------------------------------------------------------------
    // Ortam parcacik siddetleri (bant pozisyonuna gore sifir ile bir arasi)
    // -----------------------------------------------------------------------

    /**
     * [baslangic] ile [bitis] arasinda yumusak gecis.
     * baslangic'tan once 1, bitis'ten sonra 0.
     */
    private fun azalan(p: Float, baslangic: Float, bitis: Float): Float =
        1f - smoothstep((p - baslangic) / (bitis - baslangic))

    private fun artan(p: Float, baslangic: Float, bitis: Float): Float =
        smoothstep((p - baslangic) / (bitis - baslangic))

    /** Toz: gunduz bantlarinda, 2.5'te biter. */
    fun tozAlfa(pozisyon: Float): Float = azalan(pozisyon, 1.5f, 2.6f).coerceIn(0f, 1f)

    /** Kuslar: yalnizca erken bantlar. */
    fun kusAlfa(pozisyon: Float): Float = azalan(pozisyon, 1.2f, 2.2f).coerceIn(0f, 1f)

    /** Ates bocegi: 2.0'da baslar, 3.2'de tam. */
    fun bocekAlfa(pozisyon: Float): Float = artan(pozisyon, 2.0f, 3.2f).coerceIn(0f, 1f)

    /** Yildiz pariltisi: 2.2'de baslar, 3.4'te tam. */
    fun yildizAlfa(pozisyon: Float): Float = artan(pozisyon, 2.2f, 3.4f).coerceIn(0f, 1f)

    /** Isik huzmesi: gunduz bantlarinda, 2.4'te biter. */
    fun huzmeAlfa(pozisyon: Float): Float = azalan(pozisyon, 1.4f, 2.4f).coerceIn(0f, 1f)
}
