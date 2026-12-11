package com.ysfworks.babil.ui.cizim

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.ysfworks.babil.R

/**
 * Bant arka planlari.
 *
 * Gorseller AI ile uretilip araclar/varlik-isle.py ile islenir
 * (1080x2400 WebP). Bir bant icin gorsel yoksa null doner ve cizim
 * katmani prosedurel gradyana duser — yani oyun gorselsiz de calisir.
 */
object BantGorselleri {

    /** Kac bant var. */
    const val SAYI = 5

    /**
     * Bant gorselinin kaynak kimligi. Uretilmemisse null.
     *
     * Yeni gorsel eklerken: magaza/gelen/arkaplan/ altina koy, isle,
     * sonra buradaki diziye ekle.
     */
    val kaynaklar: List<Int?> = listOf(
        R.drawable.arkaplan_bant0,   // 0-9   col / gunduz
        null,                        // 10-19 alacakaranlik
        null,                        // 20-29 gun batimi
        null,                        // 30-39 gece
        null,                        // 40+   yildizli
    )

    /** Bu bant icin cizilecek bir gorsel var mi. */
    fun varMi(bantIndex: Int): Boolean {
        val i = bantIndex.coerceIn(0, SAYI - 1)
        return kaynaklar[i] != null
    }
}

/** Bant gorselini yukler. Gorsel yoksa null. */
@Composable
fun bantGorseli(bantIndex: Int): ImageBitmap? {
    val i = bantIndex.coerceIn(0, BantGorselleri.SAYI - 1)
    val kaynak = BantGorselleri.kaynaklar[i] ?: return null
    val baglam = LocalContext.current

    return remember(kaynak) {
        runCatching {
            android.graphics.BitmapFactory
                .decodeResource(baglam.resources, kaynak)
                ?.asImageBitmap()
        }.getOrNull()
    }
}
