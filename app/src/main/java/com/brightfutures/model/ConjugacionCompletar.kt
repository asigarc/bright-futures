package com.brightfutures.model

/**
 * Representa una pregunta de conjugación en formato "Completar Espacios" (Fill-in-the-Blanks).
 * El alumno debe introducir la palabra correcta en el campo de texto.
 *
 * @property id Identificador único de la pregunta en Firestore.
 * @property classcode Código de la clase a la que pertenece la pregunta.
 * @property lessonId Identificador de la lección asociada.
 * @property question La frase o enunciado incompleto (ej: "Yo [   ] todos los días.").
 * @property correctAnswer La palabra o frase exacta que completa la oración.
 * @property isVisible Indica si la pregunta está activa y visible para los alumnos.
 */
data class ConjugacionCompletar(
    val id: String = "",
    val classcode: String = "",
    val lessonId: String = "",
    val question: String = "",
    val correctAnswer: String = "",
    val isVisible: Boolean = false
)