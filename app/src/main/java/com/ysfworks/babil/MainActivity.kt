package com.ysfworks.babil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.ysfworks.babil.ui.theme.BabilTipografi

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BabilTema {
                val baglam = LocalContext.current.applicationContext
                val kayit = remember { SkorKaydi(baglam) }
                OyunEkrani(kayit)
            }
        }
    }
}

private val BabilRenkleri = darkColorScheme(
    primary = Color(0xFF8E7CFF),
    onPrimary = Color(0xFF140C2A),
    secondary = Color(0xFFFFC542),
    onSecondary = Color(0xFF2A1D00),
    background = Color(0xFF100A1E),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1B1033),
    onSurface = Color(0xFFFFFFFF)
)

@Composable
fun BabilTema(icerik: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BabilRenkleri,
        typography = BabilTipografi,
        content = icerik
    )
}
