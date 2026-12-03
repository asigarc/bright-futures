package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Flashcard
import com.brightfutures.model.QuestionSummary

/**
 * Estado de la UI para el modo de práctica con Flashcards.
 * Implementa [GameUiState] aunque los valores de puntuación se mantienen en cero,
 * ya que las Flashcards no suelen otorgar puntos directamente.
 *
 * @property flashcards Lista completa de Flashcards de la lección seleccionada.
 * @property currentFlashcard La Flashcard actual que se muestra.
 * @property questionIndex Índice de la Flashcard actual.
 * @property message Mensaje transitorio.
 * @property isLoading Indica si las Flashcards se están cargando.
 * @property totalQuestions Número total de Flashcards (equivalente al tamaño de la lista).
 * @property puntos Puntuación (si no se usa, 0).
 * @property summaryList Lista de resúmenes (si no se usa, vacía).
 * @property isReviewMode Modo revisión (si no se usa, false).
 * @property showSummaryScreen Mostrar resumen (si no se usa, false).
 */
data class FlashcardUiState(
    val flashcards: List<Flashcard> = emptyList(),
    val currentFlashcard: Flashcard? = null,
    val questionIndex: Int = 0,
    val message: String? = null,
    val isLoading: Boolean = false,


    override val totalQuestions: Int = 0,
    override val puntos: Int = 0,
    override val summaryList: List<QuestionSummary> = emptyList(),
    override val isReviewMode: Boolean = false,
    override val showSummaryScreen: Boolean = false
) : GameUiState