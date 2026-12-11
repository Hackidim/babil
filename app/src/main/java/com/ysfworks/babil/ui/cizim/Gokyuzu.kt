package com.ysfworks.babil.ui.cizim

import kotlin.math.sin

/**
 * Kayan yildiz: belirli bir anda dogar, omru boyunca ekrani capraz gecer.
 *
 * @param dogumZamani dogdugu an (saniye)
 * @param omur kac saniye yasar
 * @param egim dikey egim (0 = yatay)
 */
data class KayanYildiz(
    val dogumZamani: Float,
    val omur: Float,
    val egim: Float,
) {
    /** 0..1 arasi ilerleme. */
    fun ilerleme(zaman: Float): Float {
        if (omur <= 0f) return 1f
        return ((zaman - dogumZamani) / omur).coerceIn(0f, 1f)
    }

    fun canliMi(zaman: Float): Boolean =
        zaman >= dogumZamani && zaman < dogumZamani + omur
}

/**
 * Gokyuzu animasyonunun saf matematigi.
 *
 * Cizim yapmaz, sadece "ne zaman ne gorunur" sorusunu yanitlar. Bu sayede
 * birim testi yazilabilir ve cizim katmani degisse bile mantik bozulmaz.
 */
object Gokyuzu {

    /** Yildiz titresim periyodu (saniye). */
    private const val TITRESIM_PERIYOT = 2.6f

    /** Titresim genligi (alfa ± bu kadar). */
    private const val TITRESIM_GENLIK = 0.22f

    /** Kac saniyede bir kayan yildiz dogar. */
    private const val KAYAN_ARALIK = 11f

    /**
     * Bir yildizin parlaklik carpani (0..1).
     *
     * [tohum] yildizin kimligi — farkli tohumlar farkli fazda titrer,
     * boylece hepsi ayni anda parlayip sonmez.
     */
    fun titresim(zaman: Float, tohum: Float): Float {
        if (!zaman.isFinite()) return 0.5f
        val faz = tohum * 6.2831853f
        val s = sin(zaman * 6.2831853f / TITRESIM_PERIYOT + faz)
        return (0.5f + s * TITRESIM_GENLIK).coerceIn(0f, 1f)
    }

    /** Yildizlarin bant bazli gorunurlugu. 10. kattan sonra baslar. */
    fun bantAlfa(kat: Int): Float = when {
        kat < 10 -> 0f
        kat < 20 -> 0.30f
        kat < 30 -> 0.60f
        kat < 40 -> 0.85f
        else -> 1f
    }

    /**
     * Verilen anda canli bir kayan yildiz var mi.
     *
     * Dogum zamanlari [KAYAN_ARALIK] aralikli; ayni [tohum] ile
     * deterministik davranir, boylece test edilebilir.
     */
    fun kayanYildiz(zaman: Float, tohum: Float): KayanYildiz? {
        if (!zaman.isFinite() || zaman < 0f) return null
        val dongu = (zaman / KAYAN_ARALIK).toInt()
        // Dogum her dongunun tam basinda — tohum sadece egimi belirler.
        val dogum = dongu * KAYAN_ARALIK
        val egim = if ((dongu + (tohum * 10).toInt()) % 2 == 0) 0.35f else -0.28f
        val k = KayanYildiz(dogumZamani = dogum, omur = 1.6f, egim = egim)
        return if (k.canliMi(zaman)) k else null
    }

    /**
     * Bulut katmaninin yatay ofseti.
     *
     * [hiz] birim/saniye, [genislik] ekran genisligi. Sonsuz sarma.
     */
    fun bulutOfset(zaman: Float, hiz: Float, genislik: Float): Float {
        if (!zaman.isFinite() || genislik <= 0f) return 0f
        val ham = zaman * hiz
        if (!ham.isFinite()) return 0f
        val kalan = ham % genislik
        return if (kalan < 0f) kalan + genislik else kalan
    }
}
