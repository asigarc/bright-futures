package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Flashcard

/**
 * Estado de la UI para la pantalla de añadir/editar Flashcards (Tarjetas de Vocabulario).
 * También se utiliza para la vista de listado de Flashcards del profesor.
 *
 * @property flashcard Palabra en el idioma destino (ej: Español).
 * @property native Palabra en el idioma nativo o pista (ej: Inglés).
 * @property imageUrl URL de la imagen asociada (opcional).
 * @property classCode Código de la clase.
 * @property flashcards Lista completa de flashcards de la clase.
 * @property isLoading Indica si hay una operación de carga o guardado en curso.
 * @property message Mensaje transitorio para la UI.
 * @property lessonId Nombre de la lección/carpeta de agrupación.
 * @property isVisible Estado de visibilidad individual.
 */
data class AñadirEditarFlashcardUiState(
    val flashcard: String = "",
    val native: String = "",
    val imageUrl: String = "",
    val classCode: String = "",
    val flashcards: List<Flashcard> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null,
    val lessonId: String = "",
    val isVisible: Boolean = false
)