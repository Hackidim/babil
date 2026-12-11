package com.ysfworks.babil.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.ui.unit.IntOffset

/**
 * Oyun animasyonlari icin ortak yumusatma (easing) ve sureler.
 *
 * Compose'un yerlesik animasyon API'si GSAP/Anime.js'in karsiligidir;
 * burada sadece projeye ozgu egri ve sureler tek yerde toplanir.
 */
object Anim {

    // --- Sureler (ms)
    const val CIKIS_HIZLI = 120
    const val CIKIS_NORMAL = 220
    const val GIRIS_NORMAL = 320
    const val GIRIS_YAVAS = 460
    const val IDDIALI = 620

    // --- Egri
    /** Keskin baslangic, yumusak bitis. Butonlar ve kart girisleri. */
    val Vurgulu: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Yay etkisi: hafif asim. Blok oturma, skor zipla. */
    val Yay: Easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

    /** Sakin, dogal. Menu gecisleri. */
    val Sakin: Easing = FastOutSlowInEasing

    /** Hizli cikis, yavas durus. Rozetler. */
    val Cikis: Easing = LinearOutSlowInEasing

    /** Darbe: hizli vurup geri donme. */
    val Darbe: Easing = CubicBezierEasing(0.5f, 0f, 0.5f, 1f)

    // --- Yardimci degerler
    /** Basili durum kucultmesi. */
    const val BASILI_OLCEK = 0.972f

    /** Ekran disindan giris ofseti (px). */
    val GIRIS_OFSET = IntOffset(0, 80)

    /** Kombo rozetinin nabiz araligi. */
    const val NABIZ_MS = 900
}
