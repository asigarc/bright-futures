package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.FraseCompletar
import com.brightfutures.model.QuestionSummary

/**
 * Estado de la UI para el juego de Frase (Completar Espacios).
 * Implementa [GameUiState].
 *
 * @property currentItem El ejercicio de completar frase actual.
 * @property questionIndex Índice de la pregunta actual.
 * @property totalQuestions Número total de preguntas.
 * @property userTypedAnswer La respuesta escrita por el usuario.
 * @property userCoins Monedas actuales del usuario.
 * @property message Mensaje transitorio.
 * @property isLoading Indica si se está cargando el juego.
 * @property isHintUsed Indica si ya se usó la pista en la pregunta actual.
 * @property puntos Puntuación acumulada.
 * @property showSummaryScreen Indica si se muestra la pantalla de resumen.
 * @property summaryList Resumen de todas las respuestas.
 * @property isReviewMode Indica si se está en modo revisión.
 */
data class FraseCompletarGameUiState(
    val currentItem: FraseCompletar? = null,
    val questionIndex: Int = 0,
    override val totalQuestions: Int = 0,
    val userTypedAnswer: String = "",
    val userCoins: Int = 0,
    val message: String? = null,
    val isLoading: Boolean = false,
    val isHintUsed: Boolean = false,

    // Implementación GameUiState
    override val puntos: Int = 0,
    override val showSummaryScreen: Boolean = false,
    override val summaryList: List<QuestionSummary> = emptyList(),
    override val isReviewMode: Boolean = false
) : GameUiState