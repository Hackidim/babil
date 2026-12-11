package com.ysfworks.babil.ui.cizim

import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Sanal piksel izgarasi.
 *
 * Blok genisligi her vurusta float olarak degisir. Sabit cozunurluklu bir
 * sprite'i bu genisliklere olceklersek her blokta piksel boyutu farkli olur
 * ("dev piksel" sorunu). Bunun yerine cizim koordinatlari izgaraya
 * oturtulur: blok daraldikca piksel boyutu ayni kalir, sadece piksel sayisi
 * azalir — gercek piksel sanatin davranisi budur.
 */
object Izgara {

    /**
     * Koordinati asagi dogru en yakin piksel sinirina ceker.
     * [piksel] sifir veya negatifse deger oldugu gibi doner.
     */
    fun otur(deger: Float, piksel: Float): Float {
        if (piksel <= 0f || !deger.isFinite()) return deger
        return floor(deger / piksel) * piksel
    }

    /**
     * Genisligi en yakin piksel katina oturtur, en az bir piksel birakir.
     * Blok pikselden dar kalsa bile gorunur kalir.
     */
    fun oturGenislik(genislik: Float, piksel: Float): Float {
        if (piksel <= 0f) return genislik.coerceAtLeast(1f)
        if (!genislik.isFinite()) return piksel
        val adet = (genislik / piksel).roundToInt().coerceAtLeast(1)
        return adet * piksel
    }

    /** Verilen genislikte kac piksel sigar. */
    fun pikselSayisi(genislik: Float, piksel: Float): Int {
        if (piksel <= 0f || !genislik.isFinite()) return 0
        return (genislik / piksel).toInt().coerceAtLeast(0)
    }
}
