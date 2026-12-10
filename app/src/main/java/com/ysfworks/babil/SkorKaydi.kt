package com.ysfworks.babil

import android.content.Context

/** En iyi skor gibi küçük verileri cihazda saklar. */
class SkorKaydi(context: Context) {

    private val tercihler =
        context.applicationContext.getSharedPreferences("babil_kayit", Context.MODE_PRIVATE)

    /** En yüksek skor. */
    var rekor: Int
        get() = tercihler.getInt("rekor", 0)
        set(deger) {
            tercihler.edit().putInt("rekor", deger).apply()
        }

    /** Ulasilan en yuksek kat sayisi. */
    var enIyiKat: Int
        get() = tercihler.getInt("en_iyi_kat", 0)
        set(deger) {
            tercihler.edit().putInt("en_iyi_kat", deger).apply()
        }

    /** Toplam oynanan oyun sayisi. */
    var oynananOyun: Int
        get() = tercihler.getInt("oyun_sayisi", 0)
        set(deger) {
            tercihler.edit().putInt("oyun_sayisi", deger).apply()
        }

    /** Oyun bittiginde cagrilir; yeni rekor kirildiysa true doner. */
    fun kaydet(skor: Int, kat: Int): Boolean {
        oynananOyun += 1
        if (kat > enIyiKat) enIyiKat = kat
        if (skor > rekor) {
            rekor = skor
            return true
        }
        return false
    }
}
