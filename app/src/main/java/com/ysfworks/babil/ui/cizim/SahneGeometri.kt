package com.ysfworks.babil.ui.cizim

/**
 * Sahne koordinat modeli — TEK KAYNAK.
 *
 * Butun dikey olculer blok yuksekliginden (bh) turer. Basqa hicbir sabit
 * yok. Onceki surumde bh, ust yuz, golge ve taban bagimsiz sabitlerdi;
 * bu yuzden bloklar arasinda bosluk ve cakisma oluyordu.
 *
 * Dikey yerlesim (taban 0, yukari dogru negatif):
 *
 *   ustYuz  ----  blok.ust
 *   onYuz   ----  blok.ust + ustYuz
 *   golge   ----  blok.alt - golge
 *   blok.alt ---- tabanY - kat*bh
 */
class SahneGeometri(
    private val ekranGen: Float,
    private val ekranYuk: Float,
) {
    companion object {
        /** Ekranda kac blok satiri gorunur. */
        const val SATIR = 11f

        /** Ust yuz orani (blok yuksekligine gore). */
        const val UST_YUZ_ORAN = 0.12f

        /** Alt golge orani. */
        const val GOLGE_ORAN = 0.06f

        /** Taban cizgisi (ekranin bu oraninda). */
        const val TABAN_ORAN = 0.97f
    }

    /** Tek blok yuksekligi (piksel). */
    val bh: Float = if (ekranYuk > 0f && ekranYuk.isFinite()) ekranYuk / SATIR else 1f

    /** Ust yuz derinligi. */
    val ustYuz: Float = bh * UST_YUZ_ORAN

    /** Gorunur on yuz yuksekligi. */
    val onYuz: Float = bh - ustYuz

    /** Alt golge yuksekligi. */
    val golge: Float = bh * GOLGE_ORAN

    /** Taban cizgisi. */
    val tabanY: Float = if (ekranYuk > 0f) ekranYuk * TABAN_ORAN else 0f

    /** Sanal birim -> piksel yatay olcek. */
    val olcekX: Float =
        if (ekranGen > 0f && ekranGen.isFinite()) ekranGen / 1000f else 1f

    /** Sanal x -> ekran x. */
    fun x(sanalX: Float): Float = sanalX * olcekX

    /** Sanal genislik -> ekran genisligi. */
    fun gen(sanalGen: Float): Float = sanalGen * olcekX

    /** Bir blogun dikey konumu. */
    data class BlokYeri(val ust: Float, val alt: Float) {
        val yukseklik: Float get() = alt - ust
    }

    /**
     * [kat] katindaki blogun dikey konumu.
     *
     * [kamera] kac satir kaydirildigi. Kamera artinca bloklar asagi kayar.
     */
    fun blok(kat: Int, kamera: Float): BlokYeri {
        val guvenliKat = kat.toFloat()
        val guvenliKamera = if (kamera.isFinite()) kamera else 0f
        val alt = tabanY - (guvenliKat - guvenliKamera) * bh
        return BlokYeri(ust = alt - bh, alt = alt)
    }

    /** Gezinen blogun dikey konumu (kulenin bir ustu). */
    fun gezinenBlok(blokSayisi: Int, kamera: Float): BlokYeri =
        blok(blokSayisi, kamera)

    /** Kilavuz cizgisinin baslangici (gezinen blogun alt kenari). */
    fun kilavuzBas(blokSayisi: Int, kamera: Float): Float =
        gezinenBlok(blokSayisi, kamera).alt

    /** Kilavuz cizgisinin sonu (hedef blogun ust kenari). */
    fun kilavuzSon(blokSayisi: Int, kamera: Float): Float =
        blok(blokSayisi - 1, kamera).ust
}
