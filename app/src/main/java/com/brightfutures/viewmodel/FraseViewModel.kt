package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Frase
import com.brightfutures.model.QuestionSummary
import com.brightfutures.model.GameRecord // Asegúrate de tener este import
import com.brightfutures.repository.FraseOpcionesRepository
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.FraseUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica del juego de Frases (Opción Múltiple).
 * Gestiona la carga de frases, la respuesta del usuario, la lógica de pistas (50/50)
 * y el guardado del resultado final (puntos y monedas ajustadas).
 *
 * @property repository Repositorio para cargar frases.
 * @property userRepository Repositorio para gestionar puntos y monedas del usuario.
 */
class FraseViewModel(
    private val repository: FraseOpcionesRepository = FraseOpcionesRepository(),
    private val userRepository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(FraseUiState())
    val uiState: State<FraseUiState> = _uiState

    // LISTA COMPLETA
    var fullFraseList: List<Frase> = emptyList()
        private set

    // LISTA JUEGO
    private var currentFilteredList: List<Frase> = emptyList()

    private val _userAnswers = mutableMapOf<Int, Int>()
    private val _currentSelectedOption = mutableStateOf<Int?>(null)
    val currentSelectedOption: State<Int?> = _currentSelectedOption
    private var currentClassCode: String = ""

    private val _hintsUsedMap = mutableMapOf<Int, List<Int>>()
    private val HINT_COST = 10

    // 1. Constantes de recompensa ajustada
    private val COIN_REWARD_PER_HIT = 2 // Recompensa normal: 2 puntos/monedas
    private val COIN_REWARD_PER_HIT_WITH_HINT = 1 // Recompensa con pista: 1 punto/moneda

    /** Convierte la respuesta correcta (ej: "1", "2") a un índice de lista (0, 1). */
    private fun getSafeCorrectIndex(answerRaw: String): Int {
        val numberString = answerRaw.filter { it.isDigit() }
        return if (numberString.isNotEmpty()) {
            (numberString.toInt() - 1).coerceIn(0, 3)
        } else {
            0
        }
    }

    // CARGA
    /** Carga todas las frases visibles de la clase para el selector de lecciones. */
    fun loadFrases(classCode: String) {
        currentClassCode = classCode
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            currentFrase = null,
            message = null
        )

        viewModelScope.launch {
            try {
                fullFraseList = repository.getVisibleFrasesByClassCode(classCode)
                if (fullFraseList.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                } else {
                    _uiState.value = _uiState.value.copy(
                        message = "No hay frases disponibles",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Error: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /** Inicia el juego con las frases filtradas por la lección seleccionada. */
    fun startFraseForLesson(lessonId: String) {
        val filtered = fullFraseList.filter { it.lessonId == lessonId }.shuffled()
        startGame(filtered)
    }

    /** Inicia el juego con todas las frases cargadas. */
    fun startFraseWithAllContent() {
        val allContent = fullFraseList.shuffled()
        startGame(allContent)
    }

    private fun startGame(list: List<Frase>) {
        if (list.isNotEmpty()) {
            currentFilteredList = list
            _userAnswers.clear()
            _hintsUsedMap.clear() // Limpiar mapa de pistas
            _currentSelectedOption.value = null

            _uiState.value = _uiState.value.copy(
                currentFrase = currentFilteredList[0],
                questionIndex = 0,
                totalQuestions = currentFilteredList.size,
                puntos = 0,
                showSummaryScreen = false,
                isReviewMode = false,
                hiddenOptions = emptyList(),
                isHintUsed = false
            )
        } else {
            _uiState.value = _uiState.value.copy(message = "No hay frases disponibles")
        }
    }

    // MONEDAS Y PISTAS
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
        val currentF = state.currentFrase ?: return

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

            val correctIndex = getSafeCorrectIndex(currentF.correctAnswer)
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

    /** Registra la respuesta del usuario para la pregunta actual. */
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
        val frase = currentFilteredList[index]
        val userSelection = _userAnswers[index]
        _currentSelectedOption.value = userSelection
        val correctAnswerIndex = getSafeCorrectIndex(frase.correctAnswer)

        val savedHiddenOptions = _hintsUsedMap[index] ?: emptyList()
        val isHintPreviouslyUsed = _hintsUsedMap.containsKey(index)

        _uiState.value = _uiState.value.copy(
            currentFrase = frase,
            questionIndex = index,
            message = null,
            selectedOptionIndex = userSelection,
            correctOptionIndex = correctAnswerIndex,
            hiddenOptions = savedHiddenOptions,
            isHintUsed = isHintPreviouslyUsed
        )
    }

    // FINALIZAR JUEGO (Lógica de puntuación ajustada)
    /**
     * Finaliza el juego, calcula la puntuación ajustada (por pistas) y guarda el registro
     * de juego, puntos y monedas.
     */
    fun finishGame(username: String, userId: String) {
        viewModelScope.launch {
            var aciertos = 0 // Aciertos reales para el GameRecord
            var puntosGanados = 0 // Puntos que se suman al usuario (ajustado por pista)
            var monedasGanadas = 0 // Monedas ganadas (ajustado por pista)

            val summaryList = mutableListOf<QuestionSummary>()

            currentFilteredList.forEachIndexed { index, frase ->
                // 1. Índices
                val respuestaUsuarioIndex = _userAnswers[index]
                val respuestaCorrectaIndex = getSafeCorrectIndex(frase.correctAnswer)

                // 2. Comprobar y obtener estado de la pista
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

                // 3. Convertir a Texto (Manejo seguro de nulos)
                val listaOpciones = listOf(frase.option1, frase.option2, frase.option3, frase.option4)

                val userAnsText = if (respuestaUsuarioIndex != null && respuestaUsuarioIndex >= 0 && respuestaUsuarioIndex < listaOpciones.size) {
                    listaOpciones[respuestaUsuarioIndex]
                } else {
                    "Sin responder"
                }

                val correctAnsText = if (respuestaCorrectaIndex >= 0 && respuestaCorrectaIndex < listaOpciones.size) {
                    listaOpciones[respuestaCorrectaIndex]
                } else {
                    "Error"
                }

                summaryList.add(
                    QuestionSummary(
                        questionText = formatearFraseResumen(frase.frase),
                        userAnswer = userAnsText,
                        correctAnswer = correctAnsText,
                        isCorrect = esCorrecta,
                        questionIndex = index
                    )
                )
            }

            if (username.isNotEmpty()) {
                // Usamos puntosGanados (puntuación ajustada) para sumar puntos
                userRepository.addPoints(username, puntosGanados, currentClassCode)

                val record = GameRecord(
                    studentId = userId,
                    studentName = username,
                    gameType = "Frases Opciones",
                    lessonId = uiState.value.currentFrase?.lessonId ?: "General",
                    score = aciertos, // Mantenemos los aciertos reales para el registro
                    maxScore = currentFilteredList.size,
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

    /** Helper: Formatea la frase para el resumen reemplazando [ ] con guiones bajos. */
    private fun formatearFraseResumen(fraseRaw: String): String {
        val start = fraseRaw.indexOf("[")
        val end = fraseRaw.indexOf("]")
        if (start != -1 && end != -1) {
            return fraseRaw.replaceRange(start, end + 1, "_____")
        }
        return fraseRaw
    }
}