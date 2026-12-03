package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Conjugacion
import com.brightfutures.model.QuestionSummary
import com.brightfutures.repository.ConjugacionRepository
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.ConjugacionUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/** Clase sellada para manejar eventos de navegación (ej. cuando termina el juego). */
sealed class NavigationEvent {
    object NavigateToCompletionScreen : NavigationEvent()
}

/**
 * ViewModel encargado de la lógica del juego de Conjugación (Opción Múltiple).
 * Gestiona la carga de preguntas, la respuesta del usuario, la lógica de pistas (50/50)
 * y el guardado del resultado final (puntos y monedas ajustadas).
 *
 * @property conjugacionRepository Repositorio para cargar preguntas.
 * @property userRepository Repositorio para gestionar puntos y monedas del usuario.
 */
class ConjugacionViewModel(
    private val conjugacionRepository: ConjugacionRepository = ConjugacionRepository(),
    private val userRepository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(ConjugacionUiState())
    val uiState: State<ConjugacionUiState> = _uiState

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    var fullConjugacionList: List<Conjugacion> = emptyList()
        private set

    private var currentFilteredList: List<Conjugacion> = emptyList()

    private val _userAnswers = mutableMapOf<Int, Int>()
    private val _hintsUsedMap = mutableMapOf<Int, List<Int>>()

    private val _currentSelectedOption = mutableStateOf<Int?>(null)
    val currentSelectedOption: State<Int?> = _currentSelectedOption
    private var currentClassCode: String = ""

    private val HINT_COST = 10
    private val COIN_REWARD_PER_HIT = 2
    private val COIN_REWARD_PER_HIT_WITH_HINT = 1

    /**
     * Convierte la respuesta correcta (ej: "1", "2") a un índice de lista (0, 1).
     * @param answerRaw La respuesta correcta en formato String.
     * @return Índice seguro (0 a 3).
     */
    private fun getSafeCorrectIndex(answerRaw: String): Int {
        val numberString = answerRaw.filter { it.isDigit() }
        return if (numberString.isNotEmpty()) {
            (numberString.toInt() - 1).coerceIn(0, 3)
        } else {
            0
        }
    }

    /** Carga todas las preguntas visibles de la clase para el selector de lecciones. */
    fun loadConjugacion(classCode: String) {
        currentClassCode = classCode
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            message = null,
            currentConjugacion = null
        )

        viewModelScope.launch {
            try {
                fullConjugacionList = conjugacionRepository.getVisibleConjugacionesByClassCode(classCode)
                if (fullConjugacionList.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                } else {
                    _uiState.value = _uiState.value.copy(
                        message = "No hay preguntas disponibles",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Error al cargar preguntas: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /** Inicia el juego con las preguntas filtradas por la lección seleccionada. */
    fun startConjugacionForLesson(lessonId: String) {
        val filtered = fullConjugacionList.filter { it.lessonId == lessonId }.shuffled()
        startGame(filtered)
    }

    /** Inicia el juego con todas las preguntas cargadas. */
    fun startConjugacionWithAllContent() {
        val allContent = fullConjugacionList.shuffled()
        startGame(allContent)
    }

    private fun startGame(list: List<Conjugacion>) {
        if (list.isNotEmpty()) {
            currentFilteredList = list
            _userAnswers.clear()
            _hintsUsedMap.clear()
            _currentSelectedOption.value = null

            _uiState.value = _uiState.value.copy(
                currentConjugacion = currentFilteredList[0],
                questionIndex = 0,
                totalQuestions = currentFilteredList.size,
                puntos = 0,
                showSummaryScreen = false,
                isReviewMode = false,
                hiddenOptions = emptyList(),
                isHintUsed = false
            )
        } else {
            _uiState.value = _uiState.value.copy(message = "Error: Lista de preguntas vacía")
        }
    }

    /** Carga las monedas actuales del usuario. */
    fun loadCoins(username: String) {
        viewModelScope.launch {
            val coins = userRepository.getUserCoins(username)
            _uiState.value = _uiState.value.copy(userCoins = coins)
        }
    }

    /**
     * Compra una pista 50/50: oculta dos opciones incorrectas.
     * @param username Nombre de usuario para actualizar el saldo de monedas.
     */
    fun buyHint5050(username: String) {
        val state = _uiState.value
        val currentIndex = state.questionIndex
        val currentQuiz = state.currentConjugacion ?: return

        if (state.isHintUsed) {
            _uiState.value = state.copy(message = "Ya has usado una pista")
            return
        }
        if (state.userCoins < HINT_COST) {
            _uiState.value = state.copy(message = "No tienes suficientes monedas")
            return
        }

        viewModelScope.launch {
            userRepository.updateCoins(username, -HINT_COST)
            val newBalance = state.userCoins - HINT_COST

            val correctIndex = getSafeCorrectIndex(currentQuiz.correctAnswer)
            val wrongIndices = (0..3).filter { it != correctIndex }
            val optionsToHide = wrongIndices.shuffled().take(2)

            _hintsUsedMap[currentIndex] = optionsToHide

            _uiState.value = state.copy(
                userCoins = newBalance,
                hiddenOptions = optionsToHide,
                isHintUsed = true,
                message = "¡Pista activada!"
            )
        }
    }

    /**
     * Registra la respuesta del usuario para la pregunta actual.
     * @param selectedIndex El índice (0-3) de la opción seleccionada.
     */
    fun checkAnswer(selectedIndex: Int, username: String) {
        if (_uiState.value.isReviewMode) return
        val currentIndex = _uiState.value.questionIndex
        _currentSelectedOption.value = selectedIndex
        _userAnswers[currentIndex] = selectedIndex
    }

    /** Avanza a la siguiente pregunta si existe. */
    fun nextQuestion() {
        val nextIndex = _uiState.value.questionIndex + 1
        if (nextIndex < currentFilteredList.size) {
            changeQuestion(nextIndex)
        }
    }

    /** Retrocede a la pregunta anterior si existe. */
    fun previousQuestion() {
        val prevIndex = _uiState.value.questionIndex - 1
        if (prevIndex >= 0) {
            changeQuestion(prevIndex)
        }
    }

    /** Carga una pregunta específica del juego. */
    private fun changeQuestion(index: Int) {
        val quiz = currentFilteredList[index]
        val userSelection = _userAnswers[index]
        _currentSelectedOption.value = userSelection

        val correctAnswerIndex = getSafeCorrectIndex(quiz.correctAnswer)

        val savedHiddenOptions = _hintsUsedMap[index] ?: emptyList()
        val isHintPreviouslyUsed = _hintsUsedMap.containsKey(index)

        _uiState.value = _uiState.value.copy(
            currentConjugacion = quiz,
            questionIndex = index,
            message = null,
            selectedOptionIndex = userSelection,
            correctOptionIndex = correctAnswerIndex,
            hiddenOptions = savedHiddenOptions,
            isHintUsed = isHintPreviouslyUsed
        )
    }

    /**
     * Finaliza el juego, calcula la puntuación ajustada (por pistas) y guarda el registro
     * de juego, puntos y monedas.
     */
    fun finishConjugacion(username: String, userId: String) {
        viewModelScope.launch {
            var aciertos = 0
            var puntosGanados = 0
            var monedasGanadas = 0

            val summaryList = mutableListOf<QuestionSummary>()

            currentFilteredList.forEachIndexed { index, quiz ->
                val respuestaUsuarioIndex = _userAnswers[index]
                val respuestaCorrectaIndex = getSafeCorrectIndex(quiz.correctAnswer)

                val esCorrecta = (respuestaUsuarioIndex == respuestaCorrectaIndex)
                val pistaUsada = _hintsUsedMap.containsKey(index)

                if (esCorrecta) {
                    aciertos++
                    if (pistaUsada) {
                        puntosGanados += COIN_REWARD_PER_HIT_WITH_HINT
                        monedasGanadas += COIN_REWARD_PER_HIT_WITH_HINT
                    } else {
                        puntosGanados += COIN_REWARD_PER_HIT
                        monedasGanadas += COIN_REWARD_PER_HIT
                    }
                }


                val listaOpciones = listOf(quiz.option1, quiz.option2, quiz.option3, quiz.option4)

                val userAnsText = if (respuestaUsuarioIndex != null && respuestaUsuarioIndex in 0..3) {
                    listaOpciones[respuestaUsuarioIndex]
                } else {
                    "Sin responder"
                }

                val correctAnsText = if (respuestaCorrectaIndex in 0..3) {
                    listaOpciones[respuestaCorrectaIndex]
                } else {
                    "Error"
                }

                summaryList.add(
                    QuestionSummary(
                        questionText = quiz.question,
                        userAnswer = userAnsText,
                        correctAnswer = correctAnsText,
                        isCorrect = esCorrecta,
                        questionIndex = index
                    )
                )
            }

            if (username.isNotEmpty() && currentClassCode.isNotEmpty()) {
                userRepository.addPoints(username, puntosGanados, currentClassCode)

                val record = com.brightfutures.model.GameRecord(
                    studentId = userId,
                    studentName = username,
                    gameType = "Conjugación Opciones",
                    lessonId = uiState.value.currentConjugacion?.lessonId ?: "General",
                    score = aciertos,
                    maxScore = fullConjugacionList.size,
                    summary = summaryList
                )

                userRepository.saveGameRecord(record)
                if (monedasGanadas > 0) {
                    userRepository.updateCoins(username, monedasGanadas)
                    _uiState.value = _uiState.value.copy(userCoins = _uiState.value.userCoins + monedasGanadas)
                }
            }

            _uiState.value = _uiState.value.copy(
                puntos = aciertos,
                summaryList = summaryList,
                showSummaryScreen = true,
                isReviewMode = false,
                hiddenOptions = emptyList(),
                isHintUsed = false
            )
        }
    }

    /**
     * Activa el modo revisión para una pregunta específica.
     * @param questionIndex El índice de la pregunta a revisar.
     */
    fun activateReviewMode(questionIndex: Int) {
        changeQuestion(questionIndex)
        _uiState.value = _uiState.value.copy(
            showSummaryScreen = false,
            isReviewMode = true,
            hiddenOptions = emptyList(),
            isHintUsed = false
        )
    }

    /** Vuelve de la revisión a la pantalla de resumen. */
    fun backToSummary() {
        _uiState.value = _uiState.value.copy(
            showSummaryScreen = true,
            isReviewMode = false
        )
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}