package com.ysfworks.babil.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.ui.theme.Anim
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Fontlar
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı

/**
 * Piksel dil kenarli panel.
 *
 * Yuvarlatma yok, kesik kose: 4dp'lik capraz kirpma. Uc katman:
 * dis koyu cizgi, ic acik cizgi, yari saydam dolgu.
 */
@Composable
fun PikselPanel(
    modifier: Modifier = Modifier,
    yaricap: Dp = 6.dp,
    dolgu: Color = Renk.yuzey.copy(alpha = 0.94f),
    icerik: @Composable () -> Unit,
) {
    val sekil = CutCornerShape(yaricap)
    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = sekil,
                clip = false,
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .clip(sekil)
            .background(dolgu)
            .border(2.dp, Renk.zemin.copy(alpha = 0.9f), sekil)
            .padding(2.dp)
            .border(1.dp, Color.White.copy(alpha = 0.10f), CutCornerShape(yaricap * 0.7f))
    ) {
        icerik()
    }
}

/**
 * Piksel birincil buton: altin gradyan, kesik kose, basinca 2dp asagi.
 */
@Composable
fun PikselButon(
    metin: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    birincil: Boolean = true,
    yukseklik: Dp = 56.dp,
    yaziBoyu: TextUnit = Yazı.buton,
) {
    val etkilesim = remember { MutableInteractionSource() }
    val basili by etkilesim.collectIsPressedAsState()
    val kayma by animateFloatAsState(
        targetValue = if (basili) 2f else 0f,
        animationSpec = androidx.compose.animation.core.tween(Anim.CIKIS_HIZLI),
        label = "buton-kayma",
    )

    val sekil = CutCornerShape(7.dp)

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .height(yukseklik)
            .graphicsLayer { translationY = kayma }
            .then(
                if (birincil) {
                    Modifier
                        .shadow(
                            elevation = if (basili) 4.dp else 16.dp,
                            shape = sekil,
                            clip = false,
                            ambientColor = Renk.vurguDerin,
                            spotColor = Renk.vurguDerin,
                        )
                        .clip(sekil)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFF9D98C),
                                    Renk.vurgu,
                                    Color(0xFFD9922E),
                                )
                            )
                        )
                        .border(2.dp, Color(0xFF7A4A08), sekil)
                } else {
                    Modifier
                        .clip(sekil)
                        .background(Color(0xFF1B1033).copy(alpha = 0.85f))
                        .border(2.dp, Color.White.copy(alpha = 0.22f), sekil)
                }
            )
            .clickable(
                interactionSource = etkilesim,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = metin,
            fontFamily = Fontlar.Govde,
            fontSize = yaziBoyu,
            fontWeight = FontWeight.Bold,
            color = if (birincil) Renk.vurguUzeri else Color.White.copy(alpha = 0.92f),
            letterSpacing = Yazı.ortaAralik,
            style = TextStyle(
                shadow = if (birincil) {
                    Shadow(Color.White.copy(alpha = 0.35f), Offset(0f, -1f), 0f)
                } else {
                    Shadow(Color.Black.copy(alpha = 0.5f), Offset(0f, 2f), 6f)
                },
            ),
        )
    }
}

/** Piksel rozet: kucuk, altin cerceveli etiket. */
@Composable
fun PikselRozet(
    metin: String,
    modifier: Modifier = Modifier,
    vurgulu: Boolean = true,
) {
    val sekil = CutCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(sekil)
            .background(
                if (vurgulu) Renk.vurgu.copy(alpha = 0.14f)
                else Color.White.copy(alpha = 0.08f)
            )
            .border(
                1.dp,
                if (vurgulu) Renk.vurgu.copy(alpha = 0.55f)
                else Color.White.copy(alpha = 0.20f),
                sekil,
            )
            .padding(horizontal = Bosluk.m, vertical = Bosluk.xs + 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = metin,
            fontFamily = Fontlar.Govde,
            fontSize = Yazı.mikro,
            fontWeight = FontWeight.Bold,
            color = if (vurgulu) Renk.vurguParlak else Color.White.copy(alpha = 0.8f),
            letterSpacing = Yazı.ortaAralik,
        )
    }
}

/** Piksel ilerleme cubugu (lanet gostergesi, ses seviyesi). */
@Composable
fun PikselCubuk(
    oran: Float,
    modifier: Modifier = Modifier,
    renk: Color = Renk.vurgu,
    yukseklik: Dp = 10.dp,
) {
    val guvenli = oran.coerceIn(0f, 1f)
    val sekil = CutCornerShape(2.dp)
    Box(
        modifier = modifier
            .heightIn(min = 4.dp)
            .clip(sekil)
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), sekil)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(guvenli)
                .heightIn(min = yukseklik)
                .clip(sekil)
                .background(
                    Brush.horizontalGradient(
                        listOf(renk.copy(alpha = 0.85f), renk)
                    )
                )
        )
    }
}

/** Baslik: Cinzel, kazinmis golge. */
@Composable
fun PikselBaslik(
    metin: String,
    modifier: Modifier = Modifier,
    boyut: TextUnit = Yazı.baslik,
    renk: Color = Renk.vurgu,
) {
    Text(
        text = metin,
        modifier = modifier,
        fontFamily = Fontlar.Baslik,
        fontSize = boyut,
        fontWeight = FontWeight.Black,
        color = renk,
        letterSpacing = Yazı.genisAralik,
        style = TextStyle(
            shadow = Shadow(
                color = Color(0xFF3C1860).copy(alpha = 0.9f),
                offset = Offset(0f, 5f),
                blurRadius = 14f,
            )
        ),
    )
}

/** Buyuk skor: Cinzel, tabular hizalama. */
@Composable
fun PikselSkor(
    skor: Int,
    modifier: Modifier = Modifier,
    boyut: TextUnit = Yazı.skor,
    renk: Color = Color.White,
) {
    Text(
        text = skor.toString(),
        modifier = modifier,
        fontFamily = Fontlar.Baslik,
        fontSize = boyut,
        fontWeight = FontWeight.Black,
        color = renk,
        style = TextStyle(
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.6f),
                offset = Offset(0f, 4f),
                blurRadius = 12f,
            )
        ),
    )
}
