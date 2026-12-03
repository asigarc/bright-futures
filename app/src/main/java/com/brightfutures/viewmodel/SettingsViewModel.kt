package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

/**
 * ViewModel que gestiona el estado de las preferencias de usuario y accesibilidad.
 */
class SettingsViewModel : ViewModel() {
    // Estado de los ajustes (con valores por defecto)
    var textSize = mutableStateOf(1f) // 1f es tamaño normal
    var isDarkMode = mutableStateOf(false)
    var isTextSpacing = mutableStateOf(false)
    var isFriendlyFont = mutableStateOf(false)
    var isTtsEnabled = mutableStateOf(true)
    var isVibration = mutableStateOf(true)
    var isSound = mutableStateOf(true)

    // Funciones para cambiar valores
    fun onTextSizeChange(newSize: Float) { textSize.value = newSize }
    fun toggleDarkMode(value: Boolean) { isDarkMode.value = value }
    fun toggleTextSpacing(value: Boolean) { isTextSpacing.value = value }
    /** Alterna el uso de tipografía apta para dislexia. */
    fun toggleFriendlyFont(value: Boolean) { isFriendlyFont.value = value }
    /** Alterna el uso de la función de Lector de Texto (Text-to-Speech). */
    fun toggleTts(value: Boolean) { isTtsEnabled.value = value }
    fun toggleVibration(value: Boolean) { isVibration.value = value }
    fun toggleSound(value: Boolean) { isSound.value = value }
}