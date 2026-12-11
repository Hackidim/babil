package com.ysfworks.babil.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Kose
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı
import androidx.compose.foundation.clickable

/**
 * Altin gradyan birincil buton.
 *
 * Katmanlar (altan uste): disari tasan yumusak parilti -> govde gradyani ->
 * ust kenar isik cizgisi -> etiket. Basildiginda hafifce kuculur.
 */
@Composable
fun AltinButon(
    metin: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    yukseklik: Dp = 58.dp,
    yaziBoyu: androidx.compose.ui.unit.TextUnit = Yazı.buton
) {
    val etkilesim = remember { MutableInteractionSource() }
    val basili by etkilesim.collectIsPressedAsState()
    val olcek by animateFloatAsState(
        targetValue = if (basili) 0.972f else 1f,
        label = "buton-olcek"
    )

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .height(yukseklik)
            .graphicsLayer {
                scaleX = olcek
                scaleY = olcek
            }
            // Altin tonlu yumusak golge. drawBehind yerine shadow kullaniyoruz:
            // drawBehind kare sinirlari icinde cizildigi icin tasip kutu gibi
            // gorunuyordu.
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(Kose.pill),
                clip = false,
                ambientColor = Renk.vurguDerin,
                spotColor = Renk.vurguDerin
            )
            .clip(RoundedCornerShape(Kose.pill))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF9D98C),
                        Renk.vurgu,
                        Color(0xFFD9922E)
                    )
                )
            )
            // ust kenar isik cizgisi
            .drawBehind {
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(size.width * 0.16f, 1.5f),
                    end = Offset(size.width * 0.84f, 1.5f),
                    strokeWidth = 2f
                )
            }
            .clickable(
                interactionSource = etkilesim,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = metin,
            fontFamily = com.ysfworks.babil.ui.theme.Fontlar.Govde,
            fontSize = yaziBoyu,
            fontWeight = FontWeight.Bold,
            color = Renk.vurguUzeri,
            letterSpacing = Yazı.ortaAralik
        )
    }
}

/** Ikincil buton: seffaf, ince cerceveli. */
@Composable
fun CizgiliButon(
    metin: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    yukseklik: Dp = 52.dp
) {
    val etkilesim = remember { MutableInteractionSource() }
    val basili by etkilesim.collectIsPressedAsState()

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .height(yukseklik)
            .clip(RoundedCornerShape(Kose.pill))
            .background(
                if (basili) Color.White.copy(alpha = 0.07f) else Color.Transparent
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (basili) 0.4f else 0.22f),
                shape = RoundedCornerShape(Kose.pill)
            )
            .clickable(
                interactionSource = etkilesim,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = metin,
            fontSize = Yazı.butonKucuk,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.88f),
            letterSpacing = Yazı.ortaAralik
        )
    }
}

/**
 * Cam yuzey: yumusak dolgu + ince acik cerceve + ust isik.
 * Menu istatistik kutusu ve oyun sonu karti bunu kullanir.
 */
@Composable
fun CamYuzey(
    modifier: Modifier = Modifier,
    yaricap: Dp = Kose.xl,
    dolgu: Color = Renk.yuzey.copy(alpha = 0.92f),
    icerik: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(yaricap))
            .background(dolgu)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(yaricap)
            )
            .drawBehind {
                // ustten gelen hafif isik
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        endY = size.height * 0.45f
                    )
                )
            }
    ) {
        icerik()
    }
}

/** Etiket / deger satiri. */
@Composable
fun IstatistikSatiri(
    etiket: String,
    deger: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etiket,
            fontSize = Yazı.etiket,
            fontWeight = FontWeight.Normal,
            color = Renk.metinIkincil
        )
        Text(
            text = deger,
            fontSize = Yazı.etiket,
            fontWeight = FontWeight.Bold,
            color = Renk.metin
        )
    }
}

/** Altin cerceveli kucuk etiket (YENI REKOR!). */
@Composable
fun AltinRozet(
    metin: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Kose.pill))
            .background(Renk.vurgu.copy(alpha = 0.12f))
            .border(
                width = 1.dp,
                color = Renk.vurgu.copy(alpha = 0.45f),
                shape = RoundedCornerShape(Kose.pill)
            )
            .padding(horizontal = Bosluk.l, vertical = Bosluk.s),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = metin,
            fontSize = Yazı.mikro,
            fontWeight = FontWeight.Black,
            color = Renk.vurguParlak,
            letterSpacing = Yazı.ortaAralik
        )
    }
}

/** Baslik metni: altin renkli, koyu golgeli. */
@Composable
fun AltinBaslik(
    metin: String,
    boyut: androidx.compose.ui.unit.TextUnit = Yazı.baslik,
    modifier: Modifier = Modifier
) {
    Text(
        text = metin,
        modifier = modifier,
        fontSize = boyut,
        fontWeight = FontWeight.Black,
        color = Renk.vurgu,
        letterSpacing = Yazı.genisAralik,
        textAlign = TextAlign.Center,
        style = TextStyle(
            shadow = Shadow(
                color = Color(0xFF3C1860),
                offset = Offset(0f, 5f),
                blurRadius = 14f
            )
        )
    )
}

/** Buyuk skor rakami: tabular, golgeli. */
@Composable
fun BuyukSkor(
    skor: Int,
    boyut: androidx.compose.ui.unit.TextUnit = Yazı.skor,
    renk: Color = Renk.metin,
    modifier: Modifier = Modifier
) {
    Text(
        text = skor.toString(),
        modifier = modifier,
        fontFamily = com.ysfworks.babil.ui.theme.Fontlar.Baslik,
        fontSize = boyut,
        fontWeight = FontWeight.Black,
        color = renk,
        letterSpacing = (-1).sp,
        style = TextStyle(
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.55f),
                offset = Offset(0f, 4f),
                blurRadius = 12f
            )
        )
    )
}

/** Dikey bosluk kisayolu. */
@Composable
fun DikeyBosluk(yukseklik: Dp) = Spacer(Modifier.height(yukseklik))

/** Yatay bosluk kisayolu. */
@Composable
fun YatayBosluk(genislik: Dp) = Spacer(Modifier.width(genislik))
