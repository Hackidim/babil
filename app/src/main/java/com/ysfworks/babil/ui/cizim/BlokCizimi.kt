package com.ysfworks.babil.ui.cizim

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Kuledeki tek bir blogun cizimi.
 *
 * Katmanlar:
 *   1. Altin parilti (yalniz altin blokta)
 *   2. Hafif 3D ust yuz — iniş yuzeyi
 *   3. Govde: AI doku varsa doku, yoksa gradyan
 *   4. Ust isik seridi
 *   5. Alt golge seridi
 *   6. Yatay derz cizgileri (yalniz dokusuz bloklarda)
 *   7. Kose asinmasi (yalniz dokusuz bloklarda)
 *   8. Ince kenar
 *   9. Catlak (lanet)
 *
 * Piksel dil varliklarda yasar, tipografide degil.
 */

/** Bir "piksel" kac oyun birimi. */
const val PIKSEL = 4f

/** Doku yuksekligi taban alinarak blok olcegi. */
private const val DOKU_YUKSEKLIK = 256f

fun DrawScope.blok(
    sol: Float,
    ust: Float,
    gen: Float,
    yuk: Float,
    renk: Color,
    kat: Int,
    catlak: Float = 0f,
    altin: Boolean = false,
    zaman: Float = 0f,
    doku: ImageBitmap? = null,
) {
    if (gen <= 0.5f || yuk <= 0.5f) return
    if (!gen.isFinite() || !yuk.isFinite()) return

    val x0 = Izgara.otur(sol, PIKSEL)
    val w = Izgara.oturGenislik(gen, PIKSEL)
    val h = Izgara.oturGenislik(yuk, PIKSEL)
    val pikselAdet = Izgara.pikselSayisi(w, PIKSEL)

    val kose = CornerRadius(
        minOf(h * 0.18f, PIKSEL * 2.5f),
        minOf(h * 0.18f, PIKSEL * 2.5f),
    )

    // --- 1) Altin parilti
    if (altin) {
        val nabiz = 0.5f + 0.5f * kotlin.math.sin(zaman * 3.4f)
        val pay = PIKSEL * (1.5f + nabiz)
        drawRoundRect(
            color = Color(0xFFFFF3C4).copy(alpha = 0.16f + nabiz * 0.16f),
            topLeft = Offset(x0 - pay, ust - pay),
            size = Size(w + pay * 2f, h + pay * 2f),
            cornerRadius = kose,
        )
    }

    // --- 2) Hafif 3D: ust yuz (inis yuzeyi)
    val yuzler = Derinklik.yuzler(x0, ust, w, h)
    if (yuzler != null) {
        val u = yuzler.ust
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(acik(renk, 0.34f), acik(renk, 0.16f)),
                startY = u.ust,
                endY = u.alt,
            ),
            topLeft = Offset(u.sol, u.ust),
            size = Size(u.genislik, u.yukseklik),
        )
        // Ust yuzun on kenarinda parlak cizgi
        drawRect(
            color = Color.White.copy(alpha = 0.26f),
            topLeft = Offset(u.sol, u.alt - PIKSEL * 0.5f),
            size = Size(u.genislik, PIKSEL * 0.5f),
        )
        // Sol/sag kenarda koyu hacim cizgisi
        drawRect(
            color = koyu(renk, 0.34f),
            topLeft = Offset(u.sol, u.ust),
            size = Size(PIKSEL * 0.5f, u.yukseklik + PIKSEL),
        )
        drawRect(
            color = koyu(renk, 0.34f),
            topLeft = Offset(u.sag - PIKSEL * 0.5f, u.ust),
            size = Size(PIKSEL * 0.5f, u.yukseklik + PIKSEL),
        )
    }

    // --- 3) Govde: doku varsa doku, yoksa gradyan
    if (doku != null) {
        // Dokuyu tek kare olarak ger: doku 768x256, blok (w x h).
        // Motifin ortasi gorunsun diye yatayda ortalanmis kirpma yapilir.
        val dokuOran = doku.width.toFloat() / doku.height.toFloat()
        val blokOran = w / h
        var srcW = doku.width
        var srcH = doku.height
        if (dokuOran > blokOran) {
            // Doku daha genis: yanlardan kirp
            srcW = (doku.height * blokOran).toInt().coerceAtLeast(1)
        } else {
            srcH = (doku.width / blokOran).toInt().coerceAtLeast(1)
        }
        val srcX = ((doku.width - srcW) / 2).coerceAtLeast(0)
        val srcY = ((doku.height - srcH) / 2).coerceAtLeast(0)

        drawImage(
            image = doku,
            srcOffset = IntOffset(srcX, srcY),
            srcSize = IntSize(srcW, srcH),
            dstOffset = IntOffset(x0.toInt(), ust.toInt()),
            dstSize = IntSize(w.toInt(), h.toInt()),
            filterQuality = FilterQuality.Low,
        )
        // Bant rengini hafifce bindir: dunya ile butunluk
        drawRect(
            color = renk.copy(alpha = 0.14f),
            topLeft = Offset(x0, ust),
            size = Size(w, h),
        )
    } else {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(acik(renk, 0.14f), renk, koyu(renk, 0.22f)),
                startY = ust,
                endY = ust + h,
            ),
            topLeft = Offset(x0, ust),
            size = Size(w, h),
            cornerRadius = kose,
        )
    }

    // --- 4) Ust isik seridi
    drawRect(
        color = Color.White.copy(alpha = if (altin) 0.30f else 0.12f),
        topLeft = Offset(x0 + PIKSEL, ust),
        size = Size((w - PIKSEL * 2f).coerceAtLeast(1f), PIKSEL),
    )

    // --- 5) Alt golge seridi: 3D oturma hissi
    val golge = Derinklik.golgeSeridi(Derinklik.onYuz(x0, ust, w, h))
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                koyu(renk, 0.30f).copy(alpha = 0.45f),
                koyu(renk, 0.55f).copy(alpha = 0.80f),
            ),
            startY = golge.ust,
            endY = golge.alt,
        ),
        topLeft = Offset(golge.sol, golge.ust),
        size = Size(golge.genislik, golge.yukseklik),
    )

    // --- 6-7) Derz ve asinma yalniz dokusuz bloklarda
    // (AI dokusunda zaten tugla derzleri var; ustune cizmek kirlilik olur)
    if (doku == null) {
        val derzSayisi = when {
            pikselAdet <= 0 -> 0
            h / PIKSEL < 4f -> 0
            h / PIKSEL < 7f -> 1
            else -> 2
        }
        for (d in 1..derzSayisi) {
            val oran = d.toFloat() / (derzSayisi + 1).toFloat()
            val y = Izgara.otur(ust + h * oran, PIKSEL)
            drawRect(
                color = koyu(renk, 0.30f).copy(alpha = 0.50f),
                topLeft = Offset(x0, y),
                size = Size(w, PIKSEL * 0.5f),
            )
        }

        if (w > PIKSEL * 3f) {
            val asinma = asinmaNoktalari(kat, pikselAdet)
            val asinmaRenk = koyu(renk, 0.34f)
            for ((gx, gy) in asinma) {
                drawRect(
                    color = asinmaRenk,
                    topLeft = Offset(x0 + gx * PIKSEL, ust + gy * PIKSEL),
                    size = Size(PIKSEL, PIKSEL),
                )
            }
        }
    }

    // --- 8) Ince kenar
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.20f),
        topLeft = Offset(x0, ust),
        size = Size(w, h),
        cornerRadius = kose,
        style = Stroke(width = maxOf(1f, PIKSEL * 0.25f)),
    )

    // --- 9) Catlak
    if (catlak > 0.02f) {
        cizCatlak(x0, ust, w, h, catlak)
    }
}

private fun DrawScope.cizCatlak(x0: Float, ust: Float, w: Float, h: Float, catlak: Float) {
    val kalin = maxOf(1f, h * 0.06f)
    drawPath(
        path = Path().apply {
            moveTo(x0 + w * 0.30f, ust + 1f)
            lineTo(x0 + w * 0.38f, ust + h * 0.42f)
            lineTo(x0 + w * 0.26f, ust + h * 0.66f)
            lineTo(x0 + w * 0.40f, ust + h - 1f)
        },
        color = Color(0xFF1A0A14).copy(alpha = catlak * 0.72f),
        style = Stroke(width = kalin),
    )
    if (catlak > 0.45f) {
        drawPath(
            path = Path().apply {
                moveTo(x0 + w * 0.70f, ust + 1f)
                lineTo(x0 + w * 0.62f, ust + h * 0.55f)
                lineTo(x0 + w * 0.74f, ust + h - 1f)
            },
            color = Color(0xFF1A0A14).copy(alpha = (catlak - 0.45f) * 1.6f),
            style = Stroke(width = kalin * 0.8f),
        )
    }
}

/** Kat numarasindan turetilen, her zaman ayni 1-2 asinma noktasi. */
private fun asinmaNoktalari(kat: Int, pikselGenislik: Int): List<Pair<Int, Int>> {
    if (pikselGenislik < 4) return emptyList()
    val tohum = kat * 2654435761u.toInt()
    val r = kotlin.random.Random(tohum)
    val adet = if (r.nextFloat() > 0.45f) 2 else 1
    return (0 until adet).map {
        val gx = if (r.nextBoolean()) 0 else pikselGenislik - 1
        val gy = r.nextInt(0, 3)
        gx to gy
    }
}

private fun acik(c: Color, oran: Float) = Color(
    red = (c.red + oran).coerceAtMost(1f),
    green = (c.green + oran).coerceAtMost(1f),
    blue = (c.blue + oran).coerceAtMost(1f),
    alpha = c.alpha,
)

private fun koyu(c: Color, oran: Float) = Color(
    red = (c.red * (1f - oran)).coerceAtLeast(0f),
    green = (c.green * (1f - oran)).coerceAtLeast(0f),
    blue = (c.blue * (1f - oran)).coerceAtLeast(0f),
    alpha = c.alpha,
)
