package com.brightfutures.model

import com.google.firebase.Timestamp

/**
 * Registra el resultado de un intento de juego completado por un alumno.
 * Se utiliza para el historial y para el cálculo de estadísticas y rankings.
 *
 * @property id Identificador único del registro de juego.
 * @property studentId ID del alumno que completó el juego.
 * @property studentName Nombre del alumno.
 * @property gameType Tipo de juego jugado (ej: "Quiz", "Conjugacion").
 * @property lessonId Identificador de la lección jugada.
 * @property score Puntuación obtenida en el juego.
 * @property maxScore Puntuación máxima posible para ese juego.
 * @property timestamp Marca de tiempo de cuándo se completó el juego.
 * @property summary Lista de [QuestionSummary] con el detalle de las respuestas.
 */
data class GameRecord(
    val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val gameType: String = "",
    val lessonId: String = "",
    val score: Int = 0,
    val maxScore: Int = 0,
    val timestamp: Timestamp = Timestamp.now(),
    val summary: List<QuestionSummary> = emptyList()
)