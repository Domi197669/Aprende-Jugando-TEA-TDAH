package com.aprendejugando.app.core

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

object TtsManager : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ready = false

    fun init(ctx: Context) {
        tts = TextToSpeech(ctx.applicationContext, this)
    }

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, lang: String) {
        if (!ready || !SettingsManager.soundOn || text.isBlank()) return
        val locale = if (lang == "en") Locale.US else Locale("es", "ES")
        tts?.let {
            it.language = locale
            it.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_" + System.currentTimeMillis())
        }
    }

    fun speakPicto(picto: Picto, lang: String) {
        speak(picto.label(lang), lang)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
    }
}
