package com.ysfworks.babil.ui.cizim

/**
 * 9-slice bolme geometrisi.
 *
 * Cerceve gorselini 9 bolgeye ayirir: 4 kose (sabit boyut), 4 kenar
 * (tek yonde esner), 1 orta (iki yonde esner). Boylece tek PNG ile
 * her boyutta buton/panel yapilir ve cerceve bozulmaz.
 */
class DokuzBolme(
    kenar: Int,
    val kaynakGen: Int,
    val kaynakYuk: Int,
) {
    /** Etkin kenar kalinligi: gorselin yarisini asmaz, en az 1. */
    val kenar: Int = kenar.coerceIn(1, maxOf(1, minOf(kaynakGen, kaynakYuk) / 2))

    /** Tek bolge. */
    data class Bolge(
        val satir: Int,
        val sutun: Int,
        val kaynakSol: Float,
        val kaynakUst: Float,
        val kaynakGenislik: Float,
        val kaynakYukseklik: Float,
        val hedefGenislik: Float,
        val hedefYukseklik: Float,
    )

    /**
     * Hedef boyuta gore etkin kenar.
     *
     * Hedef kaynaktan kucukse kenar orantili kuculur; aksi halde kenar
     * hedefi kaplar ve orta bolge kaybolur (bozuk gorunum).
     */
    fun etkinKenar(hedefGen: Float, hedefYuk: Float): Int {
        if (hedefGen <= 0f || hedefYuk <= 0f) return 1
        val enKucukHedef = minOf(hedefGen, hedefYuk)
        // Kenar, hedefin yarisini asmamali
        val ustSinir = (enKucukHedef / 2f).toInt().coerceAtLeast(1)
        return minOf(kenar, ustSinir)
    }

    /**
     * Dokuz bolgeyi hedef boyuta gore uretir.
     *
     * Kaynak koordinatlari sabit; hedef boyutlar hesaplanir.
     */
    fun bolgeler(hedefGen: Float, hedefYuk: Float): List<Bolge> {
        val k = etkinKenar(hedefGen, hedefYuk).toFloat()
        val guvenliGen = hedefGen.coerceAtLeast(0f)
        val guvenliYuk = hedefYuk.coerceAtLeast(0f)

        // Hedef bolge boyutlari
        val ortaGen = (guvenliGen - 2f * k).coerceAtLeast(0f)
        val ortaYuk = (guvenliYuk - 2f * k).coerceAtLeast(0f)

        // Kaynak bolge boyutlari (sabit)
        val kaynakOrtaGen = (kaynakGen - 2f * k).coerceAtLeast(0f)
        val kaynakOrtaYuk = (kaynakYuk - 2f * k).coerceAtLeast(0f)

        val liste = ArrayList<Bolge>(9)
        for (satir in 0..2) {
            for (sutun in 0..2) {
                val kSol = if (sutun == 0) 0f
                           else if (sutun == 1) k
                           else kaynakGen - k
                val kUst = if (satir == 0) 0f
                           else if (satir == 1) k
                           else kaynakYuk - k

                val kGen = when (sutun) {
                    0 -> k
                    1 -> kaynakOrtaGen
                    else -> k
                }
                val kYuk = when (satir) {
                    0 -> k
                    1 -> kaynakOrtaYuk
                    else -> k
                }

                val hGen = when (sutun) {
                    0 -> k
                    1 -> ortaGen
                    else -> k
                }
                val hYuk = when (satir) {
                    0 -> k
                    1 -> ortaYuk
                    else -> k
                }

                liste.add(
                    Bolge(
                        satir = satir,
                        sutun = sutun,
                        kaynakSol = kSol.coerceAtLeast(0f),
                        kaynakUst = kUst.coerceAtLeast(0f),
                        kaynakGenislik = kGen.coerceAtLeast(0f),
                        kaynakYukseklik = kYuk.coerceAtLeast(0f),
                        hedefGenislik = hGen.coerceAtLeast(0f),
                        hedefYukseklik = hYuk.coerceAtLeast(0f),
                    )
                )
            }
        }
        return liste
    }
}
