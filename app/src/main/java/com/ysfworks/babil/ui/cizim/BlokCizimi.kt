package com.ysfworks.babil.ui.cizim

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
 * Tek blok cizimi.
 *
 * DIKEY YERLESIM (yukaridan asagi):
 *   ust      ----  ust yuzun tepesi
 *   ust+ustYuz ----  on yuzun tepesi
 *   ust+bh   ----  blogun alti (golge burada)
 *
 * Gorunur icerik = [ust, ust+bh]. Cagiran taraf bu blogu TAM bh
 * yuksekliginde bir alana yerlestirir; cakisma/bosluk olmaz.
 */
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
    ustYuz: Float = yuk * 0.12f,
) {
    if (gen <= 0.5f || yuk <= 0.5f) return
    if (!gen.isFinite() || !yuk.isFinite()) return

    val x1 = sol
    val x2 = sol + gen
    val yUst = ust
    val yOnBas = ust + ustYuz
    val yAlt = ust + yuk

    // --- 1) Altin parilti
    if (altin) {
        val nabiz = 0.5f + 0.5f * kotlin.math.sin(zaman * 3.4f)
        val pay = 4f + nabiz * 6f
        drawRect(
            color = Color(0xFFFFF3C4).copy(alpha = 0.12f + nabiz * 0.14f),
            topLeft = Offset(x1 - pay, yUst - pay),
            size = Size(gen + pay * 2f, yuk + pay * 2f),
        )
    }

    // --- 2) UST YUZ (hafif 3D)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(acik(renk, 0.40f), acik(renk, 0.18f)),
            startY = yUst,
            endY = yOnBas,
        ),
        topLeft = Offset(x1, yUst),
        size = Size(gen, ustYuz),
    )

    // --- 3) ON YUZ
    if (doku != null) {
        // Dokuyu on yuz alanina tam oturt (doku 768x256 gibi genis;
        // blok oranina gore yatayda ortalanmis kirpma)
        val dOran = doku.width.toFloat() / doku.height.toFloat()
        val bOran = gen / (yuk - ustYuz)
        var sw = doku.width
        var sh = doku.height
        if (dOran > bOran) sw = (doku.height * bOran).toInt().coerceAtLeast(1)
        else sh = (doku.width / bOran).toInt().coerceAtLeast(1)
        val sx = ((doku.width - sw) / 2).coerceAtLeast(0)
        val sy = ((doku.height - sh) / 2).coerceAtLeast(0)

        drawImage(
            image = doku,
            srcOffset = IntOffset(sx, sy),
            srcSize = IntSize(sw, sh),
            dstOffset = IntOffset(x1.toInt(), yOnBas.toInt()),
            dstSize = IntSize(gen.toInt(), (yuk - ustYuz).toInt().coerceAtLeast(1)),
            filterQuality = FilterQuality.Low,
        )
        // Bant tonunu hafif bindir
        drawRect(
            color = renk.copy(alpha = 0.10f),
            topLeft = Offset(x1, yOnBas),
            size = Size(gen, yuk - ustYuz),
        )
    } else {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(acik(renk, 0.12f), renk, koyu(renk, 0.20f)),
                startY = yOnBas,
                endY = yAlt,
            ),
            topLeft = Offset(x1, yOnBas),
            size = Size(gen, yuk - ustYuz),
        )
    }

    // --- 4) Ust yuzun on kenarinda parlak cizgi
    drawRect(
        color = Color.White.copy(alpha = 0.30f),
        topLeft = Offset(x1, yOnBas - 1.5f),
        size = Size(gen, 1.5f),
    )

    // --- 5) Alt golge (ince, blokta "bosluk" hissi vermesin)
    val gYuk = (yuk * 0.05f).coerceIn(1.5f, 8f)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)),
            startY = yAlt - gYuk,
            endY = yAlt,
        ),
        topLeft = Offset(x1, yAlt - gYuk),
        size = Size(gen, gYuk),
    )

    // --- 6) Catlak
    if (catlak > 0.02f) {
        val kalin = (yuk * 0.055f).coerceAtLeast(1f)
        drawPath(
            path = Path().apply {
                moveTo(x1 + gen * 0.32f, yOnBas + 2f)
                lineTo(x1 + gen * 0.40f, yOnBas + (yuk - ustYuz) * 0.45f)
                lineTo(x1 + gen * 0.28f, yAlt - 2f)
            },
            color = Color(0xFF1A0A14).copy(alpha = catlak * 0.75f),
            style = Stroke(width = kalin),
        )
        if (catlak > 0.5f) {
            drawPath(
                path = Path().apply {
                    moveTo(x1 + gen * 0.70f, yOnBas + 2f)
                    lineTo(x1 + gen * 0.62f, yAlt - 2f)
                },
                color = Color(0xFF1A0A14).copy(alpha = (catlak - 0.5f) * 1.5f),
                style = Stroke(width = kalin * 0.8f),
            )
        }
    }

    // --- 7) Dis kenar (arka plandan ayirir)
    drawRect(
        color = Color(0xFF120603).copy(alpha = 0.65f),
        topLeft = Offset(x1, yUst),
        size = Size(gen, yuk),
        style = Stroke(width = 2f),
    )
}

private fun acik(c: Color, o: Float) = Color(
    red = (c.red + o).coerceAtMost(1f),
    green = (c.green + o).coerceAtMost(1f),
    blue = (c.blue + o).coerceAtMost(1f),
    alpha = c.alpha,
)

private fun koyu(c: Color, o: Float) = Color(
    red = (c.red * (1f - o)).coerceAtLeast(0f),
    green = (c.green * (1f - o)).coerceAtLeast(0f),
    blue = (c.blue * (1f - o)).coerceAtLeast(0f),
    alpha = c.alpha,
)
