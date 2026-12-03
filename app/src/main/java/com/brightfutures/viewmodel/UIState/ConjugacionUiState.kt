package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Conjugacion
import com.brightfutures.model.QuestionSummary

/**
 * Estado de la UI para el juego de Conjugación (Opción Múltiple).
 * Implementa [GameUiState] para compartir propiedades comunes a los juegos.
 *
 * @property currentConjugacion El ejercicio de conjugación actual.
 * @property questionIndex Índice de la pregunta actual (0-based).
 * @property message Mensaje transitorio.
 * @property isLoading Indica si se está cargando el juego.
 * @property optionsEnabled Indica si el usuario puede interactuar con las opciones.
 * @property selectedOptionIndex Índice de la opción que ha pulsado el usuario.
 * @property correctOptionIndex Índice de la respuesta correcta.
 * @property isAnswered Si el usuario ya ha intentado responder esta pregunta.
 * @property summaryList Lista de [QuestionSummary] del juego.
 * @property isReviewMode Indica si el usuario está revisando el juego terminado.
 * @property showSummaryScreen Indica si se debe mostrar la pantalla de resumen.
 * @property puntos Puntuación acumulada en el juego.
 * @property userCoins Monedas actuales del usuario.
 * @property hiddenOptions Índices de opciones ocultas por el uso de pistas.
 * @property isHintUsed Indica si ya se usó la pista en la pregunta actual.
 * @property hintMessage Mensaje mostrado al usar una pista.
 * @property totalQuestions Número total de preguntas en la lección.
 */
data class ConjugacionUiState(
    val currentConjugacion: Conjugacion? = null,
    val questionIndex: Int = 0,
    val message: String? = null,
    val isLoading: Boolean = false,
    val optionsEnabled: Boolean = true,
    val selectedOptionIndex: Int? = null, // El índice que pulsó el usuario
    val correctOptionIndex: Int? = null,  // El índice de la respuesta correcta
    val isAnswered: Boolean = false,       // Para saber si ya respondió y bloquear/colorear
    override val summaryList: List<QuestionSummary> = emptyList(),
    override val isReviewMode: Boolean = false,
    override val showSummaryScreen: Boolean = false,
    override val puntos: Int = 0,
    val userCoins: Int = 0,              // Monedas actuales
    val hiddenOptions: List<Int> = emptyList(), // Índices de opciones a ocultar (0, 1, 2, 3)
    val isHintUsed: Boolean = false,     // Para no dejar comprar la pista 2 veces
    val hintMessage: String? = null,      // Mensaje tipo "¡Pista usada! -10 monedas"
    override val totalQuestions: Int = 0
) : GameUiState // <--- IMPORTANTE