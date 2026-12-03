package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.QuestionSummary // <--- Importamos desde model

/**
 * Interfaz base para todos los estados de los juegos ([QuizUiState], [ConjugacionUiState], etc.).
 * Define las propiedades comunes necesarias para el resumen del juego y la navegación en modo revisión.
 *
 * @property summaryList Lista de resúmenes de preguntas respondidas.
 * @property isReviewMode Indica si la UI está mostrando la revisión del juego terminado.
 * @property showSummaryScreen Indica si se debe mostrar la pantalla de resumen.
 * @property puntos Puntuación total obtenida en el juego.
 * @property totalQuestions Número total de preguntas del juego.
 */
interface GameUiState {
    val summaryList: List<QuestionSummary>
    val isReviewMode: Boolean
    val showSummaryScreen: Boolean
    val puntos: Int
    val totalQuestions: Int
}