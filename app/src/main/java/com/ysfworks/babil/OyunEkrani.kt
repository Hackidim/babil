package com.ysfworks.babil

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
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Ham
import com.ysfworks.babil.ui.theme.Kose
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı
import kotlin.math.min
import kotlin.random.Random

// ---------------------------------------------------------------------------
// Ekran
// ---------------------------------------------------------------------------

@Composable
fun OyunEkrani(kayit: SkorKaydi) {
    val motor = remember { OyunMotoru() }
    val baglam = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val ses = remember { Ses(baglam) }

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
                        yeniRekor = kayit.kaydet(motor.skor, motor.bloklar.size - 1)
                        rekor = kayit.rekor
                        enIyiKat = kayit.enIyiKat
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
        Canvas(Modifier.fillMaxSize()) {
            @Suppress("UNUSED_EXPRESSION") kare.intValue
            SahneCizimi.ciz(this, motor, yildizlar)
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

        // --- Menu ---
        if (faz == Faz.HAZIR) {
            MenuIcerik(
                rekor = rekor,
                enIyiKat = enIyiKat,
                onBasla = {
                    motor.basla()
                    ses.basla()
                }
            )
        }

        // --- Oyun sonu ---
        if (faz == Faz.BITTI) {
            BitisIcerik(
                skor = skor,
                kat = kat,
                rekor = rekor,
                yeniRekor = yeniRekor,
                sebep = bitisSebebi,
                onTekrar = {
                    motor.basla()
                    ses.basla()
                },
                onMenu = { motor.sifirla() }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Menu
// ---------------------------------------------------------------------------

@Composable
private fun MenuIcerik(rekor: Int, enIyiKat: Int, onBasla: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        // Arka plan: soluk altin ziggurat silueti.
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val taban = h * 1.005f
            val katYuk = h * 0.042f

            // Taban isigi
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Ham.Altin00.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w / 2f, taban),
                    radius = w * 0.85f
                )
            )

            // 5 kademeli ziggurat
            val kademeler = listOf(
                0.52f to 0,      // genislik orani, kademe
                0.44f to 1,
                0.36f to 2,
                0.28f to 3,
                0.20f to 4,
            )
            for ((oran, i) in kademeler) {
                val gen = w * oran
                val sol = (w - gen) / 2f
                val alt = taban - i * katYuk
                val ust = alt - katYuk
                drawRoundRect(
                    color = Ham.Altin00.copy(alpha = 0.26f - i * 0.020f),
                    topLeft = Offset(sol, ust),
                    size = Size(gen, katYuk),
                    cornerRadius = CornerRadius(katYuk * 0.18f, katYuk * 0.18f)
                )
                // ust isik
                drawRoundRect(
                    color = Ham.Altin03.copy(alpha = 0.16f - i * 0.014f),
                    topLeft = Offset(sol, ust),
                    size = Size(gen, katYuk * 0.22f),
                    cornerRadius = CornerRadius(katYuk * 0.10f, katYuk * 0.10f)
                )
            }
        }

        // Ziggurati yumusat ve yazilardan uzaklastir.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Renk.zemin.copy(alpha = 0.30f),
                            0.55f to Renk.zemin.copy(alpha = 0.42f),
                            0.78f to Renk.zemin.copy(alpha = 0.78f),
                            1.00f to Renk.zemin.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = Bosluk.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.9f))

            // Baslik
            Text(
                text = "BABİL",
                fontFamily = com.ysfworks.babil.ui.theme.Fontlar.Baslik,
                fontSize = 58.sp,
                fontWeight = FontWeight.Black,
                color = Renk.vurgu,
                letterSpacing = Yazı.genisAralik,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Ham.Altin00.copy(alpha = 0.85f),
                        offset = Offset(0f, 0f),
                        blurRadius = 34f
                    )
                )
            )
            DikeyBosluk(Bosluk.s)
            Text(
                text = "Kule çökmeden ne kadar yükseğe?",
                fontFamily = com.ysfworks.babil.ui.theme.Fontlar.Govde,
                fontSize = Yazı.altBaslik,
                fontWeight = FontWeight.Normal,
                color = Renk.metinIkincil
            )

            Spacer(Modifier.weight(1.45f))

            // Ana eylem
            AltinButon(
                metin = "BAŞLA",
                onClick = onBasla,
                modifier = Modifier.fillMaxWidth(0.68f)
            )

            DikeyBosluk(Bosluk.xxl)

            // Istatistik karti
            CamYuzey(modifier = Modifier.fillMaxWidth(0.86f)) {
                Column(
                    modifier = Modifier.padding(horizontal = Bosluk.l, vertical = Bosluk.s),
                    verticalArrangement = Arrangement.spacedBy(Bosluk.xs)
                ) {
                    IstatistikSatiri(
                        etiket = "En iyi skor",
                        deger = if (rekor > 0) rekor.toString() else "—",
                        modifier = Modifier.padding(vertical = Bosluk.m)
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Renk.cizgi)
                    )
                    IstatistikSatiri(
                        etiket = "En yüksek kule",
                        deger = if (enIyiKat > 0) "$enIyiKat kat" else "—",
                        modifier = Modifier.padding(vertical = Bosluk.m)
                    )
                }
            }

            Spacer(Modifier.weight(0.75f))

            Text(
                text = "Dokun ve bloğu bırak.\nTam üstüne oturtursan genişlik korunur.",
                fontFamily = com.ysfworks.babil.ui.theme.Fontlar.Govde,
                fontSize = Yazı.ipucu,
                color = Renk.metinSoluk,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 19.sp
            )

            Spacer(Modifier.weight(0.35f))
        }
    }
}

// ---------------------------------------------------------------------------
// Oyun sonu
// ---------------------------------------------------------------------------

@Composable
private fun BitisIcerik(
    skor: Int,
    kat: Int,
    rekor: Int,
    yeniRekor: Boolean,
    sebep: BitisSebebi,
    onTekrar: () -> Unit,
    onMenu: () -> Unit
) {
    val baslik = when (sebep) {
        BitisSebebi.COKUS -> "Kule çöktü"
        BitisSebebi.KUCUK -> "Blok bitti"
        BitisSebebi.ISKA -> "Boşluğa düştü"
        BitisSebebi.YOK -> "Oyun bitti"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE00B0616)),
        contentAlignment = Alignment.Center
    ) {
        CamYuzey(
            modifier = Modifier.fillMaxWidth(0.86f),
            yaricap = Kose.xl,
            dolgu = Renk.yuzey.copy(alpha = 0.97f)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = Bosluk.xl,
                    vertical = Bosluk.xl
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = baslik,
                    fontSize = Yazı.kartBaslik,
                    fontWeight = FontWeight.Black,
                    color = Renk.tehlikeMetin
                )

                DikeyBosluk(Bosluk.l)

                BuyukSkor(skor, boyut = Yazı.kartSkor)
                DikeyBosluk(Bosluk.xxs)
                Text(
                    text = "$kat kat",
                    fontSize = Yazı.kartAlt,
                    color = Renk.metinIkincil
                )

                DikeyBosluk(Bosluk.l)

                if (yeniRekor) {
                    AltinRozet("YENİ REKOR!")
                } else {
                    Text(
                        text = "Rekor: $rekor",
                        fontSize = Yazı.etiket,
                        fontWeight = FontWeight.SemiBold,
                        color = Renk.metinSoluk
                    )
                }

                DikeyBosluk(Bosluk.xl)

                AltinButon(
                    metin = "TEKRAR OYNA",
                    onClick = onTekrar,
                    modifier = Modifier.fillMaxWidth(),
                    yukseklik = 56.dp
                )

                DikeyBosluk(Bosluk.s)

                CizgiliButon(
                    metin = "MENÜ",
                    onClick = onMenu,
                    modifier = Modifier.fillMaxWidth(),
                    yukseklik = 50.dp
                )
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
        yildizlar: List<FloatArray>
    ) = with(k) {
        val w = size.width
        val h = size.height
        val bh = h / OyunMotoru.GORUNEN_SATIR
        val tabanY = h * 0.82f
        val olcekX = w / OyunMotoru.SANAL_GENISLIK
        val zaman = (System.nanoTime() % 1_000_000_000L) / 1_000_000_000f

        // Gokyuzu
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Ham.Gece00,
                    Ham.Gece01,
                    Ham.Gece03,
                    Color(0xFF3A1A3C)
                )
            )
        )

        // Yildizlar
        for (y in yildizlar) {
            val r = 0.7f + y[2] * 2.1f
            val alfa = 0.10f + y[3] * 0.52f
            drawCircle(
                color = Color.White.copy(alpha = alfa),
                radius = r,
                center = Offset(y[0] * w, y[1] * h * 0.80f)
            )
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

            blok(
                sol = b.x * olcekX,
                ust = ust,
                gen = b.genislik * olcekX,
                yuk = bh,
                renk = if (b.altin) Renk.vurgu else Renk.blok(b.kat),
                altin = b.altin,
                catlak = catlak,
                zaman = zaman,
                parilti = b.altin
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

            blok(
                sol = sol,
                ust = ust,
                gen = gen,
                yuk = bh,
                renk = if (motor.aktifAltin) Renk.vurgu else Renk.blok(ustKat),
                altin = motor.aktifAltin,
                catlak = 0f,
                zaman = zaman,
                parilti = true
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

    /**
     * Tek blok. Stitch tasarimindaki katmanlar:
     * govde -> ust isik -> alt golge -> ince kenar.
     */
    private fun DrawScope.blok(
        sol: Float,
        ust: Float,
        gen: Float,
        yuk: Float,
        renk: Color,
        altin: Boolean,
        catlak: Float,
        zaman: Float,
        parilti: Boolean
    ) {
        if (gen <= 0.5f || yuk <= 0.5f) return

        val kose = CornerRadius(
            (yuk * 0.34f).coerceIn(3f, 15f),
            (yuk * 0.34f).coerceIn(3f, 15f)
        )

        // disa tasan parilti (altin veya gezinen blok)
        if (parilti) {
            val nabiz = 0.5f + 0.5f * kotlin.math.sin(zaman * 3.4f)
            val pay = 2.5f + nabiz * 3.5f
            drawRoundRect(
                color = (if (altin) Ham.Altin03 else renk).copy(
                    alpha = 0.13f + nabiz * 0.14f
                ),
                topLeft = Offset(sol - pay, ust - pay),
                size = Size(gen + pay * 2f, yuk + pay * 2f),
                cornerRadius = kose
            )
        }

        // govde: dikey gradyan -> hacim hissi
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    renk.copy(
                        red = (renk.red + 0.10f).coerceAtMost(1f),
                        green = (renk.green + 0.10f).coerceAtMost(1f),
                        blue = (renk.blue + 0.10f).coerceAtMost(1f)
                    ),
                    renk,
                    renk.copy(
                        red = renk.red * 0.80f,
                        green = renk.green * 0.80f,
                        blue = renk.blue * 0.82f
                    )
                ),
                startY = ust,
                endY = ust + yuk
            ),
            topLeft = Offset(sol, ust),
            size = Size(gen, yuk),
            cornerRadius = kose
        )

        // ust isik seridi (ince)
        drawRoundRect(
            color = Color.White.copy(alpha = if (altin) 0.34f else 0.16f),
            topLeft = Offset(sol + 2.5f, ust + 2.5f),
            size = Size(
                (gen - 5f).coerceAtLeast(1f),
                (yuk * 0.20f).coerceAtLeast(1f)
            ),
            cornerRadius = CornerRadius(yuk * 0.10f, yuk * 0.10f)
        )

        // alt golge (ince, blok icinde)
        drawRoundRect(
            color = Color(0xFF160B22).copy(alpha = 0.22f),
            topLeft = Offset(sol, ust + yuk * 0.78f),
            size = Size(gen, yuk * 0.22f),
            cornerRadius = CornerRadius(yuk * 0.08f, yuk * 0.08f)
        )

        // ince kenar
        drawRoundRect(
            color = Color.White.copy(alpha = 0.10f),
            topLeft = Offset(sol, ust),
            size = Size(gen, yuk),
            cornerRadius = kose,
            style = Stroke(width = 1f)
        )

        // catlaklar
        if (catlak > 0.02f) {
            val kalin = (yuk * 0.06f).coerceAtLeast(1f)
            drawPath(
                path = Path().apply {
                    moveTo(sol + gen * 0.30f, ust + 1f)
                    lineTo(sol + gen * 0.38f, ust + yuk * 0.42f)
                    lineTo(sol + gen * 0.26f, ust + yuk * 0.66f)
                    lineTo(sol + gen * 0.40f, ust + yuk - 1f)
                },
                color = Color(0xFF1A0A14).copy(alpha = catlak * 0.72f),
                style = Stroke(width = kalin)
            )
            if (catlak > 0.45f) {
                drawPath(
                    path = Path().apply {
                        moveTo(sol + gen * 0.70f, ust + 1f)
                        lineTo(sol + gen * 0.62f, ust + yuk * 0.55f)
                        lineTo(sol + gen * 0.74f, ust + yuk - 1f)
                    },
                    color = Color(0xFF1A0A14).copy(alpha = (catlak - 0.45f) * 1.6f),
                    style = Stroke(width = kalin * 0.8f)
                )
            }
        }
    }
}
