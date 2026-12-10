package com.example.data

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class SpeechAudioManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                isReady = true
            }
        }
    }

    fun speak(
        text: String,
        slow: Boolean = false,
        britishAccent: Boolean = false
    ) {
        if (!isReady || text.isBlank()) return
        val engine = tts ?: return
        engine.language = if (britishAccent) Locale.UK else Locale.US
        engine.setSpeechRate(if (slow) 0.68f else 0.96f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nouningo_tts_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
