package com.ysfworks.babil.ui.ekran

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.ui.PikselBaslik
import com.ysfworks.babil.ui.PikselButon
import com.ysfworks.babil.ui.PikselPanel
import com.ysfworks.babil.ui.PikselSkor
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı

/**
 * Duraklatma menusu.
 *
 * Oyun donar; arka plan karartilir. Ekranin tamamini kaplayan seffaf bir
 * tuketici katman, alttaki oyunun dokunma almamasini garantiler.
 */
@Composable
fun DuraklatmaEkrani(
    skor: Int,
    kat: Int,
    onDevam: () -> Unit,
    onYeniden: () -> Unit,
    onMenu: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE60B0616))
            // Alttaki oyuna dokunma gecmesin
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        contentAlignment = Alignment.Center,
    ) {
        PikselPanel(
            modifier = Modifier.fillMaxWidth(0.86f),
            yaricap = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = Bosluk.xl, vertical = Bosluk.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PikselBaslik("DURAKLATILDI", boyut = 26.sp)

                Spacer(Modifier.height(Bosluk.l))

                PikselSkor(skor, boyut = Yazı.kartSkor)
                Spacer(Modifier.height(Bosluk.xxs))
                androidx.compose.material3.Text(
                    text = "$kat kat",
                    fontFamily = com.ysfworks.babil.ui.theme.Fontlar.Govde,
                    fontSize = Yazı.kartAlt,
                    color = Renk.metinIkincil,
                )

                Spacer(Modifier.height(Bosluk.xl))

                PikselButon(
                    metin = "DEVAM",
                    onClick = onDevam,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(Bosluk.s))

                PikselButon(
                    metin = "YENİDEN",
                    onClick = onYeniden,
                    modifier = Modifier.fillMaxWidth(),
                    birincil = false,
                    yukseklik = 50.dp,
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
