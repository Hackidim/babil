package com.ysfworks.babil.ui.cizim

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Ortam parçacıkları — toz, kuş, ateş böceği, yıldız parıltısı, ışık hüzmesi.
 *
 * Tasarım kararları:
 *  - **Analitik hareket**: konumlar her karede `zaman`dan hesaplanır, dt ile
 *    entegre edilmez. Böylece kare hızı değişse de görüntü aynı, test
 *    edilebilir ve sürüklenme (drift) yok.
 *  - **Sıfır tahsis**: tüm durum önceden ayrılmış FloatArray'lerde. Çizim
 *    döngüsünde Path/Brush/Liste oluşturulmaz.
 *  - **Sabit tohum**: [tohum] ile aynı başlangıç dağılımı tekrar üretilebilir.
 *
 * Oyun içi vuruş parçacıkları ([ParcacikSistemi]) ile karışmaz; o sistem
 * fizik tabanlı ve olay güdümlüdür, bu ise sürekli ortam atmosferi.
 */
class OrtamParcaclari(private val tohum: Int = 20261212) {

    // Her parçacık için 4 değer: x0, y0, faz, boy
    private val toz = FloatArray(ArkaPlanSistemi.ORTAM_TOZ * 4)
    private val kus = FloatArray(ArkaPlanSistemi.ORTAM_KUS * 4)
    private val bocek = FloatArray(ArkaPlanSistemi.ORTAM_BOCEK * 4)
    private val yildiz = FloatArray(ArkaPlanSistemi.ORTAM_YILDIZ * 4)
    private val huzme = FloatArray(ArkaPlanSistemi.ORTAM_HUZME * 4)

    /** Toplam parçacık sayısı (bütçe kontrolü için). */
    val toplam: Int =
        ArkaPlanSistemi.ORTAM_TOZ + ArkaPlanSistemi.ORTAM_KUS +
            ArkaPlanSistemi.ORTAM_BOCEK + ArkaPlanSistemi.ORTAM_YILDIZ +
            ArkaPlanSistemi.ORTAM_HUZME

    init {
        val r = Random(tohum)
        doldur(toz, ArkaPlanSistemi.ORTAM_TOZ, r) { boyMin, boyMax ->
            boyMin + r.nextFloat() * (boyMax - boyMin)
        }
        doldur(kus, ArkaPlanSistemi.ORTAM_KUS, r) { _, _ -> 1f }
        doldur(bocek, ArkaPlanSistemi.ORTAM_BOCEK, r) { _, _ -> 1.2f + r.nextFloat() }
        doldur(yildiz, ArkaPlanSistemi.ORTAM_YILDIZ, r) { _, _ -> 0.5f + r.nextFloat() }
        doldur(huzme, ArkaPlanSistemi.ORTAM_HUZME, r) { _, _ -> 1f }
    }

    private inline fun doldur(
        dizi: FloatArray,
        adet: Int,
        r: Random,
        boy: (Float, Float) -> Float,
    ) {
        for (i in 0 until adet) {
            val p = i * 4
            dizi[p] = r.nextFloat()          // x0
            dizi[p + 1] = r.nextFloat()      // y0
            dizi[p + 2] = r.nextFloat() * 6.2831853f  // faz
            dizi[p + 3] = boy(0f, 1f)        // boy
        }
    }

    // -----------------------------------------------------------------------
    // Çizim
    // -----------------------------------------------------------------------

    /**
     * Ortam katmanını çizer.
     *
     * @param bantPozisyon 0..4 sürekli bant konumu
     * @param zaman saniye
     * @param aciMod true ise tüm hareket 0 (erişilebilirlik / animasyon kapalı)
     */
    fun ciz(
        k: DrawScope,
        gen: Float,
        yuk: Float,
        bantPozisyon: Float,
        zaman: Float,
        aciMod: Boolean = false,
    ) {
        if (gen <= 0f || yuk <= 0f) return
        val t = if (aciMod) 0f else zaman
        val p = bantPozisyon.coerceIn(0f, 4f)

        cizHuzme(k, gen, yuk, ArkaPlanSistemi.huzmeAlfa(p), t)
        cizToz(k, gen, yuk, ArkaPlanSistemi.tozAlfa(p), t)
        cizKus(k, gen, yuk, ArkaPlanSistemi.kusAlfa(p), t)
        cizBocek(k, gen, yuk, ArkaPlanSistemi.bocekAlfa(p), t)
        cizYildiz(k, gen, yuk, ArkaPlanSistemi.yildizAlfa(p), t)
    }

    /** Işık hüzmesi: çapraz, çok düşük alfalı geniş bantlar. */
    private fun cizHuzme(k: DrawScope, gen: Float, yuk: Float, alfa: Float, t: Float) {
        if (alfa <= 0.01f) return
        val renk = Color(0xFFFFE8B0)
        for (i in 0 until ArkaPlanSistemi.ORTAM_HUZME) {
            val q = i * 4
            // 5 saniyelik nefes
            val nefes = 0.55f + 0.45f * sin(t * 1.2566f + huzme[q + 2])
            val a = alfa * 0.055f * nefes
            if (a <= 0.004f) continue
            val x0 = -gen * 0.15f + huzme[q] * gen * 0.9f
            val egim = 0.55f + huzme[q + 1] * 0.35f
            k.drawLine(
                color = renk.copy(alpha = a),
                start = Offset(x0, -yuk * 0.06f),
                end = Offset(x0 + gen * egim, yuk * 1.02f),
                strokeWidth = gen * (0.06f + huzme[q + 1] * 0.05f),
            )
        }
    }

    /** Toz: yavaş yukarı süzülme + hafif salınım, ışıkta parlar. */
    private fun cizToz(k: DrawScope, gen: Float, yuk: Float, alfa: Float, t: Float) {
        if (alfa <= 0.01f) return
        for (i in 0 until ArkaPlanSistemi.ORTAM_TOZ) {
            val q = i * 4
            val faz = toz[q + 2]
            val x = toz[q] + sin(t * 0.24f + faz) * 0.028f
            val y = sar((toz[q + 1] - t * 0.0075f), 1f)
            // Işıkta parlama: 1.7 saniyelik döngü
            val parla = 0.45f + 0.55f * (sin(t * 3.7f + faz * 2f) * 0.5f + 0.5f)
            val a = alfa * (0.10f + 0.22f * toz[q + 3]) * parla
            if (a <= 0.004f) continue
            k.drawCircle(
                color = Color(0xFFFFF4D0).copy(alpha = a),
                radius = 1.1f + toz[q + 3] * 1.5f,
                center = Offset(x * gen, y * yuk),
            )
        }
    }

    /** Kuş: ufukta sağa doğru geçen küçük V silüeti. */
    private fun cizKus(k: DrawScope, gen: Float, yuk: Float, alfa: Float, t: Float) {
        if (alfa <= 0.01f) return
        val renk = Color(0xFF2A1A10)
        for (i in 0 until ArkaPlanSistemi.ORTAM_KUS) {
            val q = i * 4
            val faz = kus[q + 2]
            // Yavaş geçiş, ekran dışından girer/çıkar
            val x = sar(kus[q] + t * 0.012f * (1f + faz * 0.05f), 1.35f) - 0.18f
            val y = 0.20f + kus[q + 1] * 0.16f + sin(t * 0.5f + faz) * 0.012f
            // Kanat çırpma
            val cirp = sin(t * 2.6f + faz) * 0.012f
            val boy = gen * 0.016f
            val a = alfa * 0.55f
            if (a <= 0.01f) continue
            val cx = x * gen
            val cy = y * yuk
            // V: iki çizgi (Path tahsisi yok)
            k.drawLine(
                color = renk.copy(alpha = a),
                start = Offset(cx - boy, cy - boy * 0.35f - cirp * gen),
                end = Offset(cx, cy),
                strokeWidth = 1.6f,
            )
            k.drawLine(
                color = renk.copy(alpha = a),
                start = Offset(cx + boy, cy - boy * 0.35f - cirp * gen),
                end = Offset(cx, cy),
                strokeWidth = 1.6f,
            )
        }
    }

    /** Ateş böceği: yumuşak sinüs hareketi + yanıp sönme. */
    private fun cizBocek(k: DrawScope, gen: Float, yuk: Float, alfa: Float, t: Float) {
        if (alfa <= 0.01f) return
        val renk = Color(0xFFFFE888)
        for (i in 0 until ArkaPlanSistemi.ORTAM_BOCEK) {
            val q = i * 4
            val faz = bocek[q + 2]
            val x = 0.08f + bocek[q] * 0.84f + sin(t * 0.33f + faz) * 0.055f
            val y = 0.16f + bocek[q + 1] * 0.60f + cos(t * 0.27f + faz * 1.3f) * 0.040f
            val yan = sin(t * 1.15f + faz) * 0.5f + 0.5f
            val a = alfa * (0.25f + 0.75f * yan)
            if (a <= 0.02f) continue
            k.drawCircle(
                color = renk.copy(alpha = a * 0.22f),
                radius = 4.5f * bocek[q + 3],
                center = Offset(x * gen, y * yuk),
            )
            k.drawCircle(
                color = renk.copy(alpha = a * 0.85f),
                radius = 1.4f * bocek[q + 3],
                center = Offset(x * gen, y * yuk),
            )
        }
    }

    /** Yıldız parıltısı: sabit noktalar, alfa ile nefes alır. */
    private fun cizYildiz(k: DrawScope, gen: Float, yuk: Float, alfa: Float, t: Float) {
        if (alfa <= 0.01f) return
        for (i in 0 until ArkaPlanSistemi.ORTAM_YILDIZ) {
            val q = i * 4
            val faz = yildiz[q + 2]
            // Yalnızca gökyüzü bölgesi (üst %52)
            val x = yildiz[q]
            val y = yildiz[q + 1] * 0.52f
            val nefes = sin(t * 0.85f + faz) * 0.5f + 0.5f
            val a = alfa * (0.18f + 0.62f * nefes)
            if (a <= 0.02f) continue
            k.drawCircle(
                color = Color.White.copy(alpha = a),
                radius = 0.9f + yildiz[q + 3] * 1.1f,
                center = Offset(x * gen, y * yuk),
            )
        }
    }

    /** 0..uzunluk aralığına sarar (negatif değerler dahil). */
    private fun sar(deger: Float, uzunluk: Float): Float {
        if (uzunluk <= 0f) return 0f
        val k = deger % uzunluk
        return if (k < 0f) k + uzunluk else k
    }

    /** Test için: belirli bir parçacığın konumu. */
    fun tozKonumu(i: Int, zaman: Float): Pair<Float, Float> {
        val q = i * 4
        val faz = toz[q + 2]
        val x = toz[q] + sin(zaman * 0.24f + faz) * 0.028f
        val y = sar(toz[q + 1] - zaman * 0.0075f, 1f)
        return x to y
    }

    /** Test için: belirli bir ateş böceğinin parlaklığı. */
    fun bocekParlakligi(i: Int, zaman: Float): Float {
        val q = i * 4
        return abs(sin(zaman * 1.15f + bocek[q + 2]) * 0.5f + 0.5f)
    }
}
