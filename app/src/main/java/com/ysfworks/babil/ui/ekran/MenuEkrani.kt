package com.ysfworks.babil.ui.ekran

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.SkorKaydi
import com.ysfworks.babil.ui.CerceveButon
import com.ysfworks.babil.ui.Cerceveler
import com.ysfworks.babil.ui.DokuzSliceCerceve
import com.ysfworks.babil.ui.PikselBaslik
import com.ysfworks.babil.ui.PikselButon
import com.ysfworks.babil.ui.PikselPanel
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Fontlar
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı

/**
 * Ana menu.
 *
 * Bant 0 (sicak col / gun batimi) paleti. Ziggurat Canvas ile cizilir;
 * yazilarin arkasinda kalan alt kismi karartilir.
 */
@Composable
fun MenuEkrani(
    kayit: SkorKaydi,
    onBasla: () -> Unit,
    onAyarlar: () -> Unit,
    onIstatistik: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(Renk.zemin)) {

        // --- Ziggurat arka plani
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val taban = h * 0.99f
            val katYuk = h * 0.040f

            // Ufuk isigi
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFE8A857).copy(alpha = 0.32f),
                        Color.Transparent,
                    ),
                    center = Offset(w / 2f, taban),
                    radius = w * 0.9f,
                )
            )

            // 5 kademeli ziggurat
            val kademeler = listOf(0.54f, 0.46f, 0.38f, 0.30f, 0.22f)
            kademeler.forEachIndexed { i, oran ->
                val gen = w * oran
                val sol = (w - gen) / 2f
                val alt = taban - i * katYuk
                val ust = alt - katYuk
                drawRoundRect(
                    color = Color(0xFF8A4A0A).copy(alpha = 0.42f - i * 0.035f),
                    topLeft = Offset(sol, ust),
                    size = Size(gen, katYuk),
                    cornerRadius = CornerRadius(katYuk * 0.18f, katYuk * 0.18f),
                )
                // ust isik
                drawRoundRect(
                    color = Color(0xFFF0C070).copy(alpha = 0.30f - i * 0.03f),
                    topLeft = Offset(sol, ust),
                    size = Size(gen, katYuk * 0.24f),
                    cornerRadius = CornerRadius(katYuk * 0.10f, katYuk * 0.10f),
                )
                // derz
                drawRect(
                    color = Color(0xFF4A2208).copy(alpha = 0.22f),
                    topLeft = Offset(sol, ust + katYuk * 0.62f),
                    size = Size(gen, katYuk * 0.12f),
                )
            }
        }

        // Ziggurati yumusat, yazilari okunur tut
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Renk.zemin.copy(alpha = 0.55f),
                        0.50f to Renk.zemin.copy(alpha = 0.35f),
                        0.80f to Renk.zemin.copy(alpha = 0.86f),
                        1.00f to Renk.zemin.copy(alpha = 0.97f),
                    )
                )
            )
        )

        // --- Icerik
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = Bosluk.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(0.85f))

            PikselBaslik("BABİL", boyut = 58.sp)
            Spacer(Modifier.height(Bosluk.s))
            Text(
                text = "Kule çökmeden ne kadar yükseğe?",
                fontFamily = Fontlar.Govde,
                fontSize = Yazı.altBaslik,
                color = Renk.metinIkincil,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.weight(1.3f))

            CerceveButon(
                metin = "BAŞLA",
                onClick = onBasla,
                modifier = Modifier.fillMaxWidth(0.72f),
                stil = Cerceveler.Stil.BIRINCIL,
                yukseklik = 72.dp,
                yaziBoyu = 22.sp,
            )

            Spacer(Modifier.height(Bosluk.xxl))

            // Istatistik paneli
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .clip(androidx.compose.foundation.shape.CutCornerShape(8.dp))
                    .background(Color(0xE62A1608))
            ) {
                val panel = Cerceveler.PANEL
                DokuzSliceCerceve(
                    kaynak = panel.Kaynak,
                    kenar = panel.Kenar,
                    kaynakGen = panel.Gen,
                    kaynakYuk = panel.Yuk,
                    modifier = Modifier.matchParentSize(),
                ) {}
                Column(Modifier.padding(horizontal = Bosluk.xxl, vertical = Bosluk.m)) {
                    StatSatiri("En iyi skor", if (kayit.rekor > 0) kayit.rekor.toString() else "—")
                    Derz()
                    StatSatiri("En yüksek kule", if (kayit.enIyiKat > 0) "${kayit.enIyiKat} kat" else "—")
                }
            }

            Spacer(Modifier.height(Bosluk.l))

            // Alt kucuk butonlar
            Row(
                modifier = Modifier.fillMaxWidth(0.88f),
                horizontalArrangement = Arrangement.spacedBy(Bosluk.m),
            ) {
                CerceveButon(
                    metin = "AYARLAR",
                    onClick = onAyarlar,
                    modifier = Modifier.weight(1f),
                    stil = Cerceveler.Stil.MENU,
                    yukseklik = 54.dp,
                    yaziBoyu = 12.sp,
                    yaziRenk = Color(0xFF3A2408),
                )
                CerceveButon(
                    metin = "İSTATİSTİK",
                    onClick = onIstatistik,
                    modifier = Modifier.weight(1f),
                    stil = Cerceveler.Stil.MENU,
                    yukseklik = 54.dp,
                    yaziBoyu = 12.sp,
                    yaziRenk = Color(0xFF3A2408),
                )
            }

            Spacer(Modifier.weight(0.55f))

            Text(
                text = "Dokun ve bloğu bırak.\nTam üstüne oturtursan genişlik korunur.",
                fontFamily = Fontlar.Govde,
                fontSize = Yazı.ipucu,
                color = Renk.metinSoluk,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp,
            )

            Spacer(Modifier.weight(0.3f))
        }
    }
}

@Composable
private fun StatSatiri(etiket: String, deger: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Bosluk.m),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = etiket,
            fontFamily = Fontlar.Govde,
            fontSize = Yazı.etiket,
            color = Renk.metinIkincil,
        )
        Text(
            text = deger,
            fontFamily = Fontlar.Baslik,
            fontSize = Yazı.etiket,
            fontWeight = FontWeight.Black,
            color = Renk.metin,
        )
    }
}

@Composable
private fun Derz() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Renk.cizgi))
}
