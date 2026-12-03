package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.ConjugacionCompletar
import com.brightfutures.model.QuestionSummary
import com.brightfutures.model.GameRecord
import com.brightfutures.repository.ConjugacionCompletarRepository
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.ConjugacionCompletarUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica del juego de Conjugación (Completar Espacios).
 * Gestiona la entrada de texto del usuario, la lógica de pistas (primera letra)
 * y el guardado del resultado final (puntos y monedas ajustadas).
 *
 * @property repository Repositorio para cargar preguntas.
 * @property userRepository Repositorio para gestionar puntos y monedas del usuario.
 */
class ConjugacionCompletarViewModel(
    private val repository: ConjugacionCompletarRepository = ConjugacionCompletarRepository(),
    private val userRepository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    val uiState = mutableStateOf(ConjugacionCompletarUiState())

    var fullList: List<ConjugacionCompletar> = emptyList()
    private var gameList: List<ConjugacionCompletar> = emptyList()
    private val userAnswers = mutableMapOf<Int, String>()

    private val hintsUsedMap = mutableMapOf<Int, Boolean>()

    private var currentClassCode = ""
    private val HINT_COST = 10
    private val COIN_REWARD_PER_HIT = 2
    private val COIN_REWARD_PER_HIT_WITH_HINT = 1

    /** Carga todas las preguntas visibles de la clase para el selector de lecciones. */
    fun loadAll(classCode: String) {
        currentClassCode = classCode
        viewModelScope.launch {
            fullList = repository.getVisibleByClassCode(classCode)
            uiState.value = uiState.value.copy(isLoading = false)
        }
    }

    /** Inicia el juego con las preguntas filtradas por la lección seleccionada. */
    fun startGame(lessonId: String) {
        val filtered = fullList.filter { it.lessonId == lessonId }.shuffled()
        launchGame(filtered)
    }

    /** Inicia el juego con todas las preguntas cargadas. */
    fun startGameWithAllContent() {
        val allContent = fullList.shuffled()
        launchGame(allContent)
    }

    private fun launchGame(list: List<ConjugacionCompletar>) {
        gameList = list
        userAnswers.clear()
        hintsUsedMap.clear()

        if (gameList.isNotEmpty()) {
            loadQuestion(0)
        } else {
            uiState.value = uiState.value.copy(message = "No hay preguntas disponibles")
        }
    }

    /** Carga una pregunta específica del juego. */
    private fun loadQuestion(index: Int) {
        val item = gameList[index]
        val isHintPreviouslyUsed = hintsUsedMap.containsKey(index)

        uiState.value = uiState.value.copy(
            currentItem = item,
            questionIndex = index,
            totalQuestions = gameList.size,
            userTypedAnswer = userAnswers[index] ?: "",
            isHintUsed = isHintPreviouslyUsed,
            showSummaryScreen = false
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

                hintsUsedMap[currentIndex] = true

                val firstLetter = item.correctAnswer.take(1)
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

    /** Finaliza el juego, calcula la puntuación y guarda el registro. */
    fun finishGame(username: String, userId: String) {
        viewModelScope.launch {
            var aciertos = 0
            var puntosGanados = 0
            var monedasGanadas = 0

            val summary = mutableListOf<QuestionSummary>()

            gameList.forEachIndexed { idx, item ->
                val userAns = userAnswers[idx]?.trim() ?: ""
                val correctAns = item.correctAnswer.trim()

                val isCorrect = userAns.equals(correctAns, ignoreCase = true)
                val pistaUsada = hintsUsedMap.containsKey(idx)

                if (isCorrect) {
                    aciertos++

                    if (pistaUsada) {
                        puntosGanados += COIN_REWARD_PER_HIT_WITH_HINT
                        monedasGanadas += COIN_REWARD_PER_HIT_WITH_HINT
                    } else {
                        puntosGanados += COIN_REWARD_PER_HIT
                        monedasGanadas += COIN_REWARD_PER_HIT
                    }
                }

                summary.add(QuestionSummary(
                    questionText = "${item.question} -> ${item.correctAnswer}",
                    userAnswer = userAns,
                    correctAnswer = correctAns,
                    isCorrect = isCorrect,
                    questionIndex = idx
                ))
            }

            if (username.isNotEmpty()) {

                userRepository.addPoints(username, puntosGanados, currentClassCode)

                val record = GameRecord(
                    studentId = userId,
                    studentName = username,
                    gameType = "Conjugación Completar",
                    lessonId = uiState.value.currentItem?.lessonId ?: "General",
                    score = aciertos,
                    maxScore = gameList.size,
                    summary = summary
                )
                userRepository.saveGameRecord(record)

                if (monedasGanadas > 0) {
                    userRepository.updateCoins(username, monedasGanadas)
                    uiState.value = uiState.value.copy(userCoins = uiState.value.userCoins + monedasGanadas)
                }
            }

            uiState.value = uiState.value.copy(
                showSummaryScreen = true,
                puntos = aciertos,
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