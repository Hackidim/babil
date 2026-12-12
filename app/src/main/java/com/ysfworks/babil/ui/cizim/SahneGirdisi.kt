package com.ysfworks.babil.ui.cizim

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import com.ysfworks.babil.OyunMotoru

/**
 * Sahne cizimi icin degistirilebilir girdi tasiyicisi.
 *
 * Kare basina yeni nesne olusturmamak icin bir kez `remember` edilir,
 * alanlari cizim dongusunde guncellenir. Alan yazimi recomposition
 * tetiklemez (draw icinde yapiliyor).
 */
class SahneGirdisi {
    var motor: OyunMotoru? = null
    var yildizlar: List<FloatArray> = emptyList()

    /** Alttaki bant gorseli (tam opak). */
    var altGorsel: ImageBitmap? = null

    /** Ustteki bant gorseli (crossfade). */
    var ustGorsel: ImageBitmap? = null

    /** Hangi bantlar, ne kadar gecis. */
    var gecis: ArkaPlanSistemi.BantGecis = ArkaPlanSistemi.BantGecis(0, 1, 0f)

    var dokular: Map<BlokGorselleri.Yuzey, ImageBitmap> = emptyMap()

    var zaman: Float = 0f
    var ekranGen: Float = 0f
    var ekranYuk: Float = 0f
    var kat: Int = 0
    var kaymaKat: Float = 0f
    var animasyonAcik: Boolean = true
    var ortam: OrtamParcaclari? = null

    /** Boyuta bagli firca onbellegi. */
    val fircalar: FircaOnbellegi = FircaOnbellegi()
}

/**
 * Bant gradyanlari — gorsel olmayan bantlar icin prosedurel yedek.
 *
 * Renkler boyuttan bagimsiz oldugu icin bir kez olusturulur.
 */
object BantFircalari {

    private val liste: List<Brush> = BantPaleti.bantlar.map { b ->
        Brush.verticalGradient(listOf(b.gokyuzu, b.ufuk, b.zemin, b.zemin))
    }

    fun gradyan(bant: Int): Brush = liste[bant.coerceIn(0, liste.size - 1)]
}

/**
 * Boyuta bagli fircalari onbellekler.
 *
 * Ekran boyutu degismedikce yeniden kurulmaz; boylece cizim dongusunde
 * Brush tahsisi olmaz (donme/katlanma disinda).
 */
class FircaOnbellegi {

    private var sonGen = -1f
    private var sonYuk = -1f
    private var ufukFirca: Brush? = null

    /**
     * Ufuk isigi fircasi (kule ayaginda sicak parlaklik).
     * Boyut degistiyse yeniden kurulur.
     */
    fun ufuk(gen: Float, yuk: Float): Brush? {
        if (gen <= 0f || yuk <= 0f) return null
        if (ufukFirca != null && gen == sonGen && yuk == sonYuk) return ufukFirca

        sonGen = gen
        sonYuk = yuk
        ufukFirca = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFB060).copy(alpha = 0.55f),
                Color.Transparent,
            ),
            center = Offset(gen / 2f, yuk * 0.92f),
            radius = gen * 0.85f,
        )
        return ufukFirca
    }
}
