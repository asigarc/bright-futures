package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.FraseCompletar
import com.brightfutures.model.QuestionSummary
import com.brightfutures.model.GameRecord // Asegúrate de importar esto
import com.brightfutures.repository.FraseCompletarRepository
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.FraseCompletarGameUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica del juego de Frases (Completar Espacios).
 * Gestiona la entrada de texto del usuario, la lógica de pistas (primera letra)
 * y el guardado del resultado final (puntos y monedas ajustadas).
 *
 * @property repository Repositorio para cargar frases.
 * @property userRepository Repositorio para gestionar puntos y monedas del usuario.
 */
class FraseCompletarGameViewModel(
    private val repository: FraseCompletarRepository = FraseCompletarRepository(),
    private val userRepository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    val uiState = mutableStateOf(FraseCompletarGameUiState())

    var fullList: List<FraseCompletar> = emptyList()
    private var gameList: List<FraseCompletar> = emptyList()
    private val userAnswers = mutableMapOf<Int, String>()

    // 1. Mapa para registrar el uso de la pista por pregunta
    private val hintsUsedMap = mutableMapOf<Int, Boolean>()

    private var currentClassCode = ""
    private val HINT_COST = 10

    // 2. Constantes de recompensa ajustada
    private val COIN_REWARD_PER_HIT = 2 // Recompensa normal: 2 puntos/monedas
    private val COIN_REWARD_PER_HIT_WITH_HINT = 1 // Recompensa con pista: 1 punto/moneda

    /** Carga todas las frases visibles de la clase para el selector de lecciones. */
    fun loadAll(classCode: String) {
        currentClassCode = classCode
        uiState.value = uiState.value.copy(isLoading = true)

        viewModelScope.launch {
            try {
                fullList = repository.getVisibleByClassCode(classCode)
                if (fullList.isEmpty()) {
                    uiState.value = uiState.value.copy(
                        message = "No hay frases disponibles",
                        isLoading = false
                    )
                } else {
                    uiState.value = uiState.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    message = "Error: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /** Inicia el juego con las frases filtradas por la lección seleccionada. */
    fun startGame(lessonId: String) {
        val filtered = fullList.filter { it.lessonId == lessonId }.shuffled()
        launchGame(filtered)
    }

    /** Inicia el juego con todas las frases cargadas. */
    fun startGameWithAllContent() {
        val allContent = fullList.shuffled()
        launchGame(allContent)
    }

    private fun launchGame(list: List<FraseCompletar>) {
        gameList = list
        userAnswers.clear()
        hintsUsedMap.clear() // 4. Limpiar mapa de pistas al inicio del juego

        if (gameList.isNotEmpty()) {
            loadQuestion(0)
        } else {
            uiState.value = uiState.value.copy(message = "No hay frases en esta selección")
        }
    }

    /** Carga una pregunta específica del juego. */
    private fun loadQuestion(index: Int) {
        val item = gameList[index]
        val isHintPreviouslyUsed = hintsUsedMap.containsKey(index) // 5. Cargar estado de pista

        uiState.value = uiState.value.copy(
            currentItem = item,
            questionIndex = index,
            totalQuestions = gameList.size,
            userTypedAnswer = userAnswers[index] ?: "",
            isHintUsed = isHintPreviouslyUsed, // Usar el estado guardado
            showSummaryScreen = false
        )
    }

    /** Activa el modo revisión para una pregunta específica. */
    fun activateReviewMode(index: Int) {
        loadQuestion(index)
        uiState.value = uiState.value.copy(
            showSummaryScreen = false,
            isReviewMode = true,
            message = null
        )
    }

    /** Vuelve de la revisión a la pantalla de resumen. */
    fun backToSummary() {
        uiState.value = uiState.value.copy(
            showSummaryScreen = true,
            isReviewMode = false
        )
    }

    /** Registra la respuesta de texto del usuario. */
    fun onUserAnswerChange(text: String) {
        uiState.value = uiState.value.copy(userTypedAnswer = text)
        userAnswers[uiState.value.questionIndex] = text
    }

    /** Avanza a la siguiente pregunta si existe. */
    fun nextQuestion() {
        val next = uiState.value.questionIndex + 1
        if (next < gameList.size) loadQuestion(next)
    }

    /** Retrocede a la pregunta anterior si existe. */
    fun previousQuestion() {
        val prev = uiState.value.questionIndex - 1
        if (prev >= 0) loadQuestion(prev)
    }

    /**
     * Compra una pista (primera letra) y actualiza el estado de la UI y el mapa de pistas.
     * @param username Nombre de usuario para actualizar el saldo de monedas.
     */
    fun buyHint(username: String) {
        val state = uiState.value
        val item = state.currentItem ?: return
        val currentIndex = state.questionIndex

        if (state.userCoins >= HINT_COST && !state.isHintUsed) {
            viewModelScope.launch {
                userRepository.updateCoins(username, -HINT_COST)

                // 3. Registrar el uso de la pista
                hintsUsedMap[currentIndex] = true

                val firstLetter = item.correctAnswer.trim().take(1)

                uiState.value = state.copy(
                    userCoins = state.userCoins - HINT_COST,
                    isHintUsed = true,
                    userTypedAnswer = firstLetter,
                    message = "Pista: Empieza por '$firstLetter'"
                )
            }
        } else {
            uiState.value = state.copy(message = "No puedes comprar pista")
        }
    }

    // --- LÓGICA DE PUNTUACIÓN AJUSTADA IMPLEMENTADA AQUÍ ---
    /** Finaliza el juego, calcula la puntuación y guarda el registro. */
    fun finishGame(username: String, userId: String) {
        viewModelScope.launch {
            var aciertos = 0 // Aciertos reales para el GameRecord
            var puntosGanados = 0 // Puntos que se suman al usuario (ajustado por pista)
            var monedasGanadas = 0 // Monedas ganadas (ajustado por pista)

            val summary = mutableListOf<QuestionSummary>()

            gameList.forEachIndexed { idx, item ->
                val userAns = userAnswers[idx]?.trim() ?: ""
                val correctAns = item.correctAnswer.trim()

                // Comparamos ignorando mayúsculas
                val isCorrect = userAns.equals(correctAns, ignoreCase = true)
                val pistaUsada = hintsUsedMap.containsKey(idx) // Verificar uso de pista

                if (isCorrect) {
                    aciertos++ // Cuenta el acierto real

                    // Lógica de puntuación ajustada
                    if (pistaUsada) {
                        puntosGanados += COIN_REWARD_PER_HIT_WITH_HINT // 1 punto
                        monedasGanadas += COIN_REWARD_PER_HIT_WITH_HINT // 1 moneda
                    } else {
                        puntosGanados += COIN_REWARD_PER_HIT // 2 puntos
                        monedasGanadas += COIN_REWARD_PER_HIT // 2 monedas
                    }
                }

                summary.add(QuestionSummary(
                    questionText = item.question,
                    userAnswer = userAns,
                    correctAnswer = correctAns,
                    isCorrect = isCorrect,
                    questionIndex = idx
                ))
            }

            if (username.isNotEmpty()) {
                // Usamos puntosGanados (puntuación ajustada) para sumar puntos
                userRepository.addPoints(username, puntosGanados, currentClassCode)

                val record = GameRecord(
                    studentId = userId,
                    studentName = username,
                    gameType = "Frases Completar",
                    lessonId = uiState.value.currentItem?.lessonId ?: "General",
                    score = aciertos, // Mantenemos los aciertos reales para el registro
                    maxScore = gameList.size,
                    summary = summary
                )
                userRepository.saveGameRecord(record)

                // Usamos monedasGanadas (monedas ajustadas)
                if (monedasGanadas > 0) {
                    userRepository.updateCoins(username, monedasGanadas)
                    uiState.value = uiState.value.copy(userCoins = uiState.value.userCoins + monedasGanadas)
                }
            }

            uiState.value = uiState.value.copy(
                showSummaryScreen = true,
                puntos = aciertos, // Muestra los aciertos reales en la UI de resumen
                summaryList = summary,
                isReviewMode = false
            )
        }
    }

    /** Carga las monedas actuales del usuario. */
    fun loadCoins(username: String) {
        viewModelScope.launch {
            val coins = userRepository.getUserCoins(username)
            uiState.value = uiState.value.copy(userCoins = coins)
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() { uiState.value = uiState.value.copy(message = null) }
}