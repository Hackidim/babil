package com.ysfworks.babil.ui.ekran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.BitisSebebi
import com.ysfworks.babil.ui.PikselBaslik
import com.ysfworks.babil.ui.PikselButon
import com.ysfworks.babil.ui.PikselPanel
import com.ysfworks.babil.ui.PikselRozet
import com.ysfworks.babil.ui.PikselSkor
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Fontlar
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı

/**
 * Oyun sonu karti.
 *
 * Baslik bitis sebebine gore degisir; oyuncu neden kaybettigini bilir.
 */
@Composable
fun BitisEkrani(
    skor: Int,
    kat: Int,
    rekor: Int,
    enIyiKombo: Int,
    yeniRekor: Boolean,
    sebep: BitisSebebi,
    onTekrar: () -> Unit,
    onMenu: () -> Unit,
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
            .background(Color(0xF00B0616)),
        contentAlignment = Alignment.Center,
    ) {
        PikselPanel(
            modifier = Modifier.fillMaxWidth(0.87f),
            yaricap = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = Bosluk.xl, vertical = Bosluk.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PikselBaslik(baslik, boyut = 28.sp, renk = Renk.tehlikeMetin)

                Spacer(Modifier.height(Bosluk.l))

                PikselSkor(skor, boyut = 56.sp)
                Spacer(Modifier.height(Bosluk.xxs))
                Text(
                    text = "$kat kat",
                    fontFamily = Fontlar.Govde,
                    fontSize = Yazı.kartAlt,
                    color = Renk.metinIkincil,
                )

                Spacer(Modifier.height(Bosluk.l))

                if (yeniRekor) {
                    PikselRozet("YENİ REKOR!")
                } else {
                    Text(
                        text = "Rekor: $rekor",
                        fontFamily = Fontlar.Govde,
                        fontSize = Yazı.etiket,
                        fontWeight = FontWeight.Bold,
                        color = Renk.metinSoluk,
                    )
                }

                if (enIyiKombo >= 2) {
                    Spacer(Modifier.height(Bosluk.s))
                    Row(horizontalArrangement = Arrangement.Center) {
                        Text(
                            text = "En iyi kombo: ",
                            fontFamily = Fontlar.Govde,
                            fontSize = Yazı.mikro,
                            color = Renk.metinSoluk,
                        )
                        Text(
                            text = "x$enIyiKombo",
                                                        fontFamily = Fontlar.Govde,
                            fontSize = Yazı.mikro,
                            fontWeight = FontWeight.Bold,
                            color = Renk.vurgu,
                        )
                    }
                }

                Spacer(Modifier.height(Bosluk.xl))

                PikselButon(
                    metin = "TEKRAR OYNA",
                    onClick = onTekrar,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(Bosluk.s))

                PikselButon(
                    metin = "ANA MENÜ",
                    onClick = onMenu,
                    modifier = Modifier.fillMaxWidth(),
                    birincil = false,
                    yukseklik = 50.dp,
                )
            }
        }
    }
}
