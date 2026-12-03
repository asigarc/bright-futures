package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.repository.UserRepositoy
import kotlinx.coroutines.launch

/**
 * Estado de la UI para las acciones masivas del profesor (ej. resetear puntos).
 *
 * @property message Mensaje transitorio (éxito o error).
 * @property isLoading Indicador de carga.
 */
data class ActionUiState(
    val message: String? = null,
    val isLoading: Boolean = false
)

/**
 * ViewModel que maneja las acciones administrativas de alto nivel ejecutadas por el profesor,
 * como resetear puntos de toda la clase.
 *
 * @property userRepository Repositorio de Usuarios ([UserRepositoy]).
 */
class ProfesorActionsViewModel(
    private val userRepository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(ActionUiState())
    val uiState: State<ActionUiState> = _uiState

    /**
     * Resetea la puntuación de todos los alumnos de una clase a cero.
     * @param classCode El código de la clase a resetear.
     */
    fun resetPointsForClass(classCode: String) {
        if (classCode.isBlank()) {
            _uiState.value = _uiState.value.copy(message = "Código de clase no válido.")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true)

        viewModelScope.launch {
            try {
                userRepository.resetClassPoints(classCode)
                _uiState.value = _uiState.value.copy(
                    message = "Puntos reseteados para la clase $classCode correctamente.",
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Error al resetear puntos: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}