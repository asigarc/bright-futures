package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Conjugacion

/**
 * Estado de la UI para la pantalla de añadir/editar ejercicios de Conjugación (Opción Múltiple).
 * También contiene la lista de todos los ejercicios para la vista de gestión del profesor.
 *
 * @property classCode Código de la clase a la que pertenece el ejercicio.
 * @property lessonId Nombre de la lección/carpeta a la que pertenece el ejercicio.
 * @property question Enunciado del ejercicio.
 * @property option1 Opción de respuesta 1.
 * @property option2 Opción de respuesta 2.
 * @property option3 Opción de respuesta 3.
 * @property option4 Opción de respuesta 4.
 * @property correctAnswer La opción correcta, representada por su índice (1-4).
 * @property conjugaciones Lista completa de ejercicios de conjugación de la clase.
 * @property message Mensaje transitorio para la UI (ej: Toast de éxito/error).
 * @property isLoading Indica si hay una operación en curso (guardar, cargar).
 * @property isVisible Estado de visibilidad individual del ejercicio.
 */
data class AñadirEditarConjugacionUiState (
    val classCode: String = "",
    val lessonId: String = "",
    val question: String = "",
    val option1: String = "",
    val option2: String = "",
    val option3: String = "",
    val option4: String = "",
    val correctAnswer: String = "",
    val conjugaciones: List<Conjugacion> = emptyList(),
    val message: String? = null,
    val isLoading: Boolean = false,
    val isVisible: Boolean = false
)