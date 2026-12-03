package com.brightfutures.model


/**
 * Representa un ejercicio de opción múltiple basado en una frase.
 * El objetivo puede ser completar una parte, seleccionar el sinónimo, o identificar la conjugación correcta en contexto.
 *
 * @property id Identificador único de la frase/pregunta.
 * @property classcode Código de la clase.
 * @property lessonId Identificador de la lección (carpeta).
 * @property frase El enunciado de la pregunta o la frase base.
 * @property option1 Primera opción.
 * @property option2 Segunda opción.
 * @property option3 Tercera opción.
 * @property option4 Cuarta opción.
 * @property correctAnswer La opción de respuesta correcta.
 * @property isVisible Indica si esta frase está visible para los alumnos.
 */
data class Frase(
    val id: String = "",
    val classcode: String = "",
    val lessonId: String = "",
    val frase: String = "",
    val option1: String = "",
    val option2: String = "",
    val option3: String = "",
    val option4: String = "",
    val correctAnswer: String = "",
    val isVisible: Boolean = false
)