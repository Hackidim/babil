package com.ysfworks.babil.ui.ekran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ysfworks.babil.ui.theme.Fontlar
import com.ysfworks.babil.ui.theme.Renk
import com.ysfworks.babil.ui.theme.Yazı

/**
 * Acilis ekrani: altin baslik belirir, kisa bir nefes, menuye gecer.
 * Dokunma ile atlanabilir.
 */
@Composable
fun AcilisEkrani(onBitti: () -> Unit) {
    var ilerleme by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var onceki = 0L
        val basla = System.nanoTime()
        while (ilerleme < 1f) {
            withFrameNanos { simdi ->
                if (onceki == 0L) onceki = simdi
                ilerleme = ((simdi - basla) / 1_000_000_000f / 0.9f).coerceIn(0f, 1f)
            }
        }
        onBitti()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Renk.zemin, Color(0xFF3A1A18), Renk.zemin)
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "BABİL",
                fontFamily = Fontlar.Baslik,
                fontSize = 52.sp,
                fontWeight = FontWeight.Black,
                color = Renk.vurgu.copy(alpha = ilerleme),
                letterSpacing = Yazı.genisAralik,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "YSF WORKS",
                fontFamily = Fontlar.Govde,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = ilerleme * 0.45f),
                letterSpacing = 4.sp,
            )
        }
    }
}
