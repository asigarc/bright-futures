package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Quiz
import com.brightfutures.model.QuestionSummary
import com.brightfutures.repository.QuizRepository
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.QuizUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica del juego de Quiz (Opción Múltiple genérico).
 * Gestiona la carga de preguntas, la respuesta del usuario, la lógica de pistas (50/50),
 * y el guardado del resultado final (puntos y monedas ajustadas por uso de pista).
 *
 * @property quizRepository Repositorio para cargar preguntas.
 * @property userRepository Repositorio para gestionar puntos y monedas del usuario.
 */
class QuizViewModel(
    private val quizRepository: QuizRepository = QuizRepository(),
    private val userRepository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(QuizUiState())
    val uiState: State<QuizUiState> = _uiState

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    private var quizList: List<Quiz> = emptyList()
    private val _userAnswers = mutableMapOf<Int, Int>()
    private val _currentSelectedOption = mutableStateOf<Int?>(null)
    val currentSelectedOption: State<Int?> = _currentSelectedOption
    private var currentClassCode: String = ""

    private val _hintsUsedMap = mutableMapOf<Int, List<Int>>()
    private val HINT_COST = 10

    // 1. Constantes de recompensa ajustada
    private val COIN_REWARD_PER_HIT = 2 // Recompensa normal: 2 puntos/monedas
    private val COIN_REWARD_PER_HIT_WITH_HINT = 1 // Recompensa con pista: 1 punto/moneda

    var fullQuizList: List<Quiz> = emptyList()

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

    /** Carga todos los quizzes visibles de la clase para el selector de lecciones. */
    fun loadQuiz(classCode: String) {
        currentClassCode = classCode
        _userAnswers.clear()
        _hintsUsedMap.clear()

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            hiddenOptions = emptyList(),
            isHintUsed = false,
            message = null
        )

        viewModelScope.launch {
            try {
                fullQuizList = quizRepository.getVisibleQuizzesByClassCode(classCode)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    message = if (fullQuizList.isEmpty()) "No hay preguntas disponibles" else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Error: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /** Inicia el juego con las preguntas filtradas por la lección seleccionada. */
    fun startQuizForLesson(lessonId: String) {
        quizList = fullQuizList.filter { it.lessonId == lessonId }.shuffled()
        startGame()
    }

    /** Inicia el juego con todas las preguntas cargadas. */
    fun startQuizWithAllContent() {
        quizList = fullQuizList.shuffled()
        startGame()
    }

    /** Lógica común para configurar el estado inicial del juego. */
    private fun startGame() {
        _userAnswers.clear()
        _hintsUsedMap.clear()
        _currentSelectedOption.value = null

        if (quizList.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(
                currentQuiz = quizList[0],
                questionIndex = 0,
                totalQuestions = quizList.size,
                puntos = 0,
                isLoading = false,
                showSummaryScreen = false,
                isReviewMode = false,
                hiddenOptions = emptyList(),
                isHintUsed = false
            )
        } else {
            _uiState.value = _uiState.value.copy(
                message = "No hay preguntas disponibles en esta selección.",
                isLoading = false
            )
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
        val currentQ = state.currentQuiz ?: return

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

            val correctIndex = getSafeCorrectIndex(currentQ.correctAnswer)
            val wrongIndices = (0..3).filter { it != correctIndex }
            val optionsToHide = wrongIndices.shuffled().take(2)

            _hintsUsedMap[currentIndex] = optionsToHide // Registrar uso de pista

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
        if (nextIndex < quizList.size) changeQuestion(nextIndex)
    }

    /** Retrocede a la pregunta anterior si existe. */
    fun previousQuestion() {
        val prevIndex = _uiState.value.questionIndex - 1
        if (prevIndex >= 0) changeQuestion(prevIndex)
    }

    /** Carga una pregunta específica del juego. */
    private fun changeQuestion(index: Int) {
        val quiz = quizList[index]
        val userSelection = _userAnswers[index]
        _currentSelectedOption.value = userSelection
        val correctAnswerIndex = getSafeCorrectIndex(quiz.correctAnswer)

        val savedHiddenOptions = _hintsUsedMap[index] ?: emptyList()
        val isHintPreviouslyUsed = _hintsUsedMap.containsKey(index)

        _uiState.value = _uiState.value.copy(
            currentQuiz = quiz,
            questionIndex = index,
            message = null,
            selectedOptionIndex = userSelection,
            correctOptionIndex = correctAnswerIndex,
            hiddenOptions = savedHiddenOptions,
            isHintUsed = isHintPreviouslyUsed
        )
    }

    // --- LÓGICA DE PUNTUACIÓN AJUSTADA IMPLEMENTADA AQUÍ ---
    /**
     * Finaliza el juego, calcula la puntuación ajustada (por pistas) y guarda el registro
     * de juego, puntos y monedas.
     */
    fun finishQuiz(username: String, userId: String) {
        viewModelScope.launch {
            var aciertos = 0 // Aciertos reales para el GameRecord
            var puntosGanados = 0 // Puntos que se suman al usuario (ajustado por pista)
            var monedasGanadas = 0 // Monedas ganadas (ajustado por pista)

            val summaryList = mutableListOf<QuestionSummary>()

            quizList.forEachIndexed { index, quiz ->
                val respuestaUsuarioIndex = _userAnswers[index]
                val respuestaCorrectaIndex = getSafeCorrectIndex(quiz.correctAnswer)

                val esCorrecta = (respuestaUsuarioIndex == respuestaCorrectaIndex)
                val pistaUsada = _hintsUsedMap.containsKey(index) // Verificar uso de pista

                if (esCorrecta) {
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

                // 1. Obtener texto real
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

                // 2. Guardar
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
                // Usamos puntosGanados (puntuación ajustada) para sumar puntos
                userRepository.addPoints(username, puntosGanados, currentClassCode)

                val record = com.brightfutures.model.GameRecord(
                    studentId = userId,
                    studentName = username,
                    gameType = "Quiz Opciones",
                    lessonId = uiState.value.currentQuiz?.lessonId ?: "General",
                    score = aciertos, // Mantenemos los aciertos reales para el registro
                    maxScore = quizList.size,
                    summary = summaryList
                )

                userRepository.saveGameRecord(record)

                // Usamos monedasGanadas (monedas ajustadas)
                if (monedasGanadas > 0) {
                    userRepository.updateCoins(username, monedasGanadas)
                    _uiState.value = _uiState.value.copy(userCoins = _uiState.value.userCoins + monedasGanadas)
                }
            }

            _uiState.value = _uiState.value.copy(
                puntos = aciertos, // Muestra los aciertos reales en la UI de resumen
                summaryList = summaryList,
                showSummaryScreen = true,
                isReviewMode = false,
                hiddenOptions = emptyList(),
                isHintUsed = false
            )
        }
    }

    /** Activa el modo revisión para una pregunta específica. */
    fun activateReviewMode(questionIndex: Int) {
        changeQuestion(questionIndex)
        _uiState.value = _uiState.value.copy(showSummaryScreen = false, isReviewMode = true, hiddenOptions = emptyList(), isHintUsed = false)
    }

    /** Vuelve de la revisión a la pantalla de resumen. */
    fun backToSummary() {
        _uiState.value = _uiState.value.copy(showSummaryScreen = true, isReviewMode = false)
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}