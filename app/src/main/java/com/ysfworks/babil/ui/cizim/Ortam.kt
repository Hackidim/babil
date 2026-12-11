package com.ysfworks.babil.ui.cizim

import kotlin.math.sin

/** Kivilcimin konumu (0..1 normalize ekran uzayinda). */
data class Nokta(val x: Float, val y: Float)

/**
 * Ortam efektlerinin saf matematigi.
 *
 * Hepsi kodla uretilir — gorsel dosya gerektirmez. Cizim katmani bu
 * degerleri okur; mantik burada test edilir.
 */
object Ortam {

    /** Kivilcim kac saniye yasar. */
    const val KIVILCIM_OMUR = 1.8f

    /** Isik nefesi periyodu (saniye) — yavas, sakin. */
    private const val NEFES_PERIYOT = 4.2f

    /** Ates bocegi parlaklik periyodu. */
    private const val BOCEK_PERIYOT = 3.1f

    /** Kivilcimin yukselme hizi (normalize y / saniye). */
    private const val KIVILCIM_HIZ = 0.42f

    /** Kivilcimin yatay sallanim genligi. */
    private const val KIVILCIM_SALLANIM = 0.012f

    // -----------------------------------------------------------------------
    // Isik nefesi
    // -----------------------------------------------------------------------

    /**
     * Ufuk isiginin nefes alma degeri (0..1).
     * 0.5 merkez, sinüsle 0.28..0.72 arasinda salinir.
     */
    fun nefes(zaman: Float): Float {
        if (!zaman.isFinite()) return 0.5f
        val s = sin(zaman * 6.2831853f / NEFES_PERIYOT)
        return (0.5f + s * 0.22f).coerceIn(0f, 1f)
    }

    // -----------------------------------------------------------------------
    // Mangal kivilcimi
    // -----------------------------------------------------------------------

    /**
     * Kivilcimin konumu. [dogumY] mangalin ekrandaki y'si (0..1),
     * [yas] kivilcimin yasi (saniye), [tohum] yatay sallanim fazi.
     */
    fun kivilcim(dogumY: Float, yas: Float, tohum: Float): Nokta {
        if (!dogumY.isFinite() || !yas.isFinite()) return Nokta(0.5f, 0.5f)
        val y = dogumY - yas * KIVILCIM_HIZ
        val x = 0.5f + sin(yas * 5.5f + tohum * 6.2831853f) * KIVILCIM_SALLANIM
        return Nokta(x.coerceIn(0f, 1f), y.coerceIn(-0.1f, 1.1f))
    }

    /** Kivilcimin yasi ve omrunden opakligi. */
    fun kivilcimAlfa(yas: Float, omur: Float = KIVILCIM_OMUR): Float {
        if (omur <= 0f || !yas.isFinite()) return 0f
        if (yas < 0f || yas >= omur) return 0f
        // Baslangicta hizli parlar, sonra solar
        val t = yas / omur
        return ((1f - t) * (1f - t)).coerceIn(0f, 1f)
    }

    // -----------------------------------------------------------------------
    // Ates bocegi
    // -----------------------------------------------------------------------

    /** Ates bocekleri yalnizca gece bantlarinda (20. kattan sonra). */
    fun bocekAlfa(kat: Int): Float = when {
        kat < 20 -> 0f
        kat < 30 -> 0.35f
        kat < 40 -> 0.70f
        else -> 1f
    }

    /** Bocegin yumusak parlamasi (0..1) — ani yanip sonme yok. */
    fun bocekParlaklik(zaman: Float, tohum: Float): Float {
        if (!zaman.isFinite()) return 0.5f
        val s = sin(zaman * 6.2831853f / BOCEK_PERIYOT + tohum * 6.2831853f)
        return (0.35f + s * 0.30f).coerceIn(0f, 1f)
    }

    /** Bocegin yatay konumu (0..1) — yavas salinim. */
    fun bocekX(zaman: Float, tohum: Float): Float {
        if (!zaman.isFinite()) return 0.5f
        val s = sin(zaman * 0.42f + tohum * 6.2831853f)
        return (0.5f + s * 0.42f).coerceIn(0f, 1f)
    }

    // -----------------------------------------------------------------------
    // Toz
    // -----------------------------------------------------------------------

    /** Ucusacak toz parcacigi sayisi — gunduz az, gece cok. */
    fun tozYogunlugu(kat: Int): Int = when {
        kat < 10 -> 12
        kat < 20 -> 20
        kat < 30 -> 30
        kat < 40 -> 38
        else -> 44
    }
}
