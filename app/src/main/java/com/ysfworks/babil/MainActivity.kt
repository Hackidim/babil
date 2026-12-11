package com.ysfworks.babil

import android.os.Bundle
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.ysfworks.babil.ui.Ekran
import com.ysfworks.babil.ui.ekran.AcilisEkrani
import com.ysfworks.babil.ui.ekran.AyarlarEkrani
import com.ysfworks.babil.ui.ekran.BitisEkrani
import com.ysfworks.babil.ui.ekran.DuraklatmaEkrani
import com.ysfworks.babil.ui.ekran.IstatistikEkrani
import com.ysfworks.babil.ui.ekran.MenuEkrani
import com.ysfworks.babil.ui.ekran.OyunEkrani
import com.ysfworks.babil.ui.theme.Anim
import com.ysfworks.babil.ui.theme.BabilTipografi
import com.ysfworks.babil.ui.theme.Renk

/**
 * Bildirim cubugunu ve gezinme cubugunu gizler.
 *
 * Kenardan kaydirinca geri gelir (sistem davranisi) — oyun sirasinda
 * ekranin tamami oyuna aittir.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Bildirim cubugu + gezinme cubugu gizle (immersive)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        setContent {
            BabilTema {
                val baglam = LocalContext.current.applicationContext
                val kayit = remember { SkorKaydi(baglam) }
                BabilUygulama(kayit)
            }
        }
    }
}

@Composable
fun BabilUygulama(kayit: SkorKaydi) {
    val baglam = LocalContext.current.applicationContext
    val motor = remember { OyunMotoru() }
    val ses = remember { Ses(baglam) }

    var ekran by remember { mutableStateOf<Ekran>(Ekran.Acilis) }

    // Oyun sonucunu kaydet: yalnizca bir kez
    fun oyunuBitir() {
        val skor = motor.skor
        val kat = motor.bloklar.size - 1
        val yeniRekor = kayit.kaydet(skor, kat, motor.enIyiKombo)
        ekran = Ekran.Bitis(skor, kat, motor.bitisSebebi, yeniRekor)
    }

    Box(Modifier.fillMaxSize().background(Renk.zemin)) {
        AnimatedContent(
            targetState = ekran,
            transitionSpec = {
                fadeIn(tween(Anim.CIKIS_NORMAL)) togetherWith
                    fadeOut(tween(Anim.CIKIS_HIZLI))
            },
            label = "ekran-gecis",
        ) { hedef ->
            when (hedef) {
                is Ekran.Acilis -> AcilisEkrani(onBitti = { ekran = Ekran.Menu })

                is Ekran.Menu -> {
                    androidx.compose.runtime.LaunchedEffect(Unit) { ses.muzikBaslat() }
                    MenuEkrani(
                    kayit = kayit,
                    onBasla = {
                        motor.basla()
                        ses.basla()
                        ekran = Ekran.Oyun
                    },
                    onAyarlar = { ekran = Ekran.Ayarlar(Ekran.Menu) },
                    onIstatistik = { ekran = Ekran.Istatistik(Ekran.Menu) },
                    )
                }

                is Ekran.Oyun -> OyunEkrani(
                    motor = motor,
                    ses = ses,
                    kayit = kayit,
                    onDuraklat = {
                        motor.duraklat()
                        ses.muzikDurdur()
                        ekran = Ekran.Duraklatma
                    },
                    onBitis = { oyunuBitir() },
                )

                is Ekran.Duraklatma -> DuraklatmaEkrani(
                    skor = motor.skor,
                    kat = motor.bloklar.size - 1,
                    onDevam = {
                        motor.devamEt()
                        ses.muzikBaslat()
                        ekran = Ekran.Oyun
                    },
                    onYeniden = {
                        motor.basla()
                        ses.basla()
                        ekran = Ekran.Oyun
                    },
                    onMenu = {
                        motor.sifirla()
                        ekran = Ekran.Menu
                    },
                )

                is Ekran.Bitis -> BitisEkrani(
                    skor = hedef.skor,
                    kat = hedef.kat,
                    rekor = kayit.rekor,
                    enIyiKombo = kayit.enIyiKombo,
                    yeniRekor = hedef.yeniRekor,
                    sebep = hedef.sebep,
                    onTekrar = {
                        motor.basla()
                        ses.basla()
                        ekran = Ekran.Oyun
                    },
                    onMenu = {
                        motor.sifirla()
                        ekran = Ekran.Menu
                    },
                )

                is Ekran.Ayarlar -> AyarlarEkrani(
                    kayit = kayit,
                    ses = ses,
                    onGeri = { ekran = hedef.onceki },
                )

                is Ekran.Istatistik -> IstatistikEkrani(
                    kayit = kayit,
                    onGeri = { ekran = hedef.onceki },
                )
            }
        }
    }
}

private val BabilRenkleri = darkColorScheme(
    primary = Color(0xFFE8B04B),
    onPrimary = Color(0xFF1A1005),
    secondary = Color(0xFFFFC542),
    onSecondary = Color(0xFF2A1D00),
    background = Color(0xFF6B3410),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1B1033),
    onSurface = Color(0xFFFFFFFF),
)

@Composable
fun BabilTema(icerik: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BabilRenkleri,
        typography = BabilTipografi,
        content = icerik,
    )
}
