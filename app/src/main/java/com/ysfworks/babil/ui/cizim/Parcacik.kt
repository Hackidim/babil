package com.ysfworks.babil.ui.cizim

import kotlin.math.min
import kotlin.random.Random

enum class ParcacikTuru { KIL, ALTIN, MOLOZ }

/**
 * Tek bir parcalacik. Koordinatlar sanal oyun biriminde (0..1000 genislik),
 * yer cekimi asagi dogru pozitif yonde.
 */
class Parcacik(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val omur: Float,
    val boy: Float,
    val tur: ParcacikTuru,
) {
    var yas: Float = 0f
}

/**
 * Efekt parcaciklari.
 *
 * Tek bir efekt dili: 2-5 birimlik kareler, asagi yer cekimi, 0.6-0.9 sn
 * omur. Karisik efekt turu yok — bu, gorsel tutarliligi saglar.
 */
class ParcacikSistemi {

    companion object {
        /** Birim/sn^2 — asagi dogru. */
        const val YERCEKIMI = 1400f

        /** Ayni anda ekranda olabilecek en fazla parcalacik. */
        const val UST_SINIR = 120
    }

    private val _parcalar = ArrayList<Parcacik>(UST_SINIR)
    val parcalar: List<Parcacik> get() = _parcalar

    private val rastgele = Random.Default

    fun sayi(): Int = _parcalar.size

    fun kil(x: Float, y: Float, adet: Int) = uret(
        x, y, adet, ParcacikTuru.KIL,
        omur = 0.6f,
        boyAralik = 2f..3f,
        hizX = 120f,
        vyMin = 0f,
        vyMax = 20f,
    )

    fun altin(x: Float, y: Float, adet: Int) = uret(
        x, y, adet, ParcacikTuru.ALTIN,
        omur = 0.75f,
        boyAralik = 2f..4f,
        hizX = 220f,
        vyMin = -220f,
        vyMax = 220f,
    )

    fun moloz(x: Float, y: Float, adet: Int) = uret(
        x, y, adet, ParcacikTuru.MOLOZ,
        omur = 0.9f,
        boyAralik = 3f..5f,
        hizX = 60f,
        vyMin = -40f,
        vyMax = 0f,
    )

    private fun uret(
        x: Float,
        y: Float,
        adet: Int,
        tur: ParcacikTuru,
        omur: Float,
        boyAralik: ClosedFloatingPointRange<Float>,
        hizX: Float,
        vyMin: Float,
        vyMax: Float,
    ) {
        if (adet <= 0) return
        repeat(adet) {
            if (_parcalar.size >= UST_SINIR) return
            _parcalar.add(
                Parcacik(
                    x = x + rastgele.nextFloat() * 6f - 3f,
                    y = y + rastgele.nextFloat() * 4f - 2f,
                    vx = rastgele.nextFloat() * hizX * 2f - hizX,
                    vy = vyMin + rastgele.nextFloat() * (vyMax - vyMin),
                    omur = omur,
                    boy = boyAralik.start +
                        rastgele.nextFloat() * (boyAralik.endInclusive - boyAralik.start),
                    tur = tur,
                )
            )
        }
    }

    /**
     * dt saniye.
     *
     * Yas gercek dt ile ilerler (gercek zaman gecti), fizik ise kirpilmis
     * adimla hesaplanir. Boylece uygulama arka plandan dondugunde parcaciklar
     * ekrandan firlamaz ama omurleri de dogru sekilde dolar.
     */
    fun guncelle(dt: Float) {
        if (dt <= 0f || !dt.isFinite()) return
        val adim = min(dt, 0.05f)

        val gezen = _parcalar.iterator()
        while (gezen.hasNext()) {
            val p = gezen.next()
            p.vy += YERCEKIMI * adim
            p.x += p.vx * adim
            p.y += p.vy * adim
            p.yas += dt
            if (p.yas >= p.omur) gezen.remove()
        }
    }

    fun temizle() = _parcalar.clear()
}
