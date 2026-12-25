package com.harshcode.newsly.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

class TTSManager(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var textChunks = listOf<String>()
    private var currentChunkIndex = 0
    var isPaused = false
        private set
    var isSpeaking = false
        private set

    init {
        initTTS()
    }

    private fun initTTS() {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                isInitialized = true
                setupProgressListener()
            } else {
                isInitialized = false
            }
        }
    }

    fun setPitch(pitch: Float) {
        tts?.setPitch(pitch)
    }

    fun setSpeechRate(rate: Float) {
        tts?.setSpeechRate(rate)
    }

    fun setLanguage(locale: Locale) {
        tts?.language = locale
    }

    fun getAvailableVoices(): List<Voice> {
        return tts?.voices?.toList() ?: emptyList()
    }

    fun setVoice(voice: Voice) {
        tts?.voice = voice
    }

    private fun setupProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                isSpeaking = true
            }

            override fun onDone(utteranceId: String?) {
                if (!isPaused) {
                    currentChunkIndex++
                    if (currentChunkIndex < textChunks.size) {
                        speakNextChunk()
                    } else {
                        isSpeaking = false
                        currentChunkIndex = 0
                    }
                }
            }

            override fun onError(utteranceId: String?) {
                isSpeaking = false
            }
        })
    }

    fun startSpeaking(text: String) {
        if (tts == null || !isInitialized) {
            initTTS()
            // Wait briefly or attempt speak when initialized
            textChunks = text.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
            currentChunkIndex = 0
            isPaused = false
            if (isInitialized) {
                speakNextChunk()
            }
            return
        }
        textChunks = text.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        currentChunkIndex = 0
        isPaused = false
        speakNextChunk()
    }

    private fun speakNextChunk() {
        if (currentChunkIndex < textChunks.size && !isPaused) {
            val params = android.os.Bundle()
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, currentChunkIndex.toString())
            tts?.speak(textChunks[currentChunkIndex], TextToSpeech.QUEUE_FLUSH, params, currentChunkIndex.toString())
        }
    }

    fun pause() {
        isPaused = true
        tts?.stop()
    }

    fun resume() {
        if (isPaused) {
            isPaused = false
            speakNextChunk()
        }
    }

    fun stop() {
        isPaused = false
        isSpeaking = false
        currentChunkIndex = 0
        tts?.stop()
    }

    fun close() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
        isSpeaking = false
        isPaused = false
    }
}
