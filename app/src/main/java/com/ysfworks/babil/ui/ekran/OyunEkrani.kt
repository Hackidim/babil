package com.ysfworks.babil.ui.ekran

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.ui.AltinButon
import com.ysfworks.babil.ui.AltinRozet
import com.ysfworks.babil.ui.BuyukSkor
import com.ysfworks.babil.ui.CamYuzey
import com.ysfworks.babil.ui.DikeyBosluk
import com.ysfworks.babil.ui.CizgiliButon
import com.ysfworks.babil.ui.IstatistikSatiri
import com.ysfworks.babil.ui.cizim.BantPaleti
import com.ysfworks.babil.ui.cizim.Gokyuzu
import com.ysfworks.babil.ui.cizim.Ortam
import com.ysfworks.babil.ui.cizim.BlokGorselleri
import com.ysfworks.babil.ui.cizim.bantGorseli
import com.ysfworks.babil.ui.cizim.blokDokulari
import com.ysfworks.babil.ui.cizim.blok
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Ham
import com.ysfworks.babil.ui.theme.Kose
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı
import kotlin.math.min

import com.ysfworks.babil.BitisSebebi
import com.ysfworks.babil.Faz
import com.ysfworks.babil.EfektTuru
import com.ysfworks.babil.OyunMotoru
import com.ysfworks.babil.Ses
import com.ysfworks.babil.SkorKaydi
import com.ysfworks.babil.ui.PikselBaslik
import com.ysfworks.babil.ui.PikselCubuk
import com.ysfworks.babil.ui.PikselSkor
import com.ysfworks.babil.ui.theme.Anim
import kotlin.random.Random

// ---------------------------------------------------------------------------
// Ekran
// ---------------------------------------------------------------------------

@Composable
fun OyunEkrani(
    motor: OyunMotoru,
    ses: Ses,
    kayit: SkorKaydi,
    onDuraklat: () -> Unit,
    onBitis: () -> Unit,
) {

    val kare = remember { mutableIntStateOf(0) }
    var skor by remember { mutableIntStateOf(0) }
    var kombo by remember { mutableIntStateOf(0) }
    var kat by remember { mutableIntStateOf(0) }
    var faz by remember { mutableStateOf(Faz.HAZIR) }
    var lanetAktif by remember { mutableStateOf(false) }
    var rekor by remember { mutableIntStateOf(kayit.rekor) }
    var enIyiKat by remember { mutableIntStateOf(kayit.enIyiKat) }
    var yeniRekor by remember { mutableStateOf(false) }
    var bitisSebebi by remember { mutableStateOf(BitisSebebi.YOK) }
    var bildirildi by remember { mutableStateOf(false) }

    val yildizlar = remember {
        val r = Random(11)
        List(110) {
            floatArrayOf(r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat())
        }
    }

    DisposableEffect(Unit) { onDispose { ses.birak() } }

    LaunchedEffect(Unit) {
        var onceki = 0L
        while (true) {
            withFrameNanos { simdi ->
                val dt = if (onceki == 0L) 0f else (simdi - onceki) / 1_000_000_000f
                onceki = simdi
                motor.guncelle(dt)
                kare.intValue++

                if (motor.skor != skor) skor = motor.skor
                if (motor.kombo != kombo) {
                    val eskiKombo = kombo
                    kombo = motor.kombo
                    if (kombo > eskiKombo && kombo >= 2) ses.kombo(kombo)
                }
                val k = motor.bloklar.size - 1
                if (k != kat) kat = k
                if (motor.lanetAktif != lanetAktif) lanetAktif = motor.lanetAktif

                if (motor.faz != faz) {
                    faz = motor.faz
                    if (faz == Faz.BITTI) {
                        bitisSebebi = motor.bitisSebebi
                        ses.cokus()
                        if (!bildirildi) {
                            bildirildi = true
                            onBitis()
                        }
                    }
                    if (faz == Faz.HAZIR) {
                        yeniRekor = false
                        bitisSebebi = BitisSebebi.YOK
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Renk.zemin)
            .pointerInput(Unit) {
                detectTapGestures {
                    if (motor.faz == Faz.BITTI) return@detectTapGestures
                    val oncekiFaz = motor.faz
                    motor.dokun()

                    if (oncekiFaz == Faz.HAZIR) {
                        ses.basla()
                        return@detectTapGestures
                    }
                    if (motor.faz != Faz.BITTI) {
                        when (motor.efektler.lastOrNull()?.tur) {
                            EfektTuru.MUKEMMEL -> ses.mukemmel()
                            EfektTuru.ALTIN -> ses.altin()
                            else -> ses.vurus()
                        }
                    }
                }
            }
    ) {
        // Bant gorseli: her kat degisiminde yeniden yuklenir
        val gorselIndex = BantPaleti.index(
            (motor.bloklar.size - 1).coerceAtLeast(0)
        )
        val bantGorsel = bantGorseli(gorselIndex)
        val dokular = blokDokulari()

        Canvas(Modifier.fillMaxSize()) {
            @Suppress("UNUSED_EXPRESSION") kare.intValue
            SahneCizimi.ciz(this, motor, yildizlar, bantGorsel, dokular)
        }

        // --- Oyun ici HUD: sadece oynarken ---
        if (faz == Faz.OYNANIYOR) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = Bosluk.xl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BuyukSkor(skor)
                DikeyBosluk(Bosluk.xs)
                Text(
                    text = "${kat + 1}. KAT",
                    fontSize = Yazı.skorKucuk,
                    fontWeight = FontWeight.SemiBold,
                    color = Renk.metinIkincil,
                    letterSpacing = Yazı.ortaAralik
                )
            }

            // kombo etiketi
            if (kombo >= 2) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 190.dp)
                        .clip(RoundedCornerShape(Kose.pill))
                        .background(Ham.Altin01.copy(alpha = 0.10f))
                        .padding(horizontal = Bosluk.m, vertical = Bosluk.xs),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "KOMBO x$kombo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Renk.vurguParlak,
                        letterSpacing = Yazı.ortaAralik
                    )
                }
            }
        }

    }
}

// ---------------------------------------------------------------------------
// Cizim
// ---------------------------------------------------------------------------

private object SahneCizimi {

    fun ciz(
        k: DrawScope,
        motor: OyunMotoru,
        yildizlar: List<FloatArray>,
        bantGorsel: androidx.compose.ui.graphics.ImageBitmap? = null,
        dokular: Map<BlokGorselleri.Yuzey, androidx.compose.ui.graphics.ImageBitmap> = emptyMap(),
    ) = with(k) {
        val w = size.width
        val h = size.height
        val bh = h / OyunMotoru.GORUNEN_SATIR
        val tabanY = h * 0.96f
        val olcekX = w / OyunMotoru.SANAL_GENISLIK
        val zaman = (System.nanoTime() % 1_000_000_000L) / 1_000_000_000f

        // Gokyuzu: AI uretilen gorsel varsa onu ciz (cover fit),
        // yoksa prosedurel gradyana dus.
        val simdikiKat = (motor.bloklar.size - 1).coerceAtLeast(0)
        val bantIndex = BantPaleti.index(simdikiKat)
        val bant = BantPaleti.gecisli(simdikiKat)

        if (bantGorsel != null) {
            // Cover: orani bozmadan doldur, fazlasini ortadan kirp
            val gw = bantGorsel.width.toFloat()
            val gh = bantGorsel.height.toFloat()
            val olcek = maxOf(w / gw, h / gh)
            val dw = gw * olcek
            val dh = gh * olcek
            drawImage(
                image = bantGorsel,
                srcOffset = androidx.compose.ui.unit.IntOffset.Zero,
                srcSize = androidx.compose.ui.unit.IntSize(
                    bantGorsel.width,
                    bantGorsel.height
                ),
                dstOffset = androidx.compose.ui.unit.IntOffset(
                    ((w - dw) / 2f).toInt(),
                    ((h - dh) / 2f).toInt()
                ),
                dstSize = androidx.compose.ui.unit.IntSize(
                    dw.toInt(),
                    dh.toInt()
                ),
                filterQuality = androidx.compose.ui.graphics.FilterQuality.Low,
            )
            // Okunurluk: ust kisim hafif, alt kisim (kule bolgesi) belirgin karartilir
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Black.copy(alpha = 0.16f),
                        0.35f to Color.Black.copy(alpha = 0.22f),
                        0.62f to Color.Black.copy(alpha = 0.40f),
                        1.00f to Color.Black.copy(alpha = 0.58f),
                    )
                )
            )
        } else {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        bant.gokyuzu,
                        bant.ufuk,
                        bant.zemin,
                        bant.zemin,
                    )
                )
            )
        }

        // Ufuk isigi: nefes alir (4.2 sn dongu) — sahneye yasam hissi
        val nefes = Ortam.nefes(zaman)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    bant.ufuk.copy(alpha = 0.22f + nefes * 0.20f),
                    Color.Transparent,
                ),
                center = Offset(w / 2f, tabanY),
                radius = w * (0.78f + nefes * 0.14f),
            )
        )

        // --- Yildizlar: yalnizca gece bantlarinda, hafifce titresir
        val yildizAlfa = Gokyuzu.bantAlfa(simdikiKat)
        if (yildizAlfa > 0f) {
            for (y in yildizlar) {
                val r = 0.7f + y[2] * 2.1f
                // Tohum = yildizin kimligi; her biri farkli fazda titrer
                val titre = Gokyuzu.titresim(zaman, y[3])
                val alfa = (0.10f + y[3] * 0.52f) * yildizAlfa * (0.65f + titre * 0.7f)
                drawCircle(
                    color = Color.White.copy(alpha = alfa.coerceIn(0f, 1f)),
                    radius = r,
                    center = Offset(y[0] * w, y[1] * h * 0.80f)
                )
            }

            // --- Kayan yildiz: ara sira ekrani capraz gecer
            Gokyuzu.kayanYildiz(zaman, 0.7f)?.let { k ->
                val t = k.ilerleme(zaman)
                val alfa = (1f - kotlin.math.abs(t - 0.5f) * 2f).coerceIn(0f, 1f)
                val basX = -w * 0.1f + t * w * 1.2f
                val basY = h * 0.10f + t * h * 0.22f * k.egim
                val uzunluk = w * 0.16f
                // Kuyruk: ince cizgi
                drawLine(
                    color = Color.White.copy(alpha = alfa * 0.55f * yildizAlfa),
                    start = Offset(basX, basY),
                    end = Offset(basX - uzunluk, basY - uzunluk * k.egim),
                    strokeWidth = 2.2f
                )
                // Bas: parlak nokta
                drawCircle(
                    color = Color.White.copy(alpha = alfa * 0.95f * yildizAlfa),
                    radius = 2.6f,
                    center = Offset(basX, basY)
                )
            }
        }

        // Taban isigi (kule ayagi)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Ham.Altin00.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(w / 2f, h * 0.93f),
                radius = w * 0.62f
            )
        )

        // Lanet vinyeti
        if (motor.lanet > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Ham.Tehlike.copy(alpha = 0.34f * motor.lanet)
                    ),
                    center = Offset(w / 2f, h * 0.70f),
                    radius = h * 0.78f
                )
            )
        }

        // --- Ortam efektleri: mangal kivilcimi (alt kose), ates bocegi, toz
        cizOrtam(this, w, h, zaman, simdikiKat)

        // Menude kule cizilmez (MenuIcerik kendi zigguratini cizer).
        if (motor.faz == Faz.HAZIR) return@with

        // Kule
        val bas = (motor.kameraSatir - 1.5f).toInt().coerceAtLeast(0)
        for (i in bas until motor.bloklar.size) {
            val b = motor.bloklar[i]
            val alt = tabanY - (b.kat - motor.kameraSatir) * bh
            val ust = alt - bh
            if (alt < -bh) continue
            if (ust > h + bh) break

            var catlak = 0f
            if (motor.lanetAktif && motor.bloklar.isNotEmpty()) {
                catlak = (motor.lanet * (1.25f - i.toFloat() / motor.bloklar.size))
                    .coerceIn(0f, 1f)
            }

            val bant = BantPaleti.index(b.kat)
            val yuzey = if (b.altin) BlokGorselleri.Yuzey.ALTIN
                        else BlokGorselleri.yuzey(bant, b.kat)
            blok(
                sol = b.x * olcekX,
                ust = ust,
                gen = b.genislik * olcekX,
                yuk = bh,
                renk = if (b.altin) Renk.vurgu else BantPaleti.blokTonu(bant, b.kat),
                kat = b.kat,
                catlak = catlak,
                altin = b.altin,
                zaman = zaman,
                doku = dokular[yuzey],
            )
        }

        // Gezinen blok
        if (motor.geziniyor && motor.bloklar.isNotEmpty()) {
            val ustKat = motor.bloklar.size
            // Gezinen blok, birakildiginda alacagi katın tam uzerinde durmali.
            val alt = tabanY - (ustKat - motor.kameraSatir) * bh
            val ust = alt - bh
            val sol = motor.aktifX * olcekX
            val gen = motor.aktifGenislik * olcekX

            val hedef = motor.bloklar.last()

            // Kilavuz cizgileri: gezinen blogun kenarlarindan hedefe
            // Gezinen blogun alt kenarindan, kulenin en ust blogunun
            // ust kenarina kadar ince kilavuz cizgileri.
            val yBas = ust + bh
            val ySon = tabanY - (ustKat - 1 - motor.kameraSatir) * bh
            if (ySon > yBas + 2f) {
                for (x in listOf(sol, sol + gen)) {
                    var y = yBas
                    while (y < ySon) {
                        val bitis = min(y + 7f, ySon)
                        drawLine(
                            color = Ham.Altin03.copy(alpha = 0.42f),
                            start = Offset(x, y),
                            end = Offset(x, bitis),
                            strokeWidth = 1.8f
                        )
                        y += 13f
                    }
                }
            }

            val bant2 = BantPaleti.index(ustKat)
            val yuzey2 = if (motor.aktifAltin) BlokGorselleri.Yuzey.ALTIN
                         else BlokGorselleri.yuzey(bant2, ustKat)
            blok(
                sol = sol,
                ust = ust,
                gen = gen,
                yuk = bh,
                renk = if (motor.aktifAltin) Renk.vurgu
                       else BantPaleti.blokTonu(bant2, ustKat),
                kat = ustKat,
                catlak = 0f,
                altin = motor.aktifAltin,
                zaman = zaman,
                doku = dokular[yuzey2],
            )
        }

        // Efektler
        for (e in motor.efektler) {
            val t = (e.yas / 0.55f).coerceIn(0f, 1f)
            val alt = tabanY - (e.kat - motor.kameraSatir) * bh
            val merkez = Offset(e.x * olcekX, alt - bh / 2f)
            val yari = (e.genislik * olcekX) / 2f

            when (e.tur) {
                EfektTuru.MUKEMMEL -> drawRoundRect(
                    color = Color.White.copy(alpha = (1 - t) * 0.92f),
                    topLeft = Offset(
                        merkez.x - yari * (1 + t * 0.55f),
                        merkez.y - bh * 0.5f * (1 + t * 0.5f)
                    ),
                    size = Size(
                        yari * 2f * (1 + t * 0.55f),
                        bh * (1 + t * 0.5f)
                    ),
                    cornerRadius = CornerRadius(bh * 0.3f, bh * 0.3f),
                    style = Stroke(width = 4f * (1 - t) + 1f)
                )

                EfektTuru.ALTIN -> drawRoundRect(
                    color = Ham.Altin03.copy(alpha = (1 - t) * 0.95f),
                    topLeft = Offset(
                        merkez.x - yari * (1 + t * 0.9f),
                        merkez.y - bh * 0.5f * (1 + t * 0.7f)
                    ),
                    size = Size(
                        yari * 2f * (1 + t * 0.9f),
                        bh * (1 + t * 0.7f)
                    ),
                    cornerRadius = CornerRadius(bh * 0.3f, bh * 0.3f),
                    style = Stroke(width = 5f * (1 - t) + 1f)
                )

                EfektTuru.KESIK -> drawLine(
                    color = Ham.TehlikeAcik.copy(alpha = (1 - t) * 0.85f),
                    start = Offset(merkez.x - yari * (1 + t), merkez.y),
                    end = Offset(merkez.x + yari * (1 + t), merkez.y),
                    strokeWidth = 4f * (1 - t) + 1f
                )
            }
        }

        // Lanet cubugu
        if (motor.lanetAktif) {
            val cg = w * 0.64f
            val cx = (w - cg) / 2f
            val cy = h - 44f
            val ch = 7f
            val r = CornerRadius(ch / 2f, ch / 2f)

            drawRoundRect(
                color = Color.White.copy(alpha = 0.12f),
                topLeft = Offset(cx, cy),
                size = Size(cg, ch),
                cornerRadius = r
            )
            val dolu = (cg * motor.lanet).coerceAtLeast(ch)
            drawRoundRect(
                color = if (motor.lanet > 0.65f) Ham.Tehlike else Ham.Uyari,
                topLeft = Offset(cx, cy),
                size = Size(min(dolu, cg), ch),
                cornerRadius = r
            )
        }
    }


    /** Mangal kivilcimi, ates bocegi ve ucus toz. */
    private fun cizOrtam(
        k: DrawScope,
        w: Float,
        h: Float,
        zaman: Float,
        kat: Int,
    ) = with(k) {
        // --- Mangal kivilcimlari: iki alt koseden yukselir
        listOf(0.07f, 0.93f).forEachIndexed { mi, mx ->
            repeat(4) { i ->
                val faz = (zaman + i * 0.45f + mi * 0.22f) % Ortam.KIVILCIM_OMUR
                val alfa = Ortam.kivilcimAlfa(faz)
                if (alfa > 0.02f) {
                    val n = Ortam.kivilcim(0.86f, faz, i * 0.37f + mi * 0.5f)
                    val px = w * mx + (n.x - 0.5f) * w * 0.10f
                    drawCircle(
                        color = Color(0xFFFFB347).copy(alpha = alfa * 0.85f),
                        radius = 2.0f + alfa * 1.6f,
                        center = Offset(px, h * n.y)
                    )
                }
            }
        }

        // --- Ates bocekleri: yalnizca gece
        val bocekAlfa = Ortam.bocekAlfa(kat)
        if (bocekAlfa > 0f) {
            repeat(9) { i ->
                val tohum = i * 0.137f
                val parlak = Ortam.bocekParlaklik(zaman, tohum)
                val bx = Ortam.bocekX(zaman, tohum)
                val by = 0.30f + kotlin.math.sin(zaman * 0.31f + tohum * 6.28f) * 0.16f
                val a = parlak * bocekAlfa * 0.85f
                if (a > 0.05f) {
                    drawCircle(
                        color = Color(0xFFFFE88A).copy(alpha = a * 0.25f),
                        radius = 6f,
                        center = Offset(w * bx, h * by)
                    )
                    drawCircle(
                        color = Color(0xFFFFE88A).copy(alpha = a),
                        radius = 2.2f,
                        center = Offset(w * bx, h * by)
                    )
                }
            }
        }

        // --- Ucus toz
        repeat(Ortam.tozYogunlugu(kat)) { i ->
            val tohum = i * 0.0917f
            val tx = (tohum + kotlin.math.sin(zaman * 0.11f + tohum * 6.28f) * 0.06f)
                .mod(1f)
            val ty = ((tohum * 1.7f + zaman * 0.012f) % 1f)
            val a = 0.10f + (kotlin.math.sin(zaman * 0.7f + tohum * 12f) * 0.5f + 0.5f) * 0.22f
            drawCircle(
                color = Color(0xFFFFF0C0).copy(alpha = a),
                radius = 1.1f + tohum * 0.9f,
                center = Offset(w * tx, h * ty)
            )
        }
    }

}
