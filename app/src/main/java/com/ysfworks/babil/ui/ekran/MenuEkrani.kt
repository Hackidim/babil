package com.ysfworks.babil.ui.ekran

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.withFrameNanos
import com.ysfworks.babil.ui.theme.ZamanAdimi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.R
import com.ysfworks.babil.SkorKaydi
import com.ysfworks.babil.ui.ArkaPlanGorsel
import com.ysfworks.babil.ui.DokuzSliceCerceve
import com.ysfworks.babil.ui.gorselYukle
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Fontlar

/**
 * Ana menu — mockup duzeni.
 *
 *   ust bar : profil (sol) + ayarlar (sag)
 *   orta    : logo gorseli (ziggurat + BABIL + alt baslik)
 *   alt     : BASLA, sonra 2'li ve 3'lu buton satirlari
 *
 * Buton gorselleri yazilari ve ikonlari tasiyor; kod yazi cizmez.
 * Skor paneli yok — istatistik ekranina tasinacak.
 */
@Composable
fun MenuEkrani(
    kayit: SkorKaydi,
    onBasla: () -> Unit,
    onAyarlar: () -> Unit,
    onIstatistik: () -> Unit,
) {
    // Henuz calismayan butonlar (sonradan aktive edilecek)
    val bos = {}

    // --- Animasyon zamani ---
    // Sadece Canvas draw lambda'sinda okunur; her karede recomposition
    // olmaz, yalnizca yeniden cizim tetiklenir.
    val zaman = remember { mutableFloatStateOf(0f) }
    val kare = remember { mutableIntStateOf(0) }

    // Kesintisiz dongu. Composable ekrandan cikinca (veya uygulama arka
    // plana gecip kare gelmezse) coroutine iptal edilir; dongu kendiliginden durur.
    LaunchedEffect(Unit) {
        var onceki = 0L
        while (true) {
            withFrameNanos { simdi ->
                val dt = ZamanAdimi.hesapla(simdi, onceki)
                onceki = simdi
                zaman.floatValue += dt
                kare.intValue++
            }
        }
    }

    Box(Modifier.fillMaxSize()) {

        // --- Arka plan (kendi cercevesi, sutunlar, mangallar, merdivenler)
        ArkaPlanGorsel(R.drawable.arkaplan_menu, karartma = 0f)

        // --- Okunurluk: ust/alt hafif karartma
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Black.copy(alpha = 0.40f),
                            0.12f to Color.Black.copy(alpha = 0.12f),
                            0.30f to Color.Transparent,
                            0.52f to Color.Transparent,
                            0.66f to Color.Black.copy(alpha = 0.28f),
                            1.00f to Color.Black.copy(alpha = 0.50f),
                        )
                    )
                )
        )

        // --- Animasyon katmani (1. asama: bos)
        // Simdilik yalnizca zamani okur; boylece dongunun canli oldugu
        // dogrulanir ve sonraki asamada efektler buraya eklenecek.
        Canvas(Modifier.fillMaxSize()) {
            @Suppress("UNUSED_EXPRESSION")
            zaman.floatValue
            @Suppress("UNUSED_EXPRESSION")
            kare.intValue
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Bosluk.l),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(Bosluk.xxl + Bosluk.s))

            // --- UST BAR: profil + ayarlar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                KareIkonButon(
                    onClick = bos,
                    boy = 54.dp,
                ) { ProfilIkonu() }

                KareIkonButon(
                    onClick = onAyarlar,
                    boy = 54.dp,
                ) {
                    val g = gorselYukle(R.drawable.ikon_ayarlar)
                    if (g != null) {
                        Image(
                            bitmap = g,
                            contentDescription = "Ayarlar",
                            modifier = Modifier.size(30.dp),
                            filterQuality = FilterQuality.Medium,
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.30f))

            // --- LOGO (ziggurat + BABIL + alt baslik tek gorsel)
            val logo = gorselYukle(R.drawable.btn_logo)
            if (logo != null) {
                Image(
                    bitmap = logo,
                    contentDescription = "Babil",
                    modifier = Modifier.fillMaxWidth(0.94f),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                    filterQuality = FilterQuality.High,
                )
            }

            Spacer(Modifier.weight(1.55f))

            // --- BASLA (buyuk altin)
            ButonGorsel(
                kaynak = R.drawable.btn_basla,
                onClick = onBasla,
                modifier = Modifier.fillMaxWidth(0.86f),
                icerikAciklama = "Başla",
            )

            Spacer(Modifier.height(Bosluk.l))

            // --- 2'li satir
            Row(
                modifier = Modifier.fillMaxWidth(0.88f),
                horizontalArrangement = Arrangement.spacedBy(Bosluk.m),
            ) {
                ButonGorsel(
                    kaynak = R.drawable.btn_istatistik,
                    onClick = onIstatistik,
                    modifier = Modifier.weight(1f),
                    icerikAciklama = "İstatistik",
                )
                ButonGorsel(
                    kaynak = R.drawable.btn_en_iyiler,
                    onClick = bos,
                    modifier = Modifier.weight(1f),
                    icerikAciklama = "En İyiler",
                )
            }

            Spacer(Modifier.height(Bosluk.m))

            // --- 3'lu satir (GOREVLER rozetli)
            Row(
                modifier = Modifier.fillMaxWidth(0.94f),
                horizontalArrangement = Arrangement.spacedBy(Bosluk.s),
            ) {
                ButonGorsel(
                    kaynak = R.drawable.btn_magaza,
                    onClick = bos,
                    modifier = Modifier.weight(1f),
                    icerikAciklama = "Mağaza",
                )
                ButonGorsel(
                    kaynak = R.drawable.btn_temalar,
                    onClick = bos,
                    modifier = Modifier.weight(1f),
                    icerikAciklama = "Temalar",
                )
                Box(Modifier.weight(1f)) {
                    ButonGorsel(
                        kaynak = R.drawable.btn_gorevler,
                        onClick = bos,
                        modifier = Modifier.fillMaxWidth(),
                        icerikAciklama = "Görevler",
                    )
                    // Bildirim rozeti
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-2).dp, y = 2.dp)
                            .size(20.dp)
                            .background(Color(0xFFD32F2F), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "1",
                            fontFamily = Fontlar.Govde,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.55f))
        }
    }
}

// ---------------------------------------------------------------------------
// Parcalar
// ---------------------------------------------------------------------------

/**
 * Yazili/ikonlu buton gorseli.
 *
 * Gorsel kendi oranini korur (aspectRatio), boylece 9-slice yerine tam
 * sanat eseri kullanilir.
 */
@Composable
private fun ButonGorsel(
    kaynak: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icerikAciklama: String = "",
) {
    val gorsel = gorselYukle(kaynak) ?: return
    val oran = gorsel.width.toFloat() / gorsel.height.toFloat()
    val etkilesim = remember { MutableInteractionSource() }

    Image(
        bitmap = gorsel,
        contentDescription = icerikAciklama,
        modifier = modifier
            .aspectRatio(oran)
            .clickable(
                interactionSource = etkilesim,
                indication = null,
                onClick = onClick,
            ),
        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        filterQuality = FilterQuality.High,
    )
}

/** Kucuk kare altin cerceveli ikon butonu (ust bar). */
@Composable
private fun KareIkonButon(
    onClick: () -> Unit,
    boy: androidx.compose.ui.unit.Dp,
    icerik: @Composable () -> Unit,
) {
    val etkilesim = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(boy)
            .clickable(
                interactionSource = etkilesim,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Altin kare cerceve
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val kose = w * 0.18f
            val cizgi = w * 0.055f

            // Yuvarlatilmis kare govde
            val p = Path().apply {
                moveTo(kose, 0f)
                lineTo(w - kose, 0f)
                lineTo(w, kose)
                lineTo(w, h - kose)
                lineTo(w - kose, h)
                lineTo(kose, h)
                lineTo(0f, h - kose)
                lineTo(0f, kose)
                close()
            }
            // Koyu dolgu
            drawPath(p, Color(0xFF2A1608).copy(alpha = 0.92f))
            // Altin cerceve
            drawPath(
                p,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFE9A8), Color(0xFFE8B04B), Color(0xFF9A5A10))
                ),
                style = Stroke(width = cizgi),
            )
        }
        icerik()
    }
}

/** Basit profil ikonu (silüet). */
@Composable
private fun ProfilIkonu() {
    androidx.compose.foundation.Canvas(Modifier.size(28.dp)) {
        val w = size.width
        val h = size.height
        val renk = Color(0xFFFFE9A8)
        // Bas
        drawCircle(renk, radius = w * 0.18f, center = Offset(w / 2f, h * 0.30f))
        // Govde (yay)
        val govde = Path().apply {
            moveTo(w * 0.18f, h * 0.92f)
            cubicTo(
                w * 0.18f, h * 0.60f,
                w * 0.82f, h * 0.60f,
                w * 0.82f, h * 0.92f,
            )
        }
        drawPath(govde, renk, style = Stroke(width = w * 0.12f))
    }
}
