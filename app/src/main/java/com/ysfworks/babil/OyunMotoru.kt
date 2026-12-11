package com.ysfworks.babil

import kotlin.math.abs
import kotlin.random.Random

/** Oyunun bulunduğu aşama. */
enum class Faz { HAZIR, OYNANIYOR, BITTI }

/** Oyunun neden bittiği. */
enum class BitisSebebi { YOK, ISKA, KUCUK, COKUS }

/** Kuleye yerleşmiş bir blok. Tüm değerler sanal birim (0..SANAL_GENISLIK). */
data class Blok(
    val x: Float,
    val genislik: Float,
    val kat: Int,
    val altin: Boolean = false
)

enum class EfektTuru { MUKEMMEL, KESIK, ALTIN }

/** Vuruş anında kısa süre gösterilen parıltı. */
class Efekt(
    val x: Float,
    val genislik: Float,
    val kat: Int,
    val tur: EfektTuru
) {
    var yas: Float = 0f
}

/**
 * Oyunun tüm mantığı burada. Hiçbir Compose/Android sınıfı kullanmaz,
 * böylece çizimden bağımsız kalır.
 */
class OyunMotoru {

    companion object {
        const val SANAL_GENISLIK = 1000f
        const val BASLANGIC_GENISLIK = 480f
        /** Bu kadar yakınlıkta bırakılan blok "mükemmel" sayılır. */
        const val MUKEMMEL_TOLERANS = 20f
        /** Kaçıncı kattan sonra Babil'in Laneti devreye girer. */
        const val LANET_ESIK = 25
        /** Altın blokla kazanılan ek genişlik. */
        const val ALTIN_BUYUME = 80f
        /** Ekranda kaç blok satırı görünsün. */
        const val GORUNEN_SATIR = 14f
    }

    val bloklar = ArrayList<Blok>()
    val efektler = ArrayList<Efekt>()

    var faz: Faz = Faz.HAZIR
        private set
    var skor: Int = 0
        private set
    var kombo: Int = 0
        private set
    var enIyiKombo: Int = 0
        private set
    var lanet: Float = 0f
        private set
    var lanetAktif: Boolean = false
        private set
    var sonOlcu: Int = 0
        private set
    var bitisSebebi: BitisSebebi = BitisSebebi.YOK
        private set

    /**
     * Duraklatma oyunun sonucunu degistirmez; bu yuzden Faz'a eklenmez.
     * Sadece zamanin akmadigi ayri bir UI durumudur.
     */
    var duraklatildi: Boolean = false
        private set

    /** Cokus sahnelemesinin basladigi an (ms). 0 = cokus yok. */
    var cokusBaslangicZamani: Long = 0L
        private set

    var aktifX: Float = 0f
        private set
    var aktifGenislik: Float = BASLANGIC_GENISLIK
        private set
    var aktifAltin: Boolean = false
        private set
    var geziniyor: Boolean = false
        private set

    /** Kameranın kaç satır kaydığı (yumuşak takip). */
    var kameraSatir: Float = 0f
        private set

    var gecenSure: Float = 0f
        private set

    private var yon = 1f
    private var hiz = 300f
    private var altinSayac = 0
    private val rastgele = Random.Default

    init {
        hazirla()
    }

    /** Menüde duran, kendi kendine gezinen vitrin durumu. */
    fun hazirla() {
        bloklar.clear()
        efektler.clear()
        skor = 0
        kombo = 0
        enIyiKombo = 0
        lanet = 0f
        lanetAktif = false
        sonOlcu = 0
        bitisSebebi = BitisSebebi.YOK
        duraklatildi = false
        cokusBaslangicZamani = 0L
        kameraSatir = 0f
        gecenSure = 0f

        bloklar.add(
            Blok(
                x = (SANAL_GENISLIK - BASLANGIC_GENISLIK) / 2f,
                genislik = BASLANGIC_GENISLIK,
                kat = 0
            )
        )
        altinSayac = rastgele.nextInt(8, 14)
        aktifGenislik = BASLANGIC_GENISLIK
        aktifAltin = false
        aktifX = 0f
        yon = 1f
        hiz = 320f
        geziniyor = true
        faz = Faz.HAZIR
    }

    fun basla() {
        hazirla()
        faz = Faz.OYNANIYOR
    }

    /** Ekrana dokunulduğunda. */
    fun dokun() {
        if (duraklatildi) return
        when (faz) {
            Faz.HAZIR -> basla()
            Faz.OYNANIYOR -> birak()
            Faz.BITTI -> Unit
        }
    }

    /** Oyunu duraklatir. Sadece oynanirken anlamlidir. */
    fun duraklat() {
        if (faz == Faz.OYNANIYOR) duraklatildi = true
    }

    /** Duraklatmayi kaldirir. */
    fun devamEt() {
        duraklatildi = false
    }

    /** Gezinen bloğu bırakır ve sonucu işler. */
    fun birak() {
        if (faz != Faz.OYNANIYOR || !geziniyor) return
        val ust = bloklar.last()

        val sol = maxOf(aktifX, ust.x)
        val sag = minOf(aktifX + aktifGenislik, ust.x + ust.genislik)

        // Hiç örtüşme yok: kule devrildi.
        if (sag - sol <= 1f) {
            geziniyor = false
            bitisSebebi = BitisSebebi.ISKA
            faz = Faz.BITTI
            efektler.add(
                Efekt(aktifX + aktifGenislik / 2f, aktifGenislik, bloklar.size, EfektTuru.KESIK)
            )
            return
        }

        val fark = abs(aktifX - ust.x)
        val mukemmel = fark <= MUKEMMEL_TOLERANS

        var yeniX = sol
        var yeniGenislik = sag - sol

        // Cezayi yumusat: kaybin tamami degil %85'i uygulanir, boylece
        // tek bir hata oyunu bitirmez.
        if (!mukemmel) {
            val kayip = (ust.genislik - yeniGenislik) * 0.85f
            val korunan = ust.genislik - kayip
            val fark = (ust.genislik - korunan) / 2f
            yeniX = (ust.x + fark).coerceIn(0f, SANAL_GENISLIK - korunan)
            yeniGenislik = korunan
        }

        if (mukemmel) {
            kombo++
            if (kombo > enIyiKombo) enIyiKombo = kombo
            yeniGenislik = aktifGenislik
            yeniX = ust.x

            if (aktifAltin) {
                val hedef = (yeniGenislik + ALTIN_BUYUME).coerceAtMost(SANAL_GENISLIK * 0.85f)
                val buyume = hedef - yeniGenislik
                yeniGenislik = hedef
                yeniX = (yeniX - buyume / 2f).coerceIn(0f, SANAL_GENISLIK - yeniGenislik)
            }
            skor += 10 + kombo * 5
            efektler.add(
                Efekt(
                    yeniX + yeniGenislik / 2f,
                    yeniGenislik,
                    bloklar.size,
                    if (aktifAltin) EfektTuru.ALTIN else EfektTuru.MUKEMMEL
                )
            )
        } else {
            kombo = 0
            skor += 10
            efektler.add(
                Efekt(yeniX + yeniGenislik / 2f, yeniGenislik, bloklar.size, EfektTuru.KESIK)
            )
        }

        bloklar.add(Blok(yeniX, yeniGenislik, bloklar.size, aktifAltin))
        sonOlcu = bloklar.size

        // Lanet aktifse iyi bir yerleştirme biraz nefes verir.
        if (lanetAktif) lanet = (lanet - 0.11f).coerceAtLeast(0f)

        yeniAktifBlok()
    }

    private fun yeniAktifBlok() {
        val ust = bloklar.last()
        aktifGenislik = ust.genislik
        if (aktifGenislik < 14f) {
            geziniyor = false
            bitisSebebi = BitisSebebi.KUCUK
            faz = Faz.BITTI
            return
        }

        altinSayac--
        aktifAltin = if (altinSayac <= 0) {
            altinSayac = rastgele.nextInt(9, 15)
            true
        } else {
            false
        }

        hiz = (300f + bloklar.size * 14f).coerceAtMost(980f)

        // Blok sırayla iki kenardan gelir; hızda küçük bir sapma olsun.
        if (bloklar.size % 2 == 0) {
            aktifX = 0f
            yon = 1f
        } else {
            aktifX = SANAL_GENISLIK - aktifGenislik
            yon = -1f
        }
        hiz *= 1f + (rastgele.nextFloat() - 0.5f) * 0.12f
        geziniyor = true
    }

    /** Her karede çağrılır. dt saniye cinsinden. */
    fun guncelle(dt: Float) {
        if (duraklatildi) return
        val adim = dt.coerceIn(0f, 0.05f)

        val gezen = efektler.iterator()
        while (gezen.hasNext()) {
            val e = gezen.next()
            e.yas += adim
            if (e.yas > 0.55f) gezen.remove()
        }

        if (faz != Faz.OYNANIYOR) {
            // Menüde de blok usulca gezinsin (vitrin).
            if (faz == Faz.HAZIR && geziniyor) {
                aktifX += yon * 220f * adim
                val sinir = SANAL_GENISLIK - aktifGenislik
                if (aktifX < 0f) { aktifX = 0f; yon = 1f }
                if (aktifX > sinir) { aktifX = sinir; yon = -1f }
            }
            return
        }

        gecenSure += adim

        if (geziniyor) {
            aktifX += yon * hiz * adim
            val sinir = SANAL_GENISLIK - aktifGenislik
            if (aktifX < 0f) { aktifX = 0f; yon = 1f }
            if (aktifX > sinir) { aktifX = sinir; yon = -1f }
        }

        // Babil'in Laneti: yükseldikçe taban çöker.
        if (bloklar.size >= LANET_ESIK) {
            lanetAktif = true
            lanet += adim * (0.042f + bloklar.size * 0.0026f)
            if (lanet >= 1f) {
                lanet = 1f
                geziniyor = false
                bitisSebebi = BitisSebebi.COKUS
                cokusBaslangicZamani = System.currentTimeMillis()
                faz = Faz.BITTI
            }
        }

        // Gezinen blok ekranin ~%38'inde sabit kalsin diye kamera
        // 7. kattan sonra takip etmeye baslar.
        val hedef = maxOf(0f, bloklar.size - 7f)
        kameraSatir += (hedef - kameraSatir) * minOf(1f, adim * 7f)
    }

    /** Menüye dönerken. */
    fun sifirla() = hazirla()
}
