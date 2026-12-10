package com.ysfworks.babil.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val AcikRenkler = lightColorScheme(
    primary = Yesil,
    secondary = Turuncu,
    background = Yuzey,
    surface = Yuzey
)

private val KoyuRenkler = darkColorScheme(
    primary = YesilAcik,
    secondary = Turuncu,
    background = KoyuYuzey,
    surface = KoyuYuzey
)

@Composable
fun TemelUygulamaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val renkler = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> KoyuRenkler
        else -> AcikRenkler
    }

    MaterialTheme(
        colorScheme = renkler,
        typography = Tipografi,
        content = content
    )
}
