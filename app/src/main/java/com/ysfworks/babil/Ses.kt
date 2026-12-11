package com.ysfworks.babil

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import kotlin.random.Random

/**
 * Ses efektleri.
 *
 * WAV dosyalari araclar/ses-uret.py ile sentezlenir ve res/raw altina yazilir.
 * SoundPool dusuk gecikmeyle calar; oyun icin MediaPlayer'dan cok daha uygun.
 */
class Ses(private val baglam: Context) {

    private val havuz: SoundPool
    private val kimlikler = HashMap<Int, Int>()
    private var hazir = false
    private var acik = true

    /** Ses seviyesi 0..1 */
    private var sesSeviyesi = 0.85f

    private val rastgele = Random(System.nanoTime())

    init {
        val nitelikler = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        havuz = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(nitelikler)
            .build()

        havuz.setOnLoadCompleteListener { _, _, durum ->
            if (durum == 0) hazir = true
        }

        listOf(
            R.raw.sfx_vurus,
            R.raw.sfx_mukemmel,
            R.raw.sfx_altin,
            R.raw.sfx_cokus,
            R.raw.sfx_basla,
            R.raw.sfx_buton,
            R.raw.sfx_kombo,
            R.raw.sfx_uyari,
        ).forEach { kaynak ->
            runCatching { havuz.load(baglam, kaynak, 1) }
                .onSuccess { kimlikler[kaynak] = it }
        }
    }

    private fun cal(kaynak: Int, ses: Float = sesSeviyesi, perde: Float = 1f) {
        if (!acik) return
        val kimlik = kimlikler[kaynak] ?: return
        runCatching {
            val akis = havuz.play(kimlik, ses, ses, 1, 0, perde.coerceIn(0.5f, 2f))
            if (akis == 0 && !hazir) {
                // Henuz yuklenmediyse kisa bir gecikmeyle tekrar dene.
                Handler(Looper.getMainLooper()).postDelayed({
                    runCatching {
                        havuz.play(kimlik, ses, ses, 1, 0, perde.coerceIn(0.5f, 2f))
                    }
                }, 45)
            }
        }
    }

    /** Blogun oturma sesi. Perde hafifce rastgele: tekrar hissini kirar. */
    fun vurus() = cal(R.raw.sfx_vurus, sesSeviyesi * 0.95f, 0.94f + rastgele.nextFloat() * 0.14f)

    fun mukemmel() = cal(R.raw.sfx_mukemmel, sesSeviyesi, 0.97f + rastgele.nextFloat() * 0.08f)

    fun altin() = cal(R.raw.sfx_altin, sesSeviyesi)

    fun cokus() = cal(R.raw.sfx_cokus, sesSeviyesi)

    fun basla() = cal(R.raw.sfx_basla, sesSeviyesi * 0.9f)

    fun buton() = cal(R.raw.sfx_buton, sesSeviyesi * 0.7f)

    /** Kombo arttikca perde yukselir. */
    fun kombo(seviye: Int) {
        val perde = (1f + (seviye.coerceAtMost(8)) * 0.055f)
        cal(R.raw.sfx_kombo, sesSeviyesi * 0.75f, perde)
    }

    /** Tehlike uyarisi: lanet cubugu dolarken. */
    fun uyari() = cal(R.raw.sfx_uyari, sesSeviyesi * 0.6f)

    // --- Muzik ---
    private var muzik: MediaPlayer? = null
    private var muzikAcik = true

    /** Dongu muzigini baslatir (ilk cagrida yukler). */
    fun muzikBaslat() {
        if (!acik || !muzikAcik) return
        if (muzik == null) {
            runCatching {
                muzik = MediaPlayer.create(baglam, R.raw.muzik_dongu)?.apply {
                    isLooping = true
                    setVolume(0.35f, 0.35f)
                }
            }
        }
        runCatching { muzik?.start() }
    }

    fun muzikDurdur() {
        runCatching { muzik?.pause() }
    }

    fun muzikBirak() {
        runCatching {
            muzik?.stop()
            muzik?.release()
        }
        muzik = null
    }

    fun sessizeAl(sessiz: Boolean) {
        acik = !sessiz
        if (sessiz) {
            runCatching { havuz.autoPause() }
            runCatching { muzik?.pause() }
        } else {
            runCatching { havuz.autoResume() }
            muzikBaslat()
        }
    }

    fun birak() {
        muzikBirak()
        runCatching { havuz.release() }
    }
}
