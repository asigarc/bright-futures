package com.brightfutures.model

/**
 * Representa una pregunta de tipo conjugación o opción múltiple dentro de una lección.
 * Este modelo se utiliza para los juegos donde el usuario debe seleccionar la respuesta correcta
 * entre varias opciones predefinidas.
 *
 * @property id Identificador único de la pregunta en Firestore.
 * @property classcode Código de la clase o grupo al que pertenece la pregunta.
 * @property lessonId Identificador de la lección a la que está asociada esta conjugación.
 * @property question El enunciado de la pregunta o frase a conjugar.
 * @property option1 Primera opción de respuesta incorrecta.
 * @property option2 Segunda opción de respuesta incorrecta.
 * @property option3 Tercera opción de respuesta incorrecta.
 * @property option4 Cuarta opción de respuesta incorrecta.
 * @property correctAnswer La respuesta correcta para la pregunta.
 * @property isVisible Indica si la pregunta debe ser visible para los alumnos (control de liberación).
 */
data class Conjugacion(
    val id: String = "",
    val classcode: String = "",
    val lessonId: String = "",
    val question: String = "",
    val option1: String = "",
    val option2: String = "",
    val option3: String = "",
    val option4: String = "",
    val correctAnswer: String = "",
    val isVisible: Boolean = false
)