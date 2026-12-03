package com.brightfutures.model

/**
 * Representa una Flashcard (Tarjeta de vocabulario) para la práctica visual y fonética.
 * Se utiliza para memorizar vocabulario (ej: imagen de un gato, palabra 'Cat').
 *
 * @property id Identificador único de la flashcard.
 * @property classcode Código de la clase a la que pertenece.
 * @property lessonId Identificador de la lección (carpeta) a la que está asociada.
 * @property native La palabra en el idioma nativo (ej: español) o la pista.
 * @property flashcard La palabra o frase en el idioma a aprender (ej: inglés/francés).
 * @property imageUrl URL de la imagen asociada para el vocabulario.
 * @property isVisible Indica si la flashcard está visible en la sección de práctica.
 */
data class Flashcard(
    val id: String = "",
    val classcode: String = "",
    val lessonId: String = "",
    val native: String = "",
    val flashcard: String = "",
    val imageUrl: String = "",
    val isVisible: Boolean = false
)