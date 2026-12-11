package com.ysfworks.babil.ui

/**
 * Uygulamanin ekranlari.
 *
 * Navigasyon kutuphanesi yok: 7 ekran icin fazla agir. Tek Activity icinde
 * `when` ile yonetilir. Ayarlar ve Istatistik hem menuden hem duraklatmadan
 * acilabildigi icin geri donus hedefini tasirlar.
 */
sealed interface Ekran {
    data object Acilis : Ekran
    data object Menu : Ekran
    data object Oyun : Ekran
    data object Duraklatma : Ekran

    data class Bitis(
        val skor: Int,
        val kat: Int,
        val sebep: com.ysfworks.babil.BitisSebebi,
        val yeniRekor: Boolean,
    ) : Ekran

    data class Ayarlar(val onceki: Ekran = Menu) : Ekran
    data class Istatistik(val onceki: Ekran = Menu) : Ekran
}
