package com.example.media

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale
import java.util.UUID

private const val TAG = "VoiceoverEngine"

class VoiceoverEngine(private val context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }.onFailure {
            Log.e(TAG, "TTS init failed", it)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            _isReady.value = true
        } else {
            _isReady.value = false
        }
    }

    fun previewSpeak(
        text: String,
        languageTag: String,
        speed: Float,
        pitch: Float
    ) {
        val engine = tts ?: return
        if (!_isReady.value || text.isBlank()) return
        engine.language = Locale.forLanguageTag(languageTag)
        engine.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
        engine.setPitch(pitch.coerceIn(0.5f, 2.0f))
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }
            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
            }
        })
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "preview_${UUID.randomUUID()}")
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun synthesizeToWav(
        text: String,
        languageTag: String,
        speed: Float,
        pitch: Float,
        onComplete: (Uri, Long) -> Unit,
        onError: (String) -> Unit
    ) {
        val engine = tts
        if (engine == null || !_isReady.value) {
            onError("On-device Text-to-Speech engine is not ready yet.")
            return
        }
        if (text.isBlank()) {
            onError("Enter narration text before generating voiceover audio.")
            return
        }
        val dir = File(context.filesDir, "audio").apply { mkdirs() }
        val file = File(dir, "voiceover_${System.currentTimeMillis()}.wav")
        val utteranceId = "synth_${UUID.randomUUID()}"

        engine.language = Locale.forLanguageTag(languageTag)
        engine.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
        engine.setPitch(pitch.coerceIn(0.5f, 2.0f))
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                _isSpeaking.value = true
            }
            override fun onDone(id: String?) {
                _isSpeaking.value = false
                if (id == utteranceId && file.exists() && file.length() > 0L) {
                    val durationMs = readAudioDurationMs(file)
                    onComplete(Uri.fromFile(file), durationMs)
                } else {
                    onError("Voiceover file synthesis did not produce audio bytes.")
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                _isSpeaking.value = false
                onError("Unable to synthesize speech on this device voice engine.")
            }
        })

        val res = engine.synthesizeToFile(text, Bundle(), file, utteranceId)
        if (res != TextToSpeech.SUCCESS) {
            onError("Text-to-Speech synthesis request failed.")
        }
    }

    private fun readAudioDurationMs(file: File): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 4000L
        } catch (_: Exception) {
            4000L
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
