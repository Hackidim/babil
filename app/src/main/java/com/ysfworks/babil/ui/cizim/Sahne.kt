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
 *   1. Arka plan: alt bant + ust bant crossfade + parallax + karartma
 *   2. Ufuk isigi (nefes alan)
 *   3. Gokyuzu animasyonu (yildiz + kayan yildiz)
 *   4. Ortam: mangal kivilcimi, bocek + atmosfer parcaciklari
 *   5. Kule bloklari
 *   6. Gezinen blok + kilavuz
 *   7. Vurus efektleri
 *   8. Lanet vinyeti + cubugu
 *
 * Tahsis kurali: kare basina Path/Brush/Liste olusturulmaz. Boyuta bagli
 * fircalar [FircaOnbellegi]'nde, parcaciklar [OrtamParcaclari]'nda onceden
 * hazirlanir.
 */
object Sahne {

    /** Mangal konumlari — her karede liste olusturmamak icin sabit. */
    private val MANGALLAR = floatArrayOf(0.06f, 0.94f)

    /** Karartma katmaninin sabit renk duraklari. */
    private val KARARTMA_DURAKLARI = arrayOf(
        0.00f to Color.Black.copy(alpha = 0.10f),
        0.30f to Color.Black.copy(alpha = 0.16f),
        0.55f to Color.Black.copy(alpha = 0.36f),
        0.78f to Color.Black.copy(alpha = 0.52f),
        1.00f to Color.Black.copy(alpha = 0.62f),
    )

    /** Karartma fircasi: boyuttan bagimsiz, bir kez olusturulur. */
    private val KARARTMA: Brush = Brush.verticalGradient(colorStops = KARARTMA_DURAKLARI)

    fun ciz(k: DrawScope, g: SahneGirdisi) = with(k) {
        val motor = g.motor ?: return
        if (g.ekranGen <= 0f || g.ekranYuk <= 0f) return

        val geo = SahneGeometri(g.ekranGen, g.ekranYuk)
        val bantPozisyon = ArkaPlanSistemi.bantPozisyonu(g.kat)

        // 1) Arka plan (crossfade + parallax)
        arkaplan(this, g)

        // 2) Ufuk isigi
        ufukIsigi(this, g, geo)

        // 3) Gokyuzu animasyonu
        gokyuzu(this, g, geo)

        // 4) Ortam
        ortam(this, g, geo, bantPozisyon)

        // 5) Kule
        if (motor.faz != Faz.HAZIR) {
            kule(this, g, geo, motor)
        }

        // 6) Gezinen blok
        if (motor.geziniyor && motor.bloklar.isNotEmpty()) {
            gezinen(this, g, geo, motor)
        }

        // 7) Vurus efektleri
        efektler(this, geo, motor)

        // 8) Lanet
        lanet(this, geo, motor)
    }

    // -----------------------------------------------------------------------
    // 1) Arka plan
    // -----------------------------------------------------------------------

    /**
     * Alt bandi tam opak, ust bandi [SahneGirdisi.gecisAlfa] ile bindirir.
     *
     * Parallax: gorsel cover-fit * [ArkaPlanSistemi.BUYUTME] olceginde
     * cizilir; kat ilerledikce asagi kayar. Kayma, tasan payi asmaz.
     */
    private fun arkaplan(k: DrawScope, g: SahneGirdisi) = with(k) {
        val gen = size.width
        val yuk = size.height
        val gecis = g.gecis

        // Kayma payi: gorselin en-boy orani ile tasan dikey miktar
        val oran = g.altGorsel?.let { it.height.toFloat() / it.width.toFloat() }
            ?: (yuk / gen)
        val gorselYuk = gen * oran
        val tasma = ArkaPlanSistemi.tasmaPayi(yuk, gorselYuk, ArkaPlanSistemi.BUYUTME)
        val kayma = if (g.animasyonAcik) {
            ArkaPlanSistemi.kaymaMiktari(g.kaymaKat, tasma)
        } else {
            0f
        }

        // Alt bant (tam opak)
        cizBant(k, g.altGorsel, BantFircalari.gradyan(gecis.alt), gen, yuk, kayma, 1f)

        // Ust bant (surekli crossfade)
        if (gecis.alfa > 0.004f) {
            cizBant(
                k, g.ustGorsel, BantFircalari.gradyan(gecis.ust),
                gen, yuk, kayma, gecis.alfa
            )
        }

        // Okunurluk karartmasi (sabit firca, tahsis yok)
        drawRect(brush = KARARTMA)
    }

    /**
     * Tek bir bandi cizer. Gorsel varsa gorsel, yoksa gradyan.
     *
     * @param alfa 0..1 bindirme opakligi
     */
    private fun cizBant(
        k: DrawScope,
        gorsel: ImageBitmap?,
        gradyan: Brush,
        gen: Float,
        yuk: Float,
        kayma: Float,
        alfa: Float,
    ) = with(k) {
        if (gorsel != null) {
            val gw = gorsel.width.toFloat()
            val gh = gorsel.height.toFloat()
            // cover-fit
            val coverOlcek = maxOf(gen / gw, yuk / gh)
            val olcek = coverOlcek * ArkaPlanSistemi.BUYUTME
            val dw = gw * olcek
            val dh = gh * olcek
            // Ortalanmis cizim + asagi kayma.
            // dstOffset.y araligi: [-(dh-yuk)/2 , 0] — bosluk olusmaz.
            val ustSinir = -(dh - yuk) / 2f
            val dy = (ustSinir + kayma).coerceIn(ustSinir, 0f)
            val dx = -(dw - gen) / 2f

            drawImage(
                image = gorsel,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(gorsel.width, gorsel.height),
                dstOffset = IntOffset(dx.toInt(), dy.toInt()),
                dstSize = IntSize(dw.toInt().coerceAtLeast(1), dh.toInt().coerceAtLeast(1)),
                alpha = alfa,
                filterQuality = FilterQuality.Low,
            )
        } else {
            // Gorsel yok: prosedurel gradyan (mevcut davranis, degismedi)
            drawRect(brush = gradyan, alpha = alfa)
        }
    }

    // -----------------------------------------------------------------------
    // 2) Ufuk isigi
    // -----------------------------------------------------------------------
    private fun ufukIsigi(
        k: DrawScope,
        g: SahneGirdisi,
        geo: SahneGeometri,
    ) = with(k) {
        val nefes = if (g.animasyonAcik) Ortam.nefes(g.zaman) else 0.5f
        // Firca onbellekten (boyut degismedikce yeniden kurulmaz)
        val b = g.fircalar.ufuk(g.ekranGen, g.ekranYuk) ?: return@with
        drawRect(brush = b, alpha = 0.24f + nefes * 0.18f)
    }

    // -----------------------------------------------------------------------
    // 3) Gokyuzu
    // -----------------------------------------------------------------------
    private fun gokyuzu(
        k: DrawScope,
        g: SahneGirdisi,
        geo: SahneGeometri,
    ) = with(k) {
        val alfa = Gokyuzu.bantAlfa(g.kat)
        if (alfa <= 0f) return@with

        for (y in g.yildizlar) {
            val r = 0.7f + y[2] * 2.1f
            val titre = Gokyuzu.titresim(g.zaman, y[3])
            val a = ((0.12f + y[3] * 0.55f) * alfa * (0.6f + titre * 0.8f))
                .coerceIn(0f, 1f)
            drawCircle(
                color = Color.White.copy(alpha = a),
                radius = r,
                center = Offset(y[0] * size.width, y[1] * geo.tabanY * 0.62f)
            )
        }

        Gokyuzu.kayanYildiz(g.zaman, 0.7f)?.let { ky ->
            val t = ky.ilerleme(g.zaman)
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
        g: SahneGirdisi,
        geo: SahneGeometri,
        bantPozisyon: Float,
    ) = with(k) {
        // Mangal kivilcimlari — iki alt kose
        var mi = 0
        while (mi < MANGALLAR.size) {
            val mx = MANGALLAR[mi]
            var i = 0
            while (i < 3) {
                val faz = (g.zaman + i * 0.5f + mi * 0.25f) % Ortam.KIVILCIM_OMUR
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
                i++
            }
            mi++
        }

        // Oyun ici bocekler (mevcut davranis korunuyor)
        val bocekA = Ortam.bocekAlfa(g.kat)
        if (bocekA > 0f) {
            var i = 0
            while (i < 7) {
                val tohum = i * 0.143f
                val p = Ortam.bocekParlaklik(g.zaman, tohum) * bocekA * 0.8f
                if (p > 0.05f) {
                    val bx = Ortam.bocekX(g.zaman, tohum) * size.width
                    val by = geo.tabanY *
                        (0.28f + kotlin.math.sin(g.zaman * 0.3f + tohum * 6.28f) * 0.14f)
                    drawCircle(Color(0xFFFFE88A).copy(alpha = p * 0.22f), 5.5f, Offset(bx, by))
                    drawCircle(Color(0xFFFFE88A).copy(alpha = p), 2f, Offset(bx, by))
                }
                i++
            }
        }

        // Atmosfer parcaciklari (toz, kus, ates bocegi, yildiz, huzme)
        g.ortam?.ciz(
            k = this,
            gen = size.width,
            yuk = size.height,
            bantPozisyon = bantPozisyon,
            zaman = g.zaman,
            aciMod = !g.animasyonAcik,
        )
    }

    // -----------------------------------------------------------------------
    // 5) Kule
    // -----------------------------------------------------------------------
    private fun kule(
        k: DrawScope,
        g: SahneGirdisi,
        geo: SahneGeometri,
        motor: OyunMotoru,
    ) = with(k) {
        val bantIndex = BantPaleti.index(g.kat)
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
                renk = if (b.altin) Color(0xFFFFC542)
                       else BantPaleti.blokTonu(bantIndex, b.kat),
                kat = b.kat,
                catlak = catlak,
                altin = b.altin,
                zaman = g.zaman,
                doku = g.dokular[yuzey],
                ustYuz = geo.ustYuz,
            )
        }
    }

    // -----------------------------------------------------------------------
    // 6) Gezinen blok + kilavuz
    // -----------------------------------------------------------------------
    private fun gezinen(
        k: DrawScope,
        g: SahneGirdisi,
        geo: SahneGeometri,
        motor: OyunMotoru,
    ) = with(k) {
        val blokSayisi = motor.bloklar.size
        val yer = geo.gezinenBlok(blokSayisi, motor.kameraSatir)
        val sol = geo.x(motor.aktifX)
        val gen = geo.gen(motor.aktifGenislik)

        val yBas = geo.kilavuzBas(blokSayisi, motor.kameraSatir)
        val ySon = geo.kilavuzSon(blokSayisi, motor.kameraSatir)

        if (ySon > yBas + 2f) {
            val hedef = motor.bloklar.last()
            val hedefSol = geo.x(hedef.x)
            val hedefSag = geo.x(hedef.x + hedef.genislik)

            // Iki kilavuz cizgisi (sol / sag)
            var c = 0
            while (c < 2) {
                val x = if (c == 0) sol else sol + gen
                val hx = if (c == 0) hedefSol else hedefSag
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
                drawCircle(
                    color = Color(0xFFFFD060).copy(alpha = 0.6f),
                    radius = 3f,
                    center = Offset(hx, ySon),
                )
                c++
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
            zaman = g.zaman,
            doku = g.dokular[yuzey],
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
                    size = Size(yari * 2f * (1f + t * 0.5f), geo.bh * (1f + t * 0.4f)),
                    style = Stroke(width = 4f * (1f - t) + 1f),
                )

                EfektTuru.ALTIN -> drawRect(
                    color = Color(0xFFFFF3C4).copy(alpha = (1f - t) * 0.95f),
                    topLeft = Offset(
                        merkezX - yari * (1f + t * 0.8f),
                        merkezY - geo.bh * 0.5f * (1f + t * 0.6f)
                    ),
                    size = Size(yari * 2f * (1f + t * 0.8f), geo.bh * (1f + t * 0.6f)),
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
            drawRect(
                color = Color(0xFFFFF0C0).copy(alpha = 0.35f),
                topLeft = Offset(cx, cy),
                size = Size(cg, ch),
                style = Stroke(width = 1.5f),
            )
        }
    }
}
