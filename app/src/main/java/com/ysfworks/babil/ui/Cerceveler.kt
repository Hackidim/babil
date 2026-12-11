package com.ysfworks.babil.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.R
import com.ysfworks.babil.ui.cizim.DokuzBolme
import com.ysfworks.babil.ui.theme.Fontlar

/**
 * 9-slice cerceve gorselleri.
 *
 * AI ile uretilen altin cerceveler. Tek PNG ile her boyutta buton/panel
 * yapilir; koseler sabit kalir, kenarlar esner.
 */
object Cerceveler {

    /** Buton stilleri — hangi gorsel, hangi kenar kalinligi. */
    enum class Stil(
        val kaynak: Int,
        val kenar: Int,
        val kaynakGen: Int,
        val kaynakYuk: Int,
    ) {
        /** Birincil: mavi kakmali, zarif. */
        BIRINCIL(R.drawable.cerceve_buton_4, 14, 900, 337),

        /** Ikincil: sade altin, yuvarlak. */
        IKINCIL(R.drawable.cerceve_buton_1, 19, 900, 300),

        /** Menu: ince, sade. */
        MENU(R.drawable.cerceve_buton_6, 27, 900, 337),

        /** Tehlike / dikkat. */
        TEHLIKE(R.drawable.cerceve_buton_2, 63, 900, 337),
    }

    /** Buyuk panel cercevesi. */
    val PANEL = Panel(Kaynak = R.drawable.cerceve_panel, Kenar = 31, Gen = 720, Yuk = 720)

    /** Kucuk rozet cercevesi. */
    val ROZET = Panel(Kaynak = R.drawable.cerceve_rozet, Kenar = 9, Gen = 600, Yuk = 200)

    /** Panel cerceve olculeri. */
    data class Panel(
        val Kaynak: Int,
        val Kenar: Int,
        val Gen: Int,
        val Yuk: Int,
    )
}

/** Cerceve gorselini bir kez yukler (kare basina decode yok). */
@Composable
fun cerceveYukle(kaynak: Int): ImageBitmap? {
    val baglam = LocalContext.current
    return remember(kaynak) {
        runCatching {
            android.graphics.BitmapFactory
                .decodeResource(baglam.resources, kaynak)
                ?.asImageBitmap()
        }.getOrNull()
    }
}

/**
 * 9-slice cerceve cizer.
 *
 * Gorselin 9 bolgesi hedef boyuta gore yerlestirilir: koseler sabit,
 * kenarlar tek yonde esner, orta iki yonde esner.
 */
@Composable
fun DokuzSliceCerceve(
    kaynak: Int,
    kenar: Int,
    kaynakGen: Int,
    kaynakYuk: Int,
    modifier: Modifier = Modifier,
    icerik: @Composable BoxScope.() -> Unit = {},
) {
    val gorsel = cerceveYukle(kaynak)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (gorsel != null) {
            Canvas(Modifier.fillMaxSize()) {
                val d = DokuzBolme(kenar, kaynakGen, kaynakYuk)
                val kenarK = d.etkinKenar(size.width, size.height).toFloat()
                val bolgeler = d.bolgeler(size.width, size.height)

                bolgeler.forEach { b ->
                    if (b.hedefGenislik <= 0f || b.hedefYukseklik <= 0f) return@forEach
                    if (b.kaynakGenislik <= 0f || b.kaynakYukseklik <= 0f) return@forEach

                    // Konum: onceki boelgelerin hedef boyutlarinin toplami
                    val hx = when (b.sutun) {
                        0 -> 0f
                        1 -> kenarK
                        else -> size.width - kenarK
                    }
                    val hy = when (b.satir) {
                        0 -> 0f
                        1 -> kenarK
                        else -> size.height - kenarK
                    }

                    drawImage(
                        image = gorsel,
                        srcOffset = IntOffset(
                            b.kaynakSol.toInt().coerceAtLeast(0),
                            b.kaynakUst.toInt().coerceAtLeast(0)
                        ),
                        srcSize = IntSize(
                            b.kaynakGenislik.toInt().coerceAtLeast(1),
                            b.kaynakYukseklik.toInt().coerceAtLeast(1)
                        ),
                        dstOffset = IntOffset(hx.toInt(), hy.toInt()),
                        dstSize = IntSize(
                            b.hedefGenislik.toInt().coerceAtLeast(1),
                            b.hedefYukseklik.toInt().coerceAtLeast(1)
                        ),
                        filterQuality = FilterQuality.Low,
                    )
                }
            }
        }
        icerik()
    }
}

/** Cerceveli buton: altin cerceve + yazi. */
@Composable
fun CerceveButon(
    metin: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    stil: Cerceveler.Stil = Cerceveler.Stil.BIRINCIL,
    yukseklik: Dp = 64.dp,
    yaziBoyu: TextUnit = 18.sp,
    yaziRenk: Color = Color(0xFFFFF0C0),
) {
    val etkilesim = remember { MutableInteractionSource() }
    val basili by etkilesim.collectIsPressedAsState()
    val olcek by animateFloatAsState(
        targetValue = if (basili) 0.97f else 1f,
        label = "cerceve-buton",
    )

    Box(
        modifier = modifier
            .height(yukseklik)
            .graphicsLayer {
                scaleX = olcek
                scaleY = olcek
            }
            .clickable(
                interactionSource = etkilesim,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        DokuzSliceCerceve(
            kaynak = stil.kaynak,
            kenar = stil.kenar,
            kaynakGen = stil.kaynakGen,
            kaynakYuk = stil.kaynakYuk,
            modifier = Modifier.fillMaxSize(),
        ) {}
        Text(
            text = metin,
            fontFamily = Fontlar.Govde,
            fontSize = yaziBoyu,
            fontWeight = FontWeight.Bold,
            color = yaziRenk,
            letterSpacing = 2.sp,
            style = androidx.compose.ui.text.TextStyle(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color.Black.copy(alpha = 0.85f),
                    offset = androidx.compose.ui.geometry.Offset(0f, 2f),
                    blurRadius = 6f,
                )
            ),
        )
    }
}
