package com.ysfworks.babil.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp

/**
 * Drawable gorsellerini Compose'a yukler.
 *
 * Her kaynak icin bir kez decode edilir (`remember`), kare basina degil.
 */
@Composable
fun gorselYukle(kaynak: Int): ImageBitmap? {
    val baglam = LocalContext.current
    return remember(kaynak) {
        runCatching {
            android.graphics.BitmapFactory
                .decodeResource(baglam.resources, kaynak)
                ?.asImageBitmap()
        }.getOrNull()
    }
}

/** Tam kaplayan arka plan gorseli. Cagiran Box icinde kullanilir. */
@Composable
fun BoxScope.ArkaPlanGorsel(kaynak: Int, karartma: Float = 0.45f) {
    val gorsel = gorselYukle(kaynak) ?: return
    Box(Modifier.matchParentSize()) {
        Image(
            bitmap = gorsel,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            filterQuality = FilterQuality.Low,
        )
        if (karartma > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = karartma))
            )
        }
    }
}

/** Kose susu (sarmasik vb.). */
@Composable
fun KoseSusu(
    kaynak: Int,
    genislik: Dp,
    modifier: Modifier = Modifier,
) {
    val gorsel = gorselYukle(kaynak) ?: return
    Image(
        bitmap = gorsel,
        contentDescription = null,
        modifier = modifier.size(genislik),
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.Medium,
    )
}

/** Doku kaplamasi (panel ic dolgusu icin). Box icinde kullanilir. */
@Composable
fun BoxScope.DokuKaplama(
    kaynak: Int,
    alfa: Float = 1f,
    icerik: @Composable BoxScope.() -> Unit = {},
) {
    val gorsel = gorselYukle(kaynak)
    Box(Modifier.matchParentSize()) {
        if (gorsel != null) {
            Image(
                bitmap = gorsel,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = alfa,
                filterQuality = FilterQuality.Low,
            )
        }
        icerik()
    }
}
