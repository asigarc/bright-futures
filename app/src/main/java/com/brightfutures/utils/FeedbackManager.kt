package com.brightfutures.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import com.brightfutures.viewmodel.SettingsViewModel
import java.util.Locale

class FeedbackManager(
    private val context: Context,
    private val settingsViewModel: SettingsViewModel
) {
    private var tts: TextToSpeech? = null
    private var isLoaded = false

    private var defaultLocale: Locale = Locale.ENGLISH

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Inicializamos con el default
                tts?.setLanguage(defaultLocale)
                isLoaded = true
            }
        }
    }

    fun updateLanguageFromClassCode(classCode: String) {
        if (!isLoaded || tts == null) return

        // Determinamos el idioma base según la clase
        defaultLocale = if (classCode.trim().uppercase().endsWith("F")) {
            Locale.FRANCE
        } else {
            Locale.ENGLISH
        }

        // Aplicamos el idioma base
        tts?.setLanguage(defaultLocale)
    }

    fun stop() {
        if (isLoaded) tts?.stop()
    }

    fun speak(
        text: String,
        force: Boolean = true,
        language: Locale? = null,
        queueMode: Int = TextToSpeech.QUEUE_FLUSH
    ) {
        if (isLoaded) {
            if (force || settingsViewModel.isTtsEnabled.value) {

                // Lógica de cambio de idioma
                val targetLocale = language ?: defaultLocale
                try {
                    tts?.let {
                        if (it.language != targetLocale) {
                            it.setLanguage(targetLocale)
                        }
                        it.speak(text, queueMode, null, null)
                    }
                } catch (e: Exception) {
                    Log.e("TTS", "Error al hablar: ${e.message}")
                }
            }
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}