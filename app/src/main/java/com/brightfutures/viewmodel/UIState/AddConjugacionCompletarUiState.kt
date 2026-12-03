package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.ConjugacionCompletar

/**
 * Estado de la UI para la pantalla de añadir/editar ejercicios de Conjugación (Completar Espacios).
 * También contiene la lista de ejercicios para la vista de gestión del profesor.
 *
 * @property classCode Código de la clase.
 * @property lessonId Nombre de la lección/carpeta.
 * @property question La frase o enunciado incompleto.
 * @property correctAnswer La palabra o frase correcta que rellena el hueco.
 * @property lista Lista completa de ejercicios de Conjugación (Completar) de la clase.
 * @property message Mensaje transitorio para la UI.
 * @property isLoading Indica si hay una operación en curso.
 * @property isVisible Estado de visibilidad individual.
 */
data class AddConjugacionCompletarUiState(
    val classCode: String = "",
    val lessonId: String = "",
    val question: String = "",
    val correctAnswer: String = "",
    val lista: List<ConjugacionCompletar> = emptyList(),
    val message: String? = null,
    val isLoading: Boolean = false,
    val isVisible: Boolean = false
)