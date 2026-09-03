package com.siseptima.app.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID

/**
 * Speaks a suggestion out loud on behalf of the user and reports playback
 * progress (0f..1f) so the UI can animate the bubble's progress bar.
 */
class TextToSpeechManager(
    context: Context,
    private val onReady: () -> Unit = {}
) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
                isReady = true
                onReady()
            }
        }
    }

    fun speak(text: String, onProgress: (Float) -> Unit, onDone: () -> Unit) {
        val engine = tts
        if (!isReady || engine == null || text.isBlank()) {
            onDone()
            return
        }

        val utteranceId = UUID.randomUUID().toString()
        val totalLength = text.length.coerceAtLeast(1)
        val finish = onDone

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceIdCallback: String?) {
                onProgress(0f)
            }

            override fun onDone(utteranceIdCallback: String?) {
                onProgress(1f)
                finish()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceIdCallback: String?) {
                finish()
            }

            override fun onError(utteranceIdCallback: String?, errorCode: Int) {
                finish()
            }

            override fun onRangeStart(utteranceIdCallback: String?, start: Int, end: Int, frame: Int) {
                if (utteranceIdCallback == utteranceId) {
                    onProgress((end.toFloat() / totalLength).coerceIn(0f, 1f))
                }
            }
        })

        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
    }

    fun destroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
