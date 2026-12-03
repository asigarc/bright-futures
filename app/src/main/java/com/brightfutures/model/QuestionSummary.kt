package com.brightfutures.model

import com.google.firebase.firestore.PropertyName

/**
 * Un resumen de la respuesta de un usuario a una pregunta específica dentro de un juego.
 * Forma parte del array [summary] de un [GameRecord].
 *
 * @property questionText El enunciado de la pregunta.
 * @property userAnswer La respuesta proporcionada por el usuario.
 * @property correctAnswer La respuesta que se consideraba correcta.
 * @property isCorrect Indica si [userAnswer] coincidió con [correctAnswer].
 * @property questionIndex El índice o número de la pregunta dentro del juego.
 */
data class QuestionSummary(
    val questionText: String = "",
    val userAnswer: String = "",
    val correctAnswer: String = "",
    @get:PropertyName("isCorrect")
    val isCorrect: Boolean = false,
    val questionIndex: Int = 0
)