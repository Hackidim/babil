package com.ysfworks.babil.ui.cizim

/**
 * Hafif 3D blok geometrisi.
 *
 * Neden "hafif": tam izometrik (yan yuzler) zamanlama oyununda sol/sag
 * sinirlari kaydirir ve "nereye dusecek" belirsizligi yaratir. City Bloxx'in
 * en buyuk sikayeti bu belirsizlikti. Bu yuzden sadece UST yuz ekliyoruz:
 * iniş yuzeyi gorunur olur, on yuzun sol/sag kenari ayni kalir — hizalama
 * oradan okunmaya devam eder.
 */

/** Basit dikdortgen. */
data class Kutu(
    val sol: Float,
    val ust: Float,
    val sag: Float,
    val alt: Float,
) {
    val genislik: Float get() = sag - sol
    val yukseklik: Float get() = alt - ust
}

/** On yuz + ust yuz cifti. */
data class BlokYuzleri(
    val on: Kutu,
    val ust: Kutu,
)

object Derinklik {

    /** Ust yuz derinligi, blok yuksekliginin bu orani. */
    private const val ORAN = 0.10f

    /** Ust yuz derinliginin ust siniri (piksel). */
    const val UST_MAKS = 48f

    /** En az bu kadar derinlik verilir, yoksa ust yuz gorunmez. */
    private const val UST_MIN = 1f

    /** Ust yuz derinligi. Negatif veya sifir yukseklikte UST_MIN. */
    fun ustDerinlik(yukseklik: Float): Float {
        if (!yukseklik.isFinite()) return UST_MIN
        val ham = yukseklik * ORAN
        return ham.coerceIn(UST_MIN, UST_MAKS)
    }

    /** On yuz kutusu. Sol ve sag kenar cagiranin verdigi gibi kalir. */
    fun onYuz(sol: Float, ust: Float, genislik: Float, yukseklik: Float): Kutu =
        Kutu(sol, ust, sol + genislik, ust + yukseklik)

    /** Ust yuz: on yuzun tam uzerinde, ayni genislikte. */
    fun ustYuz(on: Kutu): Kutu {
        val d = ustDerinlik(on.yukseklik)
        return Kutu(on.sol, on.ust - d, on.sag, on.ust)
    }

    /** Alt kenardaki golge seridi. */
    fun golgeSeridi(on: Kutu, oran: Float = 0.14f): Kutu {
        val h = (on.yukseklik * oran).coerceIn(1f, 24f)
        return Kutu(on.sol, on.alt - h, on.sag, on.alt)
    }

    /** Cizime deger mi. */
    fun cizilebilir(genislik: Float, yukseklik: Float): Boolean =
        genislik > 0.5f && yukseklik > 0.5f &&
            genislik.isFinite() && yukseklik.isFinite()

    /** Tum yuzleri tek cagrida uretir. */
    fun yuzler(sol: Float, ust: Float, genislik: Float, yukseklik: Float): BlokYuzleri? {
        if (!cizilebilir(genislik, yukseklik)) return null
        val on = onYuz(sol, ust, genislik, yukseklik)
        return BlokYuzleri(on = on, ust = ustYuz(on))
    }
}
