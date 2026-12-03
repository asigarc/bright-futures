package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.LoginUiState
import kotlinx.coroutines.launch
import com.brightfutures.model.Usuario

/**
 * ViewModel encargado de la lógica de autenticación (Login) para alumnos y profesores.
 *
 * @property repository Repositorio de Usuarios ([UserRepositoy]) para la validación de credenciales.
 */
class LoginViewModel(
    private val repository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(LoginUiState())
    val uiState: State<LoginUiState> = _uiState

    fun onUsernameChange(value: String) {
        _uiState.value = _uiState.value.copy(username = value)
    }

    fun onClassCodeChange(value: String) {
        _uiState.value = _uiState.value.copy(classCode = value)
    }

    /**
     * Intenta validar las credenciales de un alumno (nombre y código de clase).
     *
     * @param onSuccess Callback de navegación si el login es exitoso.
     */
    fun validateAlumnoLogin(onSuccess: () -> Unit = {}) {
        val currentState = _uiState.value

        if (currentState.username.isBlank() || currentState.classCode.isBlank()) {
            _uiState.value = currentState.copy(message = "Todos los campos son obligatorios")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(isLoading = true)

                val usuario: Usuario? = repository.validateAlumnoUserLogin(
                    currentState.username,
                    currentState.classCode
                )

                if (usuario != null) {
                    if (usuario.rol != "profesor") {

                        _uiState.value = currentState.copy(
                            userId = usuario.id,
                            isLoading = false,
                            message = null
                        )

                        onSuccess()
                    } else {
                        _uiState.value = currentState.copy(
                            message = "Este usuario es profesor, no alumno",
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.value = currentState.copy(
                        message = "Usuario o código incorrecto",
                        isLoading = false
                    )
                }

            } catch (e: Exception) {
                _uiState.value = currentState.copy(
                    message = "Error al validar: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /**
     * Intenta validar las credenciales de un profesor o administrador.
     *
     * @param onSuccess Callback de navegación si el login es exitoso (para profesor).
     * @param onAdminLogin Callback de navegación si el login es exitoso (para administrador).
     */
    fun validateProfesorLogin(
        onSuccess: () -> Unit,
        onAdminLogin: () -> Unit
    ) {
        val currentState = _uiState.value
        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true)
            try {
                val usuario = repository.getUserByUsername(currentState.username)

                if (usuario != null && usuario.contraseña == currentState.classCode) {

                    if (usuario.rol == "admin") {
                        onAdminLogin()
                    }
                    else if (usuario.rol == "profesor") {
                        if (usuario.isApproved) {
                            onSuccess()
                        } else {
                            _uiState.value = currentState.copy(
                                isLoading = false,
                                message = "Cuenta pendiente de aprobación por el Director."
                            )
                        }
                    } else {
                        _uiState.value = currentState.copy(isLoading = false, message = "Rol no autorizado")
                    }
                } else {
                    _uiState.value = currentState.copy(isLoading = false, message = "Credenciales incorrectas")
                }
            } catch (e: Exception) {
                _uiState.value = currentState.copy(isLoading = false, message = "Error: ${e.message}")
            }
        }
    }


    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}