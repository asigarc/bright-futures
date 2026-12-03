package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Usuario

/**
 * Estado de la UI para la pantalla de gestión de alumnos por parte del profesor.
 *
 * @property classCode El código de la clase que se está gestionando.
 * @property alumnos Lista de objetos [Usuario] que pertenecen a la clase.
 * @property message Mensaje transitorio (ej: "Puntos reiniciados").
 * @property isLoading Indica si se está cargando la lista de alumnos.
 */
data class ListAlumnosUiState(
    val classCode: String = "",
    val alumnos: List<Usuario> = emptyList(),
    val message: String? = null,
    val isLoading: Boolean = false
)