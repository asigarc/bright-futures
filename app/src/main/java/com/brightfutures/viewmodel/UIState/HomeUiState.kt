package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Usuario

/**
 * Estado de la UI para la pantalla de inicio (Home Screen).
 * Muestra la información básica del usuario logueado.
 *
 * @property username Nombre del usuario actual.
 * @property points Puntos totales del usuario.
 * @property isLoading Indica si la información del perfil se está cargando.
 * @property errorMessage Mensaje de error a mostrar en la UI.
 */
data class HomeUiState(
    val username: String = "Cargando...",
    val points: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)