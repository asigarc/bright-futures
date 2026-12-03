package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Usuario

/**
 * Estado de la UI para la pantalla de Ranking.
 * Contiene la lista de líderes y la posición del usuario actual.
 *
 * @property leaderboard Lista de [Usuario] ordenada por puntos (clasificación).
 * @property userRank La posición (rango) del usuario actual en la tabla.
 * @property isLoading Indica si la tabla de clasificación se está cargando.
 * @property message Mensaje transitorio (ej: Toast de error).
 */
data class RankingUiState(
    val leaderboard: List<Usuario> = emptyList(),
    val userRank: Int = 0,
    val isLoading: Boolean = false,
    val message: String? = null
)