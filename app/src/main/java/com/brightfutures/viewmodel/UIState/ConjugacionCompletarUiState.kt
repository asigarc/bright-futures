package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.ConjugacionCompletar
import com.brightfutures.model.QuestionSummary

/**
 * Estado de la UI para el juego de Conjugación (Completar Espacios).
 * Implementa [GameUiState] para compartir propiedades comunes a los juegos.
 *
 * @property currentItem El ejercicio de completar actual.
 * @property questionIndex Índice de la pregunta actual (0-based).
 * @property totalQuestions Número total de preguntas.
 * @property userTypedAnswer La respuesta introducida por el usuario para la pregunta actual.
 * @property userCoins Monedas actuales del usuario.
 * @property message Mensaje transitorio.
 * @property isLoading Indica si se está cargando el juego.
 * @property isHintUsed Indica si ya se usó la pista en la pregunta actual.
 * @property puntos Puntuación acumulada en el juego.
 * @property showSummaryScreen Indica si se debe mostrar la pantalla de resumen.
 * @property summaryList Lista de [QuestionSummary] del juego.
 * @property isReviewMode Indica si el usuario está revisando el juego terminado.
 */
data class ConjugacionCompletarUiState(
    val currentItem: ConjugacionCompletar? = null,
    val questionIndex: Int = 0,
    override val totalQuestions: Int = 0,
    val userTypedAnswer: String = "",
    val userCoins: Int = 0,
    val message: String? = null,
    val isLoading: Boolean = false,
    val isHintUsed: Boolean = false,


    override val puntos: Int = 0,
    override val showSummaryScreen: Boolean = false,
    override val summaryList: List<QuestionSummary> = emptyList(),
    override val isReviewMode: Boolean = false
) : GameUiState