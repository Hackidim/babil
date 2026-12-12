package com.ysfworks.babil

import android.content.Context

/** En iyi skor, ayarlar ve istatistikleri cihazda saklar. */
class SkorKaydi(context: Context) {

    companion object {
        /** Ses seviyesini 0..1 araligina kirpar. */
        fun seviyeKirp(deger: Float): Float = deger.coerceIn(0f, 1f)

        /** Toplam kat birikimi. */
        fun katEkle(mevcut: Int, yeni: Int): Int = mevcut + yeni

        /** En iyi kombo sadece artabilir. */
        fun komboGuncelle(mevcut: Int, yeni: Int): Int = maxOf(mevcut, yeni)
    }

    private val baglam = context.applicationContext

    private val tercihler =
        baglam.getSharedPreferences("babil_kayit", Context.MODE_PRIVATE)

    /**
     * Sistemde animasyonlar kapali mi.
     *
     * Settings.Global.ANIMATOR_DURATION_SCALE == 0 ise animasyonlar
     * kapatilmistir (erisilebilirlik). Bu durumda canli arka planin
     * VARSAYILANI kapali olur.
     */
    private fun sistemAnimasyonKapali(): Boolean = runCatching {
        android.provider.Settings.Global.getFloat(
            baglam.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }.getOrDefault(false)

    private fun yaz(anahtar: String, deger: Any) {
        val editor = tercihler.edit()
        when (deger) {
            is Int -> editor.putInt(anahtar, deger)
            is Boolean -> editor.putBoolean(anahtar, deger)
            is Float -> editor.putFloat(anahtar, deger)
            else -> return
        }
        editor.apply()
    }

    // --- Skor ---

    /** En yuksek skor. */
    var rekor: Int
        get() = tercihler.getInt("rekor", 0)
        set(deger) = yaz("rekor", deger)

    /** Ulasilan en yuksek kat sayisi. */
    var enIyiKat: Int
        get() = tercihler.getInt("en_iyi_kat", 0)
        set(deger) = yaz("en_iyi_kat", deger)

    /** Toplam oynanan oyun sayisi. */
    var oynananOyun: Int
        get() = tercihler.getInt("oyun_sayisi", 0)
        set(deger) = yaz("oyun_sayisi", deger)

    /** Tum oyunlarda dizilen toplam kat. */
    var toplamKat: Int
        get() = tercihler.getInt("toplam_kat", 0)
        set(deger) = yaz("toplam_kat", deger)

    /** Tum zamanlarin en iyi kombosu. */
    var enIyiKombo: Int
        get() = tercihler.getInt("en_iyi_kombo", 0)
        set(deger) = yaz("en_iyi_kombo", deger)

    /** Ortalama kat — istatistik ekrani icin. */
    val ortalamaKat: Int
        get() = if (oynananOyun <= 0) 0 else toplamKat / oynananOyun

    // --- Ayarlar ---

    var sesAcik: Boolean
        get() = tercihler.getBoolean("ses_acik", true)
        set(deger) = yaz("ses_acik", deger)

    var titresimAcik: Boolean
        get() = tercihler.getBoolean("titresim_acik", true)
        set(deger) = yaz("titresim_acik", deger)

    /**
     * Canli (animasyonlu) arka plan.
     *
     * Varsayilan: sistem animasyonlari acikken `true`, kapaliyken `false`.
     * Kullanici sectikten sonra secimi hatirlanir.
     */
    var animasyonluArkaPlan: Boolean
        get() = tercihler.getBoolean("anim_arkaplan", !sistemAnimasyonKapali())
        set(deger) = yaz("anim_arkaplan", deger)

    /** 0..1 arasi ses seviyesi. */
    var sesSeviyesi: Float
        get() = tercihler.getFloat("ses_seviyesi", 0.85f)
        set(deger) = yaz("ses_seviyesi", seviyeKirp(deger))

    // --- Kayit ---

    /** Oyun bittiginde cagrilir; yeni rekor kirildiysa true doner. */
    fun kaydet(skor: Int, kat: Int, kombo: Int = 0): Boolean {
        oynananOyun = oynananOyun + 1
        toplamKat = katEkle(toplamKat, kat)
        enIyiKombo = komboGuncelle(enIyiKombo, kombo)
        if (kat > enIyiKat) enIyiKat = kat
        if (skor > rekor) {
            rekor = skor
            return true
        }
        return false
    }

    /** Istatistikleri sifirlar. Ayarlar korunur. */
    fun sifirla() {
        rekor = 0
        enIyiKat = 0
        oynananOyun = 0
        toplamKat = 0
        enIyiKombo = 0
    }
}
