package com.ysfworks.babil.ui.cizim

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.ysfworks.babil.R

/**
 * Blok yuzey dokulari.
 *
 * AI ile uretilen kil tugla dokulari (768x256 WebP). Bant ilerledikce
 * doku karakteri degisir; altin blok her zaman kendi dokusunu kullanir.
 *
 * Gorsel yoksa null doner — cizim katmani prosedurel doknya duser.
 */
object BlokGorselleri {

    /** Yuzey turleri. */
    enum class Yuzey(val kaynak: Int?) {
        DUZ(R.drawable.blok_duz_tas),
        ASLAN(R.drawable.blok_aslan),
        BUKLE(R.drawable.blok_bukle),
        GUNES(R.drawable.blok_gunes),
        SIRLI(R.drawable.blok_sirli_tugla),
        ZIGGURAT(R.drawable.blok_ziggurat_motif),
        ALTIN(R.drawable.blok_altin_blok),
    }

    /** Banttaki kat icin yuzey secimi. */
    fun yuzey(bant: Int, kat: Int): Yuzey = when (bant) {
        0 -> when (kat % 4) {
            0 -> Yuzey.DUZ
            1 -> Yuzey.BUKLE
            2 -> Yuzey.ASLAN
            else -> Yuzey.ZIGGURAT
        }
        1 -> when (kat % 4) {
            0 -> Yuzey.BUKLE
            1 -> Yuzey.ASLAN
            2 -> Yuzey.DUZ
            else -> Yuzey.GUNES
        }
        2 -> when (kat % 3) {
            0 -> Yuzey.ASLAN
            1 -> Yuzey.SIRLI
            else -> Yuzey.GUNES
        }
        3 -> when (kat % 3) {
            0 -> Yuzey.SIRLI
            1 -> Yuzey.GUNES
            else -> Yuzey.ASLAN
        }
        else -> when (kat % 3) {
            0 -> Yuzey.SIRLI
            1 -> Yuzey.ZIGGURAT
            else -> Yuzey.GUNES
        }
    }
}

/** Blok dokularini bir kez yukler — kare basina decode yok. */
@Composable
fun blokDokulari(): Map<BlokGorselleri.Yuzey, ImageBitmap> {
    val baglam = LocalContext.current
    return remember {
        BlokGorselleri.Yuzey.entries.mapNotNull { yuzey ->
            val kaynak = yuzey.kaynak ?: return@mapNotNull null
            val bmp = runCatching {
                android.graphics.BitmapFactory
                    .decodeResource(baglam.resources, kaynak)
                    ?.asImageBitmap()
            }.getOrNull()
            if (bmp != null) yuzey to bmp else null
        }.toMap()
    }
}
