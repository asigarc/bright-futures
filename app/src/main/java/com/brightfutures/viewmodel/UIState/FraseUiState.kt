package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Frase
import com.brightfutures.model.QuestionSummary

/**
 * Estado de la UI para el juego de Frase (Opción Múltiple).
 * Implementa [GameUiState].
 *
 * @property currentFrase La frase actual con opciones.
 * @property questionIndex Índice de la pregunta actual.
 * @property message Mensaje transitorio (ej: pista).
 * @property isLoading Indica si se está cargando el juego.
 * @property userCoins Monedas actuales del usuario.
 * @property hiddenOptions Índices de opciones ocultas por el uso de pistas.
 * @property isHintUsed Indica si ya se usó la pista en la pregunta actual.
 * @property selectedOptionIndex Índice de la opción seleccionada.
 * @property correctOptionIndex Índice de la respuesta correcta.
 * @property summaryList Resumen de todas las respuestas.
 * @property isReviewMode Indica si se está en modo revisión.
 * @property showSummaryScreen Indica si se muestra la pantalla de resumen.
 * @property puntos Puntuación acumulada.
 * @property totalQuestions Número total de preguntas.
 */
data class FraseUiState(
    val currentFrase: Frase? = null,
    val questionIndex: Int = 0,
    val message: String? = null,
    val isLoading: Boolean = false,
    val userCoins: Int = 0,
    val hiddenOptions: List<Int> = emptyList(),
    val isHintUsed: Boolean = false,
    val selectedOptionIndex: Int? = null,
    val correctOptionIndex: Int? = null,

    override val summaryList: List<QuestionSummary> = emptyList(),
    override val isReviewMode: Boolean = false,
    override val showSummaryScreen: Boolean = false,
    override val puntos: Int = 0,
    override val totalQuestions: Int = 0
) : GameUiState