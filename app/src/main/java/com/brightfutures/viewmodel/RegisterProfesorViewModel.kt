package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Usuario
import com.brightfutures.repository.UserRepositoy
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Estado de la UI para el proceso de Solicitud de Registro de Profesor.
 *
 * @property username Nombre de usuario.
 * @property password Contraseña.
 * @property isLoading Indicador de carga.
 * @property message Mensaje transitorio (éxito/error).
 * @property isSuccess Indica si la solicitud fue enviada exitosamente.
 */
data class RegisterProfesorUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val message: String? = null,
    val isSuccess: Boolean = false
)

/**
 * ViewModel encargado de la lógica del proceso de registro para profesores.
 * La cuenta creada se marca como PENDIENTE de aprobación por el administrador.
 *
 * @property repository Repositorio de Usuarios ([UserRepositoy]).
 */
class RegisterProfesorViewModel(
    private val repository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    var uiState = mutableStateOf(RegisterProfesorUiState())
        private set

    fun onUsernameChange(text: String) {
        uiState.value = uiState.value.copy(username = text)
    }

    fun onPasswordChange(text: String) {
        uiState.value = uiState.value.copy(password = text)
    }

    /**
     * Envía la solicitud de registro de profesor a la base de datos.
     */
    fun register() {
        val state = uiState.value

        if (state.username.isBlank() || state.password.isBlank()) {
            uiState.value = state.copy(message = "Rellena todos los campos")
            return
        }

        viewModelScope.launch {
            uiState.value = state.copy(isLoading = true)
            try {
                // 1. Verificar si ya existe
                if (repository.userExists(state.username)) {
                    uiState.value = state.copy(isLoading = false, message = "El usuario ya existe")
                    return@launch
                }

                // 2. Crear usuario PENDIENTE DE APROBACIÓN
                val newProfesor = Usuario(
                    id = UUID.randomUUID().toString(),
                    nombre = state.username,
                    contraseña = state.password,
                    rol = "profesor",
                    esProfesor = true,
                    isApproved = false,
                    puntos = 0,
                    monedas = 0
                )

                repository.addUser(newProfesor)

                uiState.value = state.copy(
                    isLoading = false,
                    isSuccess = true,
                    message = "Solicitud enviada. Espera a que el Director te apruebe."
                )

            } catch (e: Exception) {
                uiState.value = state.copy(isLoading = false, message = "Error: ${e.message}")
            }
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        uiState.value = uiState.value.copy(message = null)
    }
}