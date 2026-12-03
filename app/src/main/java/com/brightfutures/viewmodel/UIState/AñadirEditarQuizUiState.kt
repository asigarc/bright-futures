package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Quiz

/**
 * Estado de la UI para la pantalla de añadir/editar ejercicios de Quiz (Opción Múltiple genérico).
 * También contiene la lista de todos los quizzes para la vista de gestión del profesor.
 *
 * @property classCode Código de la clase.
 * @property lessonId Nombre de la lección/carpeta.
 * @property question Enunciado de la pregunta.
 * @property option1 Opción de respuesta 1.
 * @property option2 Opción de respuesta 2.
 * @property option3 Opción de respuesta 3.
 * @property option4 Opción de respuesta 4.
 * @property correctAnswer La opción correcta, representada por su índice (1-4).
 * @property quizzes Lista completa de quizzes de la clase.
 * @property message Mensaje transitorio para la UI.
 * @property isLoading Indica si hay una operación en curso.
 * @property isVisible Estado de visibilidad individual.
 */
data class AñadirEditarQuizUiState(
    val classCode: String = "",
    val lessonId: String = "",
    val question: String = "",
    val option1: String = "",
    val option2: String = "",
    val option3: String = "",
    val option4: String = "",
    val correctAnswer: String = "",
    val quizzes: List<Quiz> = emptyList(),
    val message: String? = null,
    val isLoading: Boolean = false,
    val isVisible: Boolean = false
)