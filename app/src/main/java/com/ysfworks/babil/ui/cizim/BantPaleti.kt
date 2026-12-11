package com.ysfworks.babil.ui.cizim

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Bir yukseklik bandinin renkleri.
 *
 * Zemin, ufuk ve gokyuzu arka plan gradyanini olusturur; blokTonlari o
 * bantta dizilen taslarin renkleridir.
 */
data class Bant(
    val zemin: Color,
    val ufuk: Color,
    val gokyuzu: Color,
    val blokTonlari: List<Color>,
)

/**
 * Yukseklik evrimi.
 *
 * Gokyuzu yukseldikce koyulasir, taslar tersine aydinlanir
 * ("tas yildiza donusuyor"). Boylece en ust bantta koyu blok koyu gokte
 * kaybolmaz — kontrast her bantta korunur.
 */
object BantPaleti {

    /** Kac katta bir bant degisir. */
    const val KAT_SAYISI = 10

    /** Bant gecisinin kac kat surdugu. */
    const val GECIS_KAT = 3

    val bantlar: List<Bant> = listOf(
        Bant(
            zemin = Color(0xFF6B3410),
            ufuk = Color(0xFFC2703A),
            gokyuzu = Color(0xFFE8A857),
            blokTonlari = listOf(
                Color(0xFF8B4513),
                Color(0xFFA0522D),
                Color(0xFF7A3B10),
            ),
        ),
        Bant(
            zemin = Color(0xFF5A2A1E),
            ufuk = Color(0xFFA34A34),
            gokyuzu = Color(0xFFD97E4E),
            blokTonlari = listOf(
                Color(0xFFB87333),
                Color(0xFFC98A45),
                Color(0xFF9E6028),
            ),
        ),
        Bant(
            zemin = Color(0xFF3E1E2C),
            ufuk = Color(0xFF7A3A45),
            gokyuzu = Color(0xFFB85A66),
            blokTonlari = listOf(
                Color(0xFFA87A8C),
                Color(0xFFB88A9C),
                Color(0xFF8E6478),
            ),
        ),
        Bant(
            zemin = Color(0xFF221338),
            ufuk = Color(0xFF45225A),
            gokyuzu = Color(0xFF6B3A72),
            blokTonlari = listOf(
                Color(0xFF8FA0D0),
                Color(0xFFA8B8E0),
                Color(0xFF7888B8),
            ),
        ),
        Bant(
            zemin = Color(0xFF0B0616),
            ufuk = Color(0xFF1B1033),
            gokyuzu = Color(0xFF2A1137),
            blokTonlari = listOf(
                Color(0xFFD8E0F0),
                Color(0xFFF0F4FF),
                Color(0xFFB8C4DC),
            ),
        ),
    )

    /** Verilen katin hangi bantta oldugu. Negatif kat 0'a cekilir. */
    fun index(kat: Int): Int =
        (kat.coerceAtLeast(0) / KAT_SAYISI).coerceIn(0, bantlar.size - 1)

    fun bant(kat: Int): Bant = bantlar[index(kat)]

    /**
     * Bant icindeki son [GECIS_KAT] katta bir sonraki banda yumusak gecer.
     * Son bantta gecis yoktur.
     */
    fun gecisli(kat: Int): Bant {
        val guvenliKat = kat.coerceAtLeast(0)
        val i = index(guvenliKat)
        if (i >= bantlar.size - 1) return bantlar[i]

        val bantIcı = guvenliKat % KAT_SAYISI
        val gecisBaslangic = KAT_SAYISI - GECIS_KAT
        if (bantIcı < gecisBaslangic) return bantlar[i]

        // 0..1 arasi gecis orani: gecisBaslangic'ta 0, KAT_SAYISI'nda 1
        val t = ((bantIcı - gecisBaslangic + 1).toFloat() / (GECIS_KAT + 1))
            .coerceIn(0f, 1f)
        val simdi = bantlar[i]
        val sonraki = bantlar[i + 1]
        return Bant(
            zemin = lerp(simdi.zemin, sonraki.zemin, t),
            ufuk = lerp(simdi.ufuk, sonraki.ufuk, t),
            gokyuzu = lerp(simdi.gokyuzu, sonraki.gokyuzu, t),
            blokTonlari = simdi.blokTonlari,
        )
    }

    /** Banttaki tas tonu — kat ile dongusel. */
    fun blokTonu(bantIndex: Int, kat: Int): Color {
        val tonlar = bantlar[bantIndex.coerceIn(0, bantlar.size - 1)].blokTonlari
        val n = tonlar.size
        val i = ((kat % n) + n) % n
        return tonlar[i]
    }
}
