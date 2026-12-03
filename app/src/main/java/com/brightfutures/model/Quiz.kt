package com.brightfutures.model

/**
 * Representa una pregunta de tipo Quiz de opción múltiple (Multiple Choice Question - MCQ).
 * Modelo genérico para preguntas con 4 opciones fijas.
 *
 * @property id Identificador único del quiz.
 * @property classcode Código de la clase.
 * @property lessonId Identificador de la lección (carpeta).
 * @property question El enunciado de la pregunta.
 * @property option1 Primera opción de respuesta.
 * @property option2 Segunda opción de respuesta.
 * @property option3 Tercera opción de respuesta.
 * @property option4 Cuarta opción de respuesta.
 * @property correctAnswer La opción correcta.
 * @property isVisible Indica si la pregunta está visible para ser utilizada en los juegos.
 */
data class Quiz(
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