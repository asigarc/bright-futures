package com.brightfutures.viewmodel.UIState

/**
 * Estado de la UI genérico para la gestión de datos de un [com.brightfutures.model.Usuario]
 * en contextos como la pantalla de Registro.
 *
 * @property nombre Nombre de usuario introducido/gestionado.
 * @property contraseña Contraseña introducida (solo relevante en registro).
 * @property puntos Puntos del usuario (si se usa en un contexto de perfil simple).
 * @property message Mensaje transitorio para la UI (ej: "Usuario registrado con éxito").
 * @property isLoading Indica si el proceso de registro/gestión está en curso.
 * @property classCode Código de clase (si se usa para pre-asignación en registro).
 */
data class UsuarioUiState (
    val nombre: String = "",
    val contraseña: String = "",
    val puntos: Int = 0,
    val message: String? = null,
    val isLoading: Boolean = false,
    val classCode: String = ""
)