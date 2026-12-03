package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Vocabulario

/**
 * Estado de la UI para la pantalla de visualización de Vocabulario del alumno.
 * Muestra la lista de vocabulario filtrada y el estado de carga.
 *
 * @property vocabList Lista de entradas de [Vocabulario] para la unidad seleccionada.
 * @property isLoading Indica si la lista se está cargando.
 * @property message Mensaje transitorio para la UI.
 */
data class VocabUiState(
    val vocabList: List<Vocabulario> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null
)