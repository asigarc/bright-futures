package com.brightfutures.viewmodel.UIState

/**
 * Estado de la UI para las pantallas de inicio de sesión (Alumno y Profesor).
 * Contiene los datos introducidos por el usuario y los indicadores de proceso.
 *
 * @property username Nombre de usuario introducido.
 * @property classCode Contraseña (para profesor) o Código de Clase (para alumno).
 * @property message Mensaje transitorio para la UI (ej: "Usuario no encontrado").
 * @property isLoading Indica si el proceso de autenticación está en curso.
 * @property userId ID del usuario autenticado (se usa para Home/Ranking).
 */
data class LoginUiState(
    val username: String = "",
    val classCode: String = "",
    val message: String? = null,
    val isLoading: Boolean = false,
    val userId: String = ""
)