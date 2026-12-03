package com.brightfutures.model

/**
 * Representa un ejercicio donde el alumno debe completar una frase escribiendo la palabra faltante.
 * Es similar a ConjugacionCompletar, pero enfocado en vocabulario o estructura de frases.
 *
 * @property id Identificador único del ejercicio.
 * @property classcode Código de la clase.
 * @property lessonId Identificador de la lección asociada.
 * @property question La frase o enunciado incompleto.
 * @property correctAnswer La palabra o frase exacta que debe ser introducida por el alumno.
 * @property isVisible Indica si el ejercicio está activo y disponible.
 */
data class FraseCompletar(
    val id: String = "",
    val classcode: String = "",
    val lessonId: String = "",
    val question: String = "",
    val correctAnswer: String = "",
    val isVisible: Boolean = false
)