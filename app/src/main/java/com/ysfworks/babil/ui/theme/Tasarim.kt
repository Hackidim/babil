package com.ysfworks.babil.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Babil tasarim sistemi.
 *
 * Degerler Stitch (stitch.withgoogle.com) uzerinde uretilen ekranlardan
 * cikarildi. Tek kaynak burasi: renk, bosluk, yaricap ve tipografi
 * olcekleri baska dosyada tekrar tanimlanmaz.
 */

// ---------------------------------------------------------------------------
// Renk — primitive katman
// ---------------------------------------------------------------------------
object Ham {
    // Gece gokyuzu
    val Gece00 = Color(0xFF0B0616)
    val Gece01 = Color(0xFF140C22)
    val Gece02 = Color(0xFF1B1033)
    val Gece03 = Color(0xFF2A1137)
    val Gece04 = Color(0xFF3B1B4E)

    // Altin
    val Altin00 = Color(0xFFC9871F)
    val Altin01 = Color(0xFFE8B04B)
    val Altin02 = Color(0xFFF5CD76)
    val Altin03 = Color(0xFFFFF3C4)

    // Kule bloklari (pastel dongu)
    val BlokLila = Color(0xFFA98CFF)
    val BlokMavi = Color(0xFF6FA3FF)
    val BlokCam = Color(0xFF52CBE4)
    val BlokNane = Color(0xFF6FE29A)
    val BlokBal = Color(0xFFFFCE63)
    val BlokKavun = Color(0xFFFFBB7C)
    val BlokMercan = Color(0xFFFF9C8C)
    val BlokGul = Color(0xFFF894BC)
    val BlokLeylak = Color(0xFFD79BFF)

    val Beyaz = Color(0xFFFFFFFF)
    val Siyah = Color(0xFF000000)

    val Tehlike = Color(0xFFFF3B30)
    val TehlikeAcik = Color(0xFFFF9C8C)
    val Uyari = Color(0xFFFF8A4C)
}

// ---------------------------------------------------------------------------
// Renk — semantic katman
// ---------------------------------------------------------------------------
object Renk {
    /**
     * Menu zemini Bant 0 (sicak col / gun batimi).
     *
     * Oyun ici arka plan BantPaleti'nden gelir; bu deger sadece menu,
     * ayarlar ve istatistik gibi oyun disi ekranlar icindir.
     */
    val zemin = Color(0xFF4A2208)
    val zeminUst = Color(0xFF6B3410)
    /** Panel yuzeyi: sicak koyu kahve — altin cerceveyle uyumlu. */
    val yuzey = Color(0xFF2A1608)
    val yuzeyUst = Color(0xFF3A2010)

    val vurgu = Ham.Altin01
    val vurguParlak = Ham.Altin03
    val vurguDerin = Ham.Altin00
    val vurguUzeri = Color(0xFF1A1005)

    val metin = Ham.Beyaz
    val metinIkincil = Ham.Beyaz.copy(alpha = 0.62f)
    val metinSoluk = Ham.Beyaz.copy(alpha = 0.42f)
    val metinCokSoluk = Ham.Beyaz.copy(alpha = 0.26f)

    val cizgi = Ham.Beyaz.copy(alpha = 0.12f)
    val cizgiAltin = Ham.Altin01.copy(alpha = 0.25f)

    val tehlike = Ham.Tehlike
    val tehlikeMetin = Ham.TehlikeAcik

    val bloklar = listOf(
        Ham.BlokLila, Ham.BlokMavi, Ham.BlokCam, Ham.BlokNane, Ham.BlokBal,
        Ham.BlokKavun, Ham.BlokMercan, Ham.BlokGul, Ham.BlokLeylak,
    )

    fun blok(kat: Int): Color =
        bloklar[((kat % bloklar.size) + bloklar.size) % bloklar.size]
}

// ---------------------------------------------------------------------------
// Bosluk olcegi (4dp taban)
// ---------------------------------------------------------------------------
object Bosluk {
    val xxs = 2.dp
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
}

// ---------------------------------------------------------------------------
// Yaricap
// ---------------------------------------------------------------------------
object Kose {
    val s = 8.dp
    val m = 14.dp
    val l = 20.dp
    val xl = 28.dp
    val pill = 999.dp
}

// ---------------------------------------------------------------------------
// Tipografi
// ---------------------------------------------------------------------------
object Yazı {
    /** Oyun basligi — genis harf araligi, agir. */
    val baslik = 56.sp
    val altBaslik = 17.sp

    /** Oyun ici skor — tabular, cok agir. */
    val skor = 54.sp
    val skorKucuk = 13.sp

    /** Karti basligi. */
    val kartBaslik = 26.sp
    val kartSkor = 54.sp
    val kartAlt = 15.sp

    val buton = 18.sp
    val butonKucuk = 15.sp
    val etiket = 14.sp
    val ipucu = 13.sp
    val mikro = 11.sp

    /** Harf araligi (sp cinsinden). */
    val genisAralik = 6.sp
    val ortaAralik = 2.sp
}
