package com.ysfworks.babil.ui.cizim

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.roundToInt

/**
 * Kuledeki tek bir blogun cizimi.
 *
 * Sanal piksel izgarasina oturtulmus kil tugu dokusu:
 *   1. govde (dikey gradyan)
 *   2. ust isik seridi
 *   3. alt golge seridi
 *   4. yatay derz cizgileri (tugla hissi)
 *   5. piksel kenarlar
 *   6. kose asinmasi (kat tohumlu, deterministik)
 *   7. catlak (lanet)
 *
 * Piksel dil varliklarda yasar, tipografide degil; bu yuzden bloklar
 * keskin kenarli ama yuvarlatilmis kose kullanir (tam 90 derece retro degil).
 */
/** Bir "piksel" kac oyun birimi. */
const val PIKSEL = 4f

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
    ) {
    if (gen <= 0.5f || yuk <= 0.5f) return
    if (!gen.isFinite() || !yuk.isFinite()) return

    // Izgaraya otur: piksel boyutu blok genisliginden bagimsiz sabit kalir.
    val x0 = Izgara.otur(sol, PIKSEL)
    val w = Izgara.oturGenislik(gen, PIKSEL)
    val h = Izgara.oturGenislik(yuk, PIKSEL)
    val pikselAdet = Izgara.pikselSayisi(w, PIKSEL)

    val kose = CornerRadius(
        minOf((h * 0.18f), PIKSEL * 2.5f),
        minOf((h * 0.18f), PIKSEL * 2.5f),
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

    // --- 2) Govde: dikey gradyan (ust acik, alt koyu)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                acik(renk, 0.14f),
                renk,
                koyu(renk, 0.22f),
            ),
            startY = ust,
            endY = ust + h,
        ),
        topLeft = Offset(x0, ust),
        size = Size(w, h),
        cornerRadius = kose,
    )

    // --- 3) Ust isik seridi (1 piksel)
    drawRect(
        color = Color.White.copy(alpha = if (altin) 0.34f else 0.16f),
        topLeft = Offset(x0 + PIKSEL, ust),
        size = Size((w - PIKSEL * 2f).coerceAtLeast(1f), PIKSEL),
    )

    // --- 4) Alt golge seridi (1 piksel)
    drawRect(
        color = koyu(renk, 0.42f),
        topLeft = Offset(x0, ust + h - PIKSEL),
        size = Size(w, PIKSEL),
    )

    // --- 5) Yatay derz cizgileri (tugla hissi)
    // Blok kac piksel yuksekse ona gore 1-3 derz.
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
            color = koyu(renk, 0.30f).copy(alpha = 0.55f),
            topLeft = Offset(x0, y),
            size = Size(w, PIKSEL * 0.5f),
        )
    }

    // --- 6) Kose asinmasi: kat tohumlu, deterministik
    if (w > PIKSEL * 3f) {
        val asinma = asinmaNoktalari(kat, Izgara.pikselSayisi(w, PIKSEL))
        val asinmaRenk = koyu(renk, 0.34f)
        for ((gx, gy) in asinma) {
            drawRect(
                color = asinmaRenk,
                topLeft = Offset(x0 + gx * PIKSEL, ust + gy * PIKSEL),
                size = Size(PIKSEL, PIKSEL),
            )
        }
    }

    // --- 7) Ince kenar (govdeyi zeminden ayirir)
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(x0, ust),
        size = Size(w, h),
        cornerRadius = kose,
        style = Stroke(width = maxOf(1f, PIKSEL * 0.25f)),
    )

    // --- 8) Catlak (lanet)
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
