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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.Ses
import com.ysfworks.babil.SkorKaydi
import com.ysfworks.babil.ui.PikselBaslik
import com.ysfworks.babil.ui.PikselButon
import com.ysfworks.babil.ui.PikselCubuk
import com.ysfworks.babil.ui.PikselPanel
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Fontlar
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı

@Composable
fun AyarlarEkrani(
    kayit: SkorKaydi,
    ses: Ses,
    onGeri: () -> Unit,
) {
    var sesAcik by remember { mutableStateOf(kayit.sesAcik) }
    var titresimAcik by remember { mutableStateOf(kayit.titresimAcik) }
    var animasyonAcik by remember { mutableStateOf(kayit.animasyonluArkaPlan) }
    var seviye by remember { mutableFloatStateOf(kayit.sesSeviyesi) }
    var sifirlaOnay by remember { mutableStateOf(false) }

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
        PikselBaslik("AYARLAR", boyut = 30.sp)
        Spacer(Modifier.height(Bosluk.xl))

        PikselPanel(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Bosluk.l)) {
                AnahtarSatiri(
                    etiket = "Ses",
                    acik = sesAcik,
                    onDegis = {
                        sesAcik = it
                        kayit.sesAcik = it
                        ses.sessizeAl(!it)
                        if (it) ses.buton()
                    },
                )

                Spacer(Modifier.height(Bosluk.m))

                Text(
                    text = "Ses seviyesi",
                    fontFamily = Fontlar.Govde,
                    fontSize = Yazı.etiket,
                    color = Renk.metinIkincil,
                )
                Spacer(Modifier.height(Bosluk.s))
                PikselCubuk(
                    oran = seviye,
                    modifier = Modifier.fillMaxWidth(),
                    yukseklik = 14.dp,
                )
                Spacer(Modifier.height(Bosluk.s))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Bosluk.s),
                ) {
                    listOf(0.25f, 0.5f, 0.75f, 1f).forEach { oran ->
                        PikselButon(
                            metin = "${(oran * 100).toInt()}",
                            onClick = {
                                seviye = oran
                                kayit.sesSeviyesi = oran
                                ses.buton()
                            },
                            modifier = Modifier.weight(1f),
                            birincil = seviye == oran,
                            yukseklik = 40.dp,
                            yaziBoyu = 12.sp,
                        )
                    }
                }

                Spacer(Modifier.height(Bosluk.l))

                AnahtarSatiri(
                    etiket = "Titreşim",
                    acik = titresimAcik,
                    onDegis = {
                        titresimAcik = it
                        kayit.titresimAcik = it
                    },
                )

                Spacer(Modifier.height(Bosluk.l))

                AnahtarSatiri(
                    etiket = "Animasyonlu arka plan",
                    acik = animasyonAcik,
                    onDegis = {
                        animasyonAcik = it
                        kayit.animasyonluArkaPlan = it
                    },
                )
            }
        }

        Spacer(Modifier.height(Bosluk.l))

        PikselPanel(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Bosluk.l)) {
                if (sifirlaOnay) {
                    Text(
                        text = "Tüm istatistikler silinsin mi?",
                        fontFamily = Fontlar.Govde,
                        fontSize = Yazı.etiket,
                        color = Renk.tehlikeMetin,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(Bosluk.m))
                    Row(horizontalArrangement = Arrangement.spacedBy(Bosluk.s)) {
                        PikselButon(
                            metin = "SİL",
                            onClick = {
                                kayit.sifirla()
                                sifirlaOnay = false
                            },
                            modifier = Modifier.weight(1f),
                            yukseklik = 44.dp,
                            yaziBoyu = 13.sp,
                        )
                        PikselButon(
                            metin = "VAZGEÇ",
                            onClick = { sifirlaOnay = false },
                            modifier = Modifier.weight(1f),
                            birincil = false,
                            yukseklik = 44.dp,
                            yaziBoyu = 13.sp,
                        )
                    }
                } else {
                    PikselButon(
                        metin = "İSTATİSTİKLERİ SIFIRLA",
                        onClick = { sifirlaOnay = true },
                        modifier = Modifier.fillMaxWidth(),
                        birincil = false,
                        yukseklik = 46.dp,
                        yaziBoyu = 13.sp,
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            text = "Babil 1.0 · YSF Works",
            fontFamily = Fontlar.Govde,
            fontSize = Yazı.mikro,
            color = Renk.metinCokSoluk,
        )

        Spacer(Modifier.height(Bosluk.l))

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
private fun AnahtarSatiri(etiket: String, acik: Boolean, onDegis: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = etiket,
            fontFamily = Fontlar.Govde,
            fontSize = Yazı.etiket,
            color = Renk.metin,
        )
        Switch(
            checked = acik,
            onCheckedChange = onDegis,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Renk.vurguUzeri,
                checkedTrackColor = Renk.vurgu,
                uncheckedThumbColor = Color.White.copy(alpha = 0.6f),
                uncheckedTrackColor = Color.Black.copy(alpha = 0.5f),
            ),
        )
    }
}
