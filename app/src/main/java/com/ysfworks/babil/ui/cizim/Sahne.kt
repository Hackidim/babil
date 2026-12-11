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
import com.ysfworks.babil.BitisSebebi
import com.ysfworks.babil.EfektTuru
import com.ysfworks.babil.Faz
import com.ysfworks.babil.OyunMotoru

/**
 * Oyun sahnesinin TAM cizimi.
 *
 * Tek koordinat kaynagi: [SahneGeometri]. Butun dikey olculer blok
 * yuksekliginden (bh) turer — boylece bloklar arasinda bosluk veya
 * cakisma olmaz.
 *
 * Cizim sirasi (alttan uste):
 *   1. Arka plan gorseli + karartma
 *   2. Ufuk isigi (nefes alan)
 *   3. Yildizlar + kayan yildiz
 *   4. Ortam efektleri (toz, bocek, kivilcim)
 *   5. Kule bloklari
 *   6. Gezinen blok + kilavuz
 *   7. Vurus efektleri
 *   8. Lanet vinyeti + cubugu
 */
object Sahne {

    data class Girdi(
        val motor: OyunMotoru,
        val yildizlar: List<FloatArray>,
        val arkaplan: ImageBitmap?,
        val dokular: Map<BlokGorselleri.Yuzey, ImageBitmap>,
        val zaman: Float,
        val ekranGen: Float,
        val ekranYuk: Float,
    )

    fun ciz(k: DrawScope, g: Girdi) = with(k) {
        if (g.ekranGen <= 0f || g.ekranYuk <= 0f) return

        val geo = SahneGeometri(g.ekranGen, g.ekranYuk)
        val motor = g.motor
        val kat = (motor.bloklar.size - 1).coerceAtLeast(0)
        val bant = BantPaleti.gecisli(kat)

        // 1) Arka plan
        arkaplan(this, g.arkaplan, bant)

        // 2) Ufuk isigi
        ufukIsigi(this, geo, bant, g.zaman)

        // 3) Gokyuzu animasyonu
        gokyuzu(this, geo, g.yildizlar, kat, g.zaman)

        // 4) Ortam efektleri
        ortam(this, geo, kat, g.zaman)

        // 5) Kule
        if (motor.faz != Faz.HAZIR) {
            kule(this, geo, motor, bant, g.dokular, g.zaman)
        }

        // 6) Gezinen blok
        if (motor.geziniyor && motor.bloklar.isNotEmpty()) {
            gezinen(this, geo, motor, bant, g.dokular, g.zaman)
        }

        // 7) Vurus efektleri
        efektler(this, geo, motor)

        // 8) Lanet
        lanet(this, geo, motor)
    }

    // -----------------------------------------------------------------------
    // 1) Arka plan
    // -----------------------------------------------------------------------
    private fun arkaplan(
        k: DrawScope,
        gorsel: ImageBitmap?,
        bant: Bant,
    ) = with(k) {
        if (gorsel != null) {
            // Cover-fit: orani bozmadan doldur
            val gw = gorsel.width.toFloat()
            val gh = gorsel.height.toFloat()
            val olcek = maxOf(size.width / gw, size.height / gh)
            val dw = gw * olcek
            val dh = gh * olcek
            drawImage(
                image = gorsel,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(gorsel.width, gorsel.height),
                dstOffset = IntOffset(
                    ((size.width - dw) / 2f).toInt(),
                    ((size.height - dh) / 2f).toInt()
                ),
                dstSize = IntSize(dw.toInt(), dh.toInt()),
                filterQuality = FilterQuality.Low,
            )
            // Okunurluk: alt kisimda koyulastir (kule orada)
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Black.copy(alpha = 0.10f),
                        0.30f to Color.Black.copy(alpha = 0.16f),
                        0.55f to Color.Black.copy(alpha = 0.36f),
                        0.78f to Color.Black.copy(alpha = 0.52f),
                        1.00f to Color.Black.copy(alpha = 0.62f),
                    )
                )
            )
        } else {
            // Gorsel yok: prosedurel gradyan
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(bant.gokyuzu, bant.ufuk, bant.zemin, bant.zemin)
                )
            )
        }
    }

    // -----------------------------------------------------------------------
    // 2) Ufuk isigi
    // -----------------------------------------------------------------------
    private fun ufukIsigi(
        k: DrawScope,
        geo: SahneGeometri,
        bant: Bant,
        zaman: Float,
    ) = with(k) {
        val nefes = Ortam.nefes(zaman)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    bant.ufuk.copy(alpha = 0.16f + nefes * 0.14f),
                    Color.Transparent,
                ),
                center = Offset(size.width / 2f, geo.tabanY),
                radius = size.width * (0.70f + nefes * 0.12f),
            )
        )
    }

    // -----------------------------------------------------------------------
    // 3) Gokyuzu
    // -----------------------------------------------------------------------
    private fun gokyuzu(
        k: DrawScope,
        geo: SahneGeometri,
        yildizlar: List<FloatArray>,
        kat: Int,
        zaman: Float,
    ) = with(k) {
        val alfa = Gokyuzu.bantAlfa(kat)
        if (alfa <= 0f) return@with

        for (y in yildizlar) {
            val r = 0.7f + y[2] * 2.1f
            val titre = Gokyuzu.titresim(zaman, y[3])
            val a = ((0.12f + y[3] * 0.55f) * alfa * (0.6f + titre * 0.8f))
                .coerceIn(0f, 1f)
            drawCircle(
                color = Color.White.copy(alpha = a),
                radius = r,
                center = Offset(y[0] * size.width, y[1] * geo.tabanY * 0.62f)
            )
        }

        Gokyuzu.kayanYildiz(zaman, 0.7f)?.let { ky ->
            val t = ky.ilerleme(zaman)
            val a = (1f - kotlin.math.abs(t - 0.5f) * 2f).coerceIn(0f, 1f) * alfa
            val bx = -size.width * 0.1f + t * size.width * 1.2f
            val by = geo.tabanY * 0.10f + t * geo.tabanY * 0.16f * ky.egim
            val uz = size.width * 0.14f
            drawLine(
                color = Color.White.copy(alpha = a * 0.5f),
                start = Offset(bx, by),
                end = Offset(bx - uz, by - uz * ky.egim),
                strokeWidth = 2f,
            )
            drawCircle(
                color = Color.White.copy(alpha = a * 0.95f),
                radius = 2.4f,
                center = Offset(bx, by),
            )
        }
    }

    // -----------------------------------------------------------------------
    // 4) Ortam
    // -----------------------------------------------------------------------
    private fun ortam(
        k: DrawScope,
        geo: SahneGeometri,
        kat: Int,
        zaman: Float,
    ) = with(k) {
        // Mangal kivilcimlari — iki alt kose
        listOf(0.06f, 0.94f).forEachIndexed { mi, mx ->
            repeat(3) { i ->
                val faz = (zaman + i * 0.5f + mi * 0.25f) % Ortam.KIVILCIM_OMUR
                val a = Ortam.kivilcimAlfa(faz)
                if (a > 0.03f) {
                    val n = Ortam.kivilcim(0.90f, faz, i * 0.4f + mi * 0.5f)
                    drawCircle(
                        color = Color(0xFFFFB347).copy(alpha = a * 0.8f),
                        radius = 1.8f + a * 1.4f,
                        center = Offset(
                            size.width * mx + (n.x - 0.5f) * size.width * 0.08f,
                            size.height * n.y
                        )
                    )
                }
            }
        }

        // Ates bocekleri
        val bocekA = Ortam.bocekAlfa(kat)
        if (bocekA > 0f) {
            repeat(7) { i ->
                val tohum = i * 0.143f
                val p = Ortam.bocekParlaklik(zaman, tohum) * bocekA * 0.8f
                if (p > 0.05f) {
                    val bx = Ortam.bocekX(zaman, tohum) * size.width
                    val by = geo.tabanY * (0.28f + kotlin.math.sin(zaman * 0.3f + tohum * 6.28f) * 0.14f)
                    drawCircle(Color(0xFFFFE88A).copy(alpha = p * 0.22f), 5.5f, Offset(bx, by))
                    drawCircle(Color(0xFFFFE88A).copy(alpha = p), 2f, Offset(bx, by))
                }
            }
        }

        // Ucus toz
        repeat(Ortam.tozYogunlugu(kat)) { i ->
            val tohum = i * 0.0917f
            val tx = (tohum + kotlin.math.sin(zaman * 0.10f + tohum * 6.28f) * 0.05f).mod(1f)
            val ty = ((tohum * 1.6f + zaman * 0.011f) % 1f)
            val a = 0.08f + (kotlin.math.sin(zaman * 0.6f + tohum * 11f) * 0.5f + 0.5f) * 0.18f
            drawCircle(
                color = Color(0xFFFFF0C0).copy(alpha = a),
                radius = 1f + tohum,
                center = Offset(size.width * tx, size.height * ty)
            )
        }
    }

    // -----------------------------------------------------------------------
    // 5) Kule
    // -----------------------------------------------------------------------
    private fun kule(
        k: DrawScope,
        geo: SahneGeometri,
        motor: OyunMotoru,
        bant: Bant,
        dokular: Map<BlokGorselleri.Yuzey, ImageBitmap>,
        zaman: Float,
    ) = with(k) {
        val bantIndex = BantPaleti.index((motor.bloklar.size - 1).coerceAtLeast(0))
        val bh = geo.bh
        val enAlt = (motor.kameraSatir - 1.5f).toInt().coerceAtLeast(0)

        for (i in enAlt until motor.bloklar.size) {
            val b = motor.bloklar[i]
            val yer = geo.blok(b.kat, motor.kameraSatir)
            if (yer.alt < -bh) continue
            if (yer.ust > size.height + bh) break

            var catlak = 0f
            if (motor.lanetAktif && motor.bloklar.isNotEmpty()) {
                catlak = (motor.lanet * (1.25f - i.toFloat() / motor.bloklar.size))
                    .coerceIn(0f, 1f)
            }

            val yuzey = if (b.altin) BlokGorselleri.Yuzey.ALTIN
                        else BlokGorselleri.yuzey(bantIndex, b.kat)

            blok(
                sol = geo.x(b.x),
                ust = yer.ust,
                gen = geo.gen(b.genislik),
                yuk = bh,
                renk = if (b.altin) Color(0xFFFFC542) else BantPaleti.blokTonu(bantIndex, b.kat),
                kat = b.kat,
                catlak = catlak,
                altin = b.altin,
                zaman = zaman,
                doku = dokular[yuzey],
                ustYuz = geo.ustYuz,
            )
        }
    }

    // -----------------------------------------------------------------------
    // 6) Gezinen blok + kilavuz
    // -----------------------------------------------------------------------
    private fun gezinen(
        k: DrawScope,
        geo: SahneGeometri,
        motor: OyunMotoru,
        bant: Bant,
        dokular: Map<BlokGorselleri.Yuzey, ImageBitmap>,
        zaman: Float,
    ) = with(k) {
        val blokSayisi = motor.bloklar.size
        val yer = geo.gezinenBlok(blokSayisi, motor.kameraSatir)
        val sol = geo.x(motor.aktifX)
        val gen = geo.gen(motor.aktifGenislik)

        // Kilavuz cizgileri: gezinen blogun altindan hedef blogun ustune
        val yBas = geo.kilavuzBas(blokSayisi, motor.kameraSatir)
        val ySon = geo.kilavuzSon(blokSayisi, motor.kameraSatir)

        if (ySon > yBas + 2f) {
            // Hedef blogun kenarlari
            val hedef = motor.bloklar.last()
            val hedefSol = geo.x(hedef.x)
            val hedefSag = geo.x(hedef.x + hedef.genislik)

            for ((x, hx) in listOf(sol to hedefSol, (sol + gen) to hedefSag)) {
                var y = yBas
                while (y < ySon) {
                    val bitis = minOf(y + 9f, ySon)
                    drawLine(
                        color = Color(0xFFFFF0C0).copy(alpha = 0.65f),
                        start = Offset(x, y),
                        end = Offset(x, bitis),
                        strokeWidth = 2.2f,
                    )
                    y += 16f
                }
                // Hedefte capa noktasi
                drawCircle(
                    color = Color(0xFFFFD060).copy(alpha = 0.6f),
                    radius = 3f,
                    center = Offset(hx, ySon),
                )
            }
        }

        val bantIndex = BantPaleti.index(blokSayisi)
        val yuzey = if (motor.aktifAltin) BlokGorselleri.Yuzey.ALTIN
                    else BlokGorselleri.yuzey(bantIndex, blokSayisi)

        blok(
            sol = sol,
            ust = yer.ust,
            gen = gen,
            yuk = geo.bh,
            renk = if (motor.aktifAltin) Color(0xFFFFC542)
                   else BantPaleti.blokTonu(bantIndex, blokSayisi),
            kat = blokSayisi,
            catlak = 0f,
            altin = motor.aktifAltin,
            zaman = zaman,
            doku = dokular[yuzey],
            ustYuz = geo.ustYuz,
        )
    }

    // -----------------------------------------------------------------------
    // 7) Efektler
    // -----------------------------------------------------------------------
    private fun efektler(
        k: DrawScope,
        geo: SahneGeometri,
        motor: OyunMotoru,
    ) = with(k) {
        for (e in motor.efektler) {
            val t = (e.yas / 0.55f).coerceIn(0f, 1f)
            val yer = geo.blok(e.kat, motor.kameraSatir)
            val merkezX = geo.x(e.x)
            val yari = geo.gen(e.genislik) / 2f
            val merkezY = yer.ust + geo.bh / 2f

            when (e.tur) {
                EfektTuru.MUKEMMEL -> drawRect(
                    color = Color.White.copy(alpha = (1f - t) * 0.9f),
                    topLeft = Offset(
                        merkezX - yari * (1f + t * 0.5f),
                        merkezY - geo.bh * 0.5f * (1f + t * 0.4f)
                    ),
                    size = Size(
                        yari * 2f * (1f + t * 0.5f),
                        geo.bh * (1f + t * 0.4f)
                    ),
                    style = Stroke(width = 4f * (1f - t) + 1f),
                )

                EfektTuru.ALTIN -> drawRect(
                    color = Color(0xFFFFF3C4).copy(alpha = (1f - t) * 0.95f),
                    topLeft = Offset(
                        merkezX - yari * (1f + t * 0.8f),
                        merkezY - geo.bh * 0.5f * (1f + t * 0.6f)
                    ),
                    size = Size(
                        yari * 2f * (1f + t * 0.8f),
                        geo.bh * (1f + t * 0.6f)
                    ),
                    style = Stroke(width = 5f * (1f - t) + 1f),
                )

                EfektTuru.KESIK -> drawLine(
                    color = Color(0xFFFF6B6B).copy(alpha = (1f - t) * 0.85f),
                    start = Offset(merkezX - yari * (1f + t), merkezY),
                    end = Offset(merkezX + yari * (1f + t), merkezY),
                    strokeWidth = 4f * (1f - t) + 1f,
                )
            }
        }
    }

    // -----------------------------------------------------------------------
    // 8) Lanet
    // -----------------------------------------------------------------------
    private fun lanet(
        k: DrawScope,
        geo: SahneGeometri,
        motor: OyunMotoru,
    ) = with(k) {
        if (motor.lanet <= 0.01f) return@with

        // Vinyet
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFFF3B30).copy(alpha = 0.30f * motor.lanet),
                ),
                center = Offset(size.width / 2f, size.height * 0.55f),
                radius = size.height * 0.75f,
            )
        )

        // Cubuk (yalniz aktifken)
        if (motor.lanetAktif) {
            val cg = size.width * 0.62f
            val cx = (size.width - cg) / 2f
            val cy = size.height - 52f
            val ch = 8f
            drawRect(
                color = Color.Black.copy(alpha = 0.5f),
                topLeft = Offset(cx, cy),
                size = Size(cg, ch),
            )
            val dolu = (cg * motor.lanet).coerceAtLeast(1f)
            drawRect(
                color = if (motor.lanet > 0.65f) Color(0xFFFF3B30) else Color(0xFFFF8A4C),
                topLeft = Offset(cx, cy),
                size = Size(minOf(dolu, cg), ch),
            )
            // Cerceve
            drawRect(
                color = Color(0xFFFFF0C0).copy(alpha = 0.35f),
                topLeft = Offset(cx, cy),
                size = Size(cg, ch),
                style = Stroke(width = 1.5f),
            )
        }
    }
}
