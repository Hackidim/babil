package com.ysfworks.babil

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Harici ses dosyası kullanmadan, sistemin hazır tonlarıyla basit efektler.
 * Her çağrı korumalı; ses çalmazsa oyun yine sorunsuz çalışır.
 */
class Ses {

    private var uretici: ToneGenerator? = null

    init {
        runCatching {
            uretici = ToneGenerator(AudioManager.STREAM_MUSIC, 55)
        }
    }

    private fun cal(tur: Int, sureMs: Int) {
        runCatching { uretici?.startTone(tur, sureMs) }
    }

    fun vurus() = cal(ToneGenerator.TONE_PROP_BEEP, 55)
    fun mukemmel() = cal(ToneGenerator.TONE_PROP_ACK, 60)
    fun altin() = cal(ToneGenerator.TONE_PROP_BEEP2, 90)
    fun cokus() = cal(ToneGenerator.TONE_PROP_NACK, 260)
    fun basla() = cal(ToneGenerator.TONE_PROP_PROMPT, 80)

    fun birak() {
        runCatching { uretici?.release() }
        uretici = null
    }
}
