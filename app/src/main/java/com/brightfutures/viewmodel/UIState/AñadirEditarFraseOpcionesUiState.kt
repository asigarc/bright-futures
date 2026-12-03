package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Frase // Usamos Frase unificado

/**
 * Estado de la UI para la pantalla de añadir/editar ejercicios de Frase (Opción Múltiple).
 * También contiene la lista de ejercicios para la vista de gestión del profesor.
 *
 * @property classCode Código de la clase.
 * @property lessonId Nombre de la lección/carpeta.
 * @property frase El enunciado de la frase (con el hueco a rellenar, ej: "El perro [ ]").
 * @property option1 Opción de respuesta 1.
 * @property option2 Opción de respuesta 2.
 * @property option3 Opción de respuesta 3.
 * @property option4 Opción de respuesta 4.
 * @property correctAnswer La opción correcta, representada por su índice (1-4).
 * @property frases Lista completa de ejercicios de frase de la clase.
 * @property message Mensaje transitorio para la UI.
 * @property isLoading Indica si hay una operación en curso.
 * @property isVisible Estado de visibilidad individual.
 */
data class AñadirEditarFraseOpcionesUiState ( // He cambiado el nombre para coincidir con tu ViewModel
    val classCode: String = "",
    val lessonId: String = "",
    val frase: String = "",
    val option1: String = "",
    val option2: String = "",
    val option3: String = "",
    val option4: String = "",
    val correctAnswer: String = "",
    val frases: List<Frase> = emptyList(),
    val message: String? = null,
    val isLoading: Boolean = false,
    val isVisible: Boolean = false
)