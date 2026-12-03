package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Quiz
import com.brightfutures.repository.QuizRepository
import com.brightfutures.viewmodel.UIState.AñadirEditarQuizUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de negocio para añadir, editar y listar ejercicios
 * de Quiz (Opción Múltiple) para el profesor.
 *
 * @property repository Repositorio para interactuar con la colección 'quiz' en Firestore.
 */
class AddQuizViewModel(
    private val repository: QuizRepository = QuizRepository()
) : ViewModel() {

    private val _uiState = mutableStateOf(AñadirEditarQuizUiState())
    val uiState: State<AñadirEditarQuizUiState> = _uiState
    fun onLessonIdChange(value: String) { _uiState.value = _uiState.value.copy(lessonId = value) }
    fun onQuestionChange(value: String) { _uiState.value = _uiState.value.copy(question = value) }
    fun onOption1Change(value: String) { _uiState.value = _uiState.value.copy(option1 = value) }
    fun onOption2Change(value: String) { _uiState.value = _uiState.value.copy(option2 = value) }
    fun onOption3Change(value: String) { _uiState.value = _uiState.value.copy(option3 = value) }
    fun onOption4Change(value: String) { _uiState.value = _uiState.value.copy(option4 = value) }
    fun onCorrectAnswerChange(value: String) { _uiState.value = _uiState.value.copy(correctAnswer = value) }

    /** Cambia el estado de visibilidad individual del Quiz. */
    fun onVisibilityChange(value: Boolean) { _uiState.value = _uiState.value.copy(isVisible = value) }

    /**
     * Establece los valores iniciales del formulario para la edición de un Quiz.
     * @param quiz El objeto [Quiz] a editar.
     */
    fun setInitialValues(quiz: Quiz) {
        _uiState.value = _uiState.value.copy(
            question = quiz.question,
            option1 = quiz.option1,
            option2 = quiz.option2,
            option3 = quiz.option3,
            option4 = quiz.option4,
            correctAnswer = quiz.correctAnswer,
            lessonId = quiz.lessonId,
            isVisible = quiz.isVisible,
            classCode = quiz.classcode
        )
    }

    /** Guarda un nuevo Quiz en Firestore. */
    fun saveQuiz() {
        val currentState = _uiState.value
        if (currentState.question.isBlank() || currentState.lessonId.isBlank()) {
            _uiState.value = currentState.copy(message = "Rellena los campos obligatorios")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(isLoading = true)
                val quiz = Quiz(
                    classcode = currentState.classCode,
                    lessonId = currentState.lessonId,
                    question = currentState.question,
                    option1 = currentState.option1,
                    option2 = currentState.option2,
                    option3 = currentState.option3,
                    option4 = currentState.option4,
                    correctAnswer = currentState.correctAnswer,
                    isVisible = currentState.isVisible
                )
                repository.addQuiz(quiz)
                _uiState.value = _uiState.value.copy(
                    question = "", option1 = "", option2 = "", option3 = "", option4 = "", correctAnswer = "",
                    message = "Quiz guardado", isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error: ${e.message}", isLoading = false)
            }
        }
    }

    /**
     * Actualiza un Quiz existente.
     * @param id ID del documento a actualizar.
     */
    fun updateQuiz(id: String) {
        val currentState = _uiState.value
        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(isLoading = true)
                val quiz = Quiz(
                    question = currentState.question,
                    option1 = currentState.option1,
                    option2 = currentState.option2,
                    option3 = currentState.option3,
                    option4 = currentState.option4,
                    correctAnswer = currentState.correctAnswer,
                    lessonId = currentState.lessonId,
                    isVisible = currentState.isVisible
                )
                repository.updateQuiz(id, quiz)
                _uiState.value = currentState.copy(message = "Actualizado", isLoading = false)
            } catch (e: Exception) {
                _uiState.value = currentState.copy(message = "Error: ${e.message}", isLoading = false)
            }
        }
    }

    /**
     * Elimina un Quiz por su ID y recarga la lista.
     * @param id ID del documento a eliminar.
     */
    fun deleteQuiz(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteQuiz(id)
                _uiState.value = _uiState.value.copy(message = "Eliminado")
                loadQuizzesByClassCode(_uiState.value.classCode)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error: ${e.message}")
            }
        }
    }

    /**
     * Cambia la visibilidad de todos los Quizzes dentro de una lección/carpeta.
     * @param lessonId ID de la lección.
     * @param isVisible Nuevo estado de visibilidad.
     */
    fun toggleLessonVisibility(lessonId: String, isVisible: Boolean) {
        viewModelScope.launch {
            try {
                val quizzes = repository.getAllQuizzesByLessonId(lessonId)
                quizzes.forEach { quiz ->
                    if (quiz.isVisible != isVisible) {
                        repository.updateQuiz(quiz.id, quiz.copy(isVisible = isVisible))
                    }
                }
                loadQuizzesByClassCode(_uiState.value.classCode)
                _uiState.value = _uiState.value.copy(message = "Visibilidad lección actualizada")
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error: ${e.message}")
            }
        }
    }

    /**
     * Carga todos los Quizzes asociados a una clase.
     * @param classCode Código de la clase.
     */
    fun loadQuizzesByClassCode(classCode: String) {
        _uiState.value = _uiState.value.copy(classCode = classCode)
        viewModelScope.launch {
            try {
                val result = repository.getQuizzesByClassCode(classCode)
                _uiState.value = _uiState.value.copy(quizzes = result, message = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = e.message)
            }
        }
    }

    /**
     * Carga un Quiz por su ID para la edición.
     * @param id ID del documento a cargar.
     */
    fun loadQuizById(id: String) {
        viewModelScope.launch {
            val quiz = repository.getQuizById(id)
            quiz?.let { setInitialValues(it) }
        }
    }

    /** Establece el código de clase actual. */
    fun setClassCode(code: String) {
        _uiState.value = _uiState.value.copy(classCode = code)
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() { _uiState.value = _uiState.value.copy(message = null) }
}