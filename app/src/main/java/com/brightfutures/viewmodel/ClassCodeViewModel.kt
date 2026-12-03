package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.repository.UserRepositoy
import kotlinx.coroutines.launch

/**
 * Estado de la UI para la pantalla de Añadir Código de Clase.
 *
 * @property code El código de clase introducido.
 * @property isLoading Indicador de carga.
 * @property message Mensaje transitorio (ej: "Clase creada con éxito").
 */
data class ClassCodeUiState(
    val code: String = "",
    val isLoading: Boolean = false,
    val message: String? = null
)

/**
 * ViewModel encargado de la lógica para que el profesor cree y guarde nuevos códigos de clase.
 *
 * @property repository Repositorio de Usuarios ([UserRepositoy]) para la gestión de códigos.
 */
class ClassCodeViewModel(
    private val repository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(ClassCodeUiState())
    val uiState: State<ClassCodeUiState> = _uiState

    /** Actualiza el código de clase en el estado al escribir. */
    fun onCodeChange(code: String) {
        _uiState.value = _uiState.value.copy(code = code)
    }

    /**
     * Guarda el código de clase asignándolo al profesor actual.
     * @param owner El nombre de usuario del profesor que crea la clase.
     * @param onSuccess Callback que se ejecuta al finalizar la operación con éxito (para navegación).
     */
    fun saveClassCode(owner: String, onSuccess: () -> Unit = {}) {
        val code = _uiState.value.code.trim()
        if (code.isBlank()) {
            _uiState.value = _uiState.value.copy(message = "El código no puede estar vacío")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)
            try {
                repository.addClassCode(code, owner)

                _uiState.value = _uiState.value.copy(isLoading = false, message = "Clase creada con éxito")
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    message = "Error al guardar: ${e.message}"
                )
            }
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}