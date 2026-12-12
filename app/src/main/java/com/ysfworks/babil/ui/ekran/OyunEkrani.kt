package com.ysfworks.babil.ui.ekran

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.BitisSebebi
import com.ysfworks.babil.EfektTuru
import com.ysfworks.babil.Faz
import com.ysfworks.babil.OyunMotoru
import com.ysfworks.babil.Ses
import com.ysfworks.babil.SkorKaydi
import com.ysfworks.babil.ui.CerceveButon
import com.ysfworks.babil.ui.Cerceveler
import com.ysfworks.babil.ui.PikselSkor
import com.ysfworks.babil.ui.cizim.ArkaPlanSistemi
import com.ysfworks.babil.ui.cizim.OrtamParcaclari
import com.ysfworks.babil.ui.cizim.SahneGirdisi
import com.ysfworks.babil.ui.cizim.Sahne
import com.ysfworks.babil.ui.cizim.SahneGeometri
import com.ysfworks.babil.ui.cizim.bantGorseli
import com.ysfworks.babil.ui.cizim.blokDokulari
import com.ysfworks.babil.ui.theme.Bosluk
import com.ysfworks.babil.ui.theme.Fontlar
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı
import kotlin.random.Random

/**
 * Oyun ekrani: sahne + HUD.
 *
 * Cizim isi [Sahne]'ye devredildi; burasi yalnizca dongu ve HUD.
 */
@Composable
fun OyunEkrani(
    motor: OyunMotoru,
    ses: Ses,
    kayit: SkorKaydi,
    onDuraklat: () -> Unit,
    onBitis: () -> Unit,
) {
    // Animasyon zamani: yalnizca Canvas draw lambda'sinda okunur,
    // boylece her karede recomposition olmaz (yalnizca redraw).
    val zaman = remember { mutableFloatStateOf(0f) }
    val kare = remember { mutableIntStateOf(0) }

    var skor by remember { mutableIntStateOf(0) }
    var kombo by remember { mutableIntStateOf(0) }
    var kat by remember { mutableIntStateOf(0) }
    var lanetAktif by remember { mutableStateOf(false) }
    var bildirildi by remember { mutableStateOf(false) }

    val yildizlar = remember {
        val r = Random(11)
        List(90) { floatArrayOf(r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat()) }
    }
    val dokular = blokDokulari()

    // --- Canli arka plan: en fazla 2 bant gorseli bellekte
    val gecis = ArkaPlanSistemi.bantGecis(kat)
    val altGorsel = bantGorseli(gecis.alt)
    // Ayni bant ise ikinci kopya decode etme
    val ustGorsel = if (gecis.ust == gecis.alt) altGorsel else bantGorseli(gecis.ust)

    // Ayarlar: kullanici anahtari (sistem animasyonlari kapaliysa varsayilan kapali)
    val animasyonAcik = kayit.animasyonluArkaPlan

    // Kare basina tahsis yok: girdi ve parcaciklar bir kez olusturulur
    val girdi = remember { SahneGirdisi() }
    val ortam = remember { OrtamParcaclari() }

    DisposableEffect(Unit) {
        onDispose { ses.muzikDurdur() }
    }

    LaunchedEffect(Unit) {
        var onceki = 0L
        while (true) {
            withFrameNanos { simdi ->
                val dt = if (onceki == 0L) 0f else (simdi - onceki) / 1_000_000_000f
                onceki = simdi
                motor.guncelle(dt)

                if (!motor.duraklatildi) {
                    zaman.floatValue += dt
                    kare.intValue++
                }

                if (motor.skor != skor) skor = motor.skor
                if (motor.kombo != kombo) {
                    val eski = kombo
                    kombo = motor.kombo
                    if (kombo > eski && kombo >= 2) ses.kombo(kombo)
                }
                val k = motor.bloklar.size - 1
                if (k != kat) kat = k
                if (motor.lanetAktif != lanetAktif) lanetAktif = motor.lanetAktif

                if (motor.faz == Faz.BITTI && !bildirildi) {
                    bildirildi = true
                    ses.cokus()
                    onBitis()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A0D06))
            .pointerInput(Unit) {
                detectTapGestures {
                    if (motor.faz == Faz.BITTI || motor.duraklatildi) return@detectTapGestures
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
            // Girdi alanlari yazilir (tahsis yok), sonra cizilir
            girdi.motor = motor
            girdi.yildizlar = yildizlar
            girdi.altGorsel = altGorsel
            girdi.ustGorsel = ustGorsel
            girdi.gecis = gecis
            girdi.dokular = dokular
            girdi.zaman = zaman.floatValue
            girdi.ekranGen = size.width
            girdi.ekranYuk = size.height
            girdi.kat = kat
            girdi.kaymaKat = kat.toFloat()
            girdi.animasyonAcik = animasyonAcik
            girdi.ortam = ortam
            Sahne.ciz(this, girdi)
        }

        // --- HUD
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = Bosluk.m, start = Bosluk.l, end = Bosluk.l),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Ust satir: rekor | duraklat
            Box(Modifier.fillMaxSize()) {
                if (kayit.rekor > 0) {
                    Text(
                        text = "REKOR ${kayit.rekor}",
                        fontFamily = Fontlar.Govde,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.55f),
                        letterSpacing = 1.5.sp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = Bosluk.s),
                    )
                }

                // Duraklat butonu
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(44.dp)
                        .clip(CutCornerShape(8.dp))
                        .background(Color(0xCC1A0D06))
                        .clickable {
                            motor.duraklat()
                            ses.muzikDurdur()
                            onDuraklat()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.width(4.dp).height(16.dp).background(Color(0xFFFFF0C0)))
                        Box(Modifier.width(4.dp).height(16.dp).background(Color(0xFFFFF0C0)))
                    }
                }

                // Skor + kat (ust orta)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PikselSkor(skor)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${kat + 1}. KAT",
                        fontFamily = Fontlar.Govde,
                        fontSize = Yazı.skorKucuk,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.55f),
                        letterSpacing = 2.sp,
                    )
                }

                // Kombo rozeti
                if (kombo >= 2) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(bottom = 120.dp)
                            .clip(CutCornerShape(4.dp))
                            .background(Color(0xCC2A1608))
                            .padding(horizontal = Bosluk.m, vertical = Bosluk.xs),
                    ) {
                        Text(
                            text = "KOMBO x$kombo",
                            fontFamily = Fontlar.Govde,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFF3C4),
                            letterSpacing = 2.sp,
                        )
                    }
                }
            }
        }
    }
}
