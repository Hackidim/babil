package com.ysfworks.babil.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.ysfworks.babil.R

/**
 * Oyunun font aileleri.
 *
 * Cinzel — tas, antik, kazınmış his. Baslik ve buyuk sayilar icin.
 * Outfit  — temiz geometrik sans. Govde, etiket, buton metinleri icin.
 *
 * Her ikisi de Google Fonts'tan alinip statik agirliklara bolundu
 * (minSdk 24 icin variable font yerine statik kullaniliyor).
 */
object Fontlar {

    val Baslik = FontFamily(
        Font(R.font.cinzel_700, FontWeight.Bold),
        Font(R.font.cinzel_900, FontWeight.Black),
    )

    val Govde = FontFamily(
        Font(R.font.outfit_400, FontWeight.Normal),
        Font(R.font.outfit_700, FontWeight.Bold),
    )
}

/** Uygulama geneli tipografi. */
val BabilTipografi = Typography(
    displayLarge = Typography().displayLarge.copy(fontFamily = Fontlar.Baslik),
    displayMedium = Typography().displayMedium.copy(fontFamily = Fontlar.Baslik),
    displaySmall = Typography().displaySmall.copy(fontFamily = Fontlar.Baslik),
    headlineLarge = Typography().headlineLarge.copy(fontFamily = Fontlar.Baslik),
    headlineMedium = Typography().headlineMedium.copy(fontFamily = Fontlar.Baslik),
    headlineSmall = Typography().headlineSmall.copy(fontFamily = Fontlar.Baslik),
    titleLarge = Typography().titleLarge.copy(fontFamily = Fontlar.Govde),
    titleMedium = Typography().titleMedium.copy(fontFamily = Fontlar.Govde),
    titleSmall = Typography().titleSmall.copy(fontFamily = Fontlar.Govde),
    bodyLarge = Typography().bodyLarge.copy(fontFamily = Fontlar.Govde),
    bodyMedium = Typography().bodyMedium.copy(fontFamily = Fontlar.Govde),
    bodySmall = Typography().bodySmall.copy(fontFamily = Fontlar.Govde),
    labelLarge = Typography().labelLarge.copy(fontFamily = Fontlar.Govde),
    labelMedium = Typography().labelMedium.copy(fontFamily = Fontlar.Govde),
    labelSmall = Typography().labelSmall.copy(fontFamily = Fontlar.Govde),
)
