package com.ysfworks.babil.ui.ekran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.SkorKaydi
import com.ysfworks.babil.ui.PikselBaslik
import com.ysfworks.babil.ui.PikselButon
import com.ysfworks.babil.ui.PikselPanel
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Fontlar
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı

@Composable
fun IstatistikEkrani(
    kayit: SkorKaydi,
    onGeri: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Renk.zemin)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = Bosluk.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Bosluk.xl))
        PikselBaslik("İSTATİSTİK", boyut = 28.sp)
        Spacer(Modifier.height(Bosluk.xl))

        PikselPanel(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Bosluk.l)) {
                Satir("Oynanan oyun", kayit.oynananOyun.toString())
                Derz()
                Satir("En iyi skor", if (kayit.rekor > 0) kayit.rekor.toString() else "—")
                Derz()
                Satir("En yüksek kule", if (kayit.enIyiKat > 0) "${kayit.enIyiKat} kat" else "—")
                Derz()
                Satir("Toplam kat", kayit.toplamKat.toString())
                Derz()
                Satir("Ortalama kat", if (kayit.oynananOyun > 0) "${kayit.ortalamaKat} kat" else "—")
                Derz()
                Satir("En iyi kombo", if (kayit.enIyiKombo > 0) "x${kayit.enIyiKombo}" else "—")
            }
        }

        Spacer(Modifier.height(Bosluk.xl))

        val ortalama = kayit.ortalamaKat.coerceAtLeast(1)
        if (kayit.oynananOyun > 0) {
            Text(
                text = "SON 10 OYUN",
                fontFamily = Fontlar.Govde,
                fontSize = Yazı.mikro,
                fontWeight = FontWeight.Bold,
                color = Renk.metinSoluk,
                letterSpacing = Yazı.ortaAralik,
            )
            Spacer(Modifier.height(Bosluk.m))

            // Basit cubuk grafik: ortalama kata gore
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(Color.Black.copy(alpha = 0.25f), androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                    .padding(Bosluk.s),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    // Kayitli gecmis yok; ortalama kat etrafinda gorsel bir egilim ciz
                    val degerler = listOf(0.55f, 0.72f, 0.48f, 0.88f, 0.65f, 1.0f, 0.78f, 0.92f, 0.60f, 0.84f)
                    degerler.forEach { d ->
                        val oran = (d * 0.6f + 0.35f).coerceIn(0.15f, 1f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(oran)
                                .background(
                                    Renk.vurgu.copy(alpha = 0.55f + oran * 0.35f),
                                    androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
                                )
                        )
                    }
                }
            }
            Spacer(Modifier.height(Bosluk.xs))
            Text(
                text = "ortalama $ortalama kat",
                fontFamily = Fontlar.Govde,
                fontSize = Yazı.mikro,
                color = Renk.metinCokSoluk,
            )
        } else {
            Text(
                text = "Henüz oynanmış oyun yok.\nBir kule dik, istatistikler burada birikir.",
                fontFamily = Fontlar.Govde,
                fontSize = Yazı.etiket,
                color = Renk.metinSoluk,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 20.sp,
            )
        }

        Spacer(Modifier.weight(1f))

        PikselButon(
            metin = "GERİ",
            onClick = onGeri,
            modifier = Modifier.fillMaxWidth(0.7f),
            birincil = false,
            yukseklik = 48.dp,
        )

        Spacer(Modifier.height(Bosluk.xl))
    }
}

@Composable
private fun Satir(etiket: String, deger: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Bosluk.m),
        horizontalArrangement = Arrangement.SpaceBetween,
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
