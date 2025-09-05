package com.example.voice_payment_app

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.*

class TextToSpeechHelper(private val context: Context) {

    private var textToSpeech: TextToSpeech? = null
    private var isReady = false
    private var currentlySpeaking = false
    var onSpeechStarted: (() -> Unit)? = null
    var onSpeechStopped: (() -> Unit)? = null
    var onSpeechError: ((String) -> Unit)? = null
    var onReady: (() -> Unit)? = null
    var onSpeakingStateChanged: ((Boolean) -> Unit)? = null

    init {
        setupTextToSpeech()
    }

    private fun setupTextToSpeech() {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val languageResult = textToSpeech?.setLanguage(Locale.getDefault())

                if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
                    languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    onSpeechError?.invoke("Language not supported")
                    Log.e("TTS", "Language not supported")
                } else {
                    isReady = true
                    onReady?.invoke()
                    Log.d("TTS", "Text-to-Speech is ready")

                    textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            currentlySpeaking = true
                            onSpeakingStateChanged?.invoke(true) // Add this line
                            onSpeechStarted?.invoke()
                            Log.d("TTS", "Speech started")
                        }

                        override fun onDone(utteranceId: String?) {
                            currentlySpeaking = false
                            onSpeakingStateChanged?.invoke(false) // Add this line
                            onSpeechStopped?.invoke()
                            Log.d("TTS", "Speech stopped (finished)")
                        }

                        override fun onError(utteranceId: String?) {
                            currentlySpeaking = false
                            onSpeakingStateChanged?.invoke(false) // Add this line
                            onSpeechError?.invoke("Speech error occurred")
                            Log.e("TTS", "Speech error")
                        }
                    })
                }
            } else {
                onSpeechError?.invoke("Failed to initialize Text-to-Speech")
                Log.e("TTS", "TTS initialization failed")
            }
        }
    }

    fun speakText(text: String) {
        if (!isReady) {
            onSpeechError?.invoke("Text-to-Speech not ready yet")
            return
        }

        if (text.isEmpty()) {
            onSpeechError?.invoke("No text provided")
            return
        }

        try {
            val utteranceId = "speech_${System.currentTimeMillis()}"
            val result = textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)

            if (result == TextToSpeech.ERROR) {
                onSpeechError?.invoke("Failed to start speaking")
            }
        } catch (e: Exception) {
            onSpeechError?.invoke("Error: ${e.message}")
        }
    }


    fun stopSpeaking() {
        textToSpeech?.stop()
        currentlySpeaking = false
        onSpeakingStateChanged?.invoke(false) // Add this line
        onSpeechStopped?.invoke()
        Log.d("TTS", "Speech stopped (manually)")
    }

    fun isSpeaking(): Boolean {
        return currentlySpeaking
    }


    fun isReady(): Boolean {
        return isReady
    }

    fun getStatus(): String {
        return when {
            !isReady -> "Not Ready"
            currentlySpeaking -> "Speaking"
            else -> "Ready"
        }
    }

    fun setSpeechSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(0.1f, 3.0f)
        textToSpeech?.setSpeechRate(safeSpeed)
    }

    fun setVoicePitch(pitch: Float) {
        val safePitch = pitch.coerceIn(0.1f, 2.0f)
        textToSpeech?.setPitch(safePitch)
    }

    fun cleanup() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isReady = false
        currentlySpeaking = false
        Log.d("TTS", "TTS cleaned up")
    }
}
