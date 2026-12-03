package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Conjugacion
import com.brightfutures.repository.ConjugacionRepository
import com.brightfutures.viewmodel.UIState.AñadirEditarConjugacionUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de negocio para añadir, editar y listar ejercicios
 * de Conjugación de Opción Múltiple ([Conjugacion]) para el profesor.
 *
 * @property repository Repositorio para interactuar con la colección 'conjugacion' en Firestore.
 */
class AddConjugacionViewModel(
    private val repository: ConjugacionRepository = ConjugacionRepository()
) : ViewModel() {

    private val _uiState = mutableStateOf(AñadirEditarConjugacionUiState())
    val uiState: State<AñadirEditarConjugacionUiState> = _uiState


    fun onQuestionChange(value: String) {
        _uiState.value = _uiState.value.copy(question = value)
    }

    fun onOption1Change(value: String) {
        _uiState.value = _uiState.value.copy(option1 = value)
    }

    fun onOption2Change(value: String) {
        _uiState.value = _uiState.value.copy(option2 = value)
    }

    fun onOption3Change(value: String) {
        _uiState.value = _uiState.value.copy(option3 = value)
    }

    fun onOption4Change(value: String) {
        _uiState.value = _uiState.value.copy(option4 = value)
    }

    fun onCorrectAnswerChange(value: String) {
        _uiState.value = _uiState.value.copy(correctAnswer = value)
    }

    fun onLessonIdChange(value: String) {
        _uiState.value = _uiState.value.copy(lessonId = value)
    }

    fun onVisibilityChange(value: Boolean) {
        _uiState.value = _uiState.value.copy(isVisible = value) }

    /**
     * Establece los valores iniciales del formulario para la edición de un ejercicio.
     * @param conjugacion El objeto [Conjugacion] a editar.
     */
    fun setInitialValues(conjugacion: Conjugacion) {
        _uiState.value = _uiState.value.copy(
            question = conjugacion.question,
            option1 = conjugacion.option1,
            option2 = conjugacion.option2,
            option3 = conjugacion.option3,
            option4 = conjugacion.option4,
            correctAnswer = conjugacion.correctAnswer,
            lessonId = conjugacion.lessonId
        )
    }

    /**
     * Guarda un nuevo ejercicio de conjugación en Firestore.
     * Realiza validación de campos obligatorios.
     */
    fun saveConjugacion() {
        val currentState = _uiState.value
        if (currentState.question.isBlank() ||
            currentState.option1.isBlank() ||
            currentState.option2.isBlank() ||
            currentState.option3.isBlank() ||
            currentState.option4.isBlank() ||
            currentState.correctAnswer.isBlank() ||
            currentState.lessonId.isBlank()
        ) {
            _uiState.value = currentState.copy(message = "Todos los campos (incluida la lección) son obligatorios")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(isLoading = true)

                val conjugacion = Conjugacion(
                    question = currentState.question,
                    classcode = currentState.classCode,
                    lessonId = currentState.lessonId,
                    option1 = currentState.option1,
                    option2 = currentState.option2,
                    option3 = currentState.option3,
                    option4 = currentState.option4,
                    correctAnswer = currentState.correctAnswer,
                    isVisible = currentState.isVisible
                )

                repository.addConjugacion(conjugacion)
                _uiState.value = _uiState.value.copy(
                    question = "",
                    option1 = "",
                    option2 = "",
                    option3 = "",
                    option4 = "",
                    correctAnswer = "",
                    message = "Conjugación guardada correctamente",
                    isLoading = false,
                    isVisible = false
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al guardar: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Actualiza un ejercicio de conjugación existente en Firestore.
     * @param id El ID del documento a actualizar.
     */
    fun updateConjugacion(id: String) {
        val currentState = _uiState.value
        if (currentState.question.isBlank() ||
            currentState.option1.isBlank() ||
            currentState.option2.isBlank() ||
            currentState.option3.isBlank() ||
            currentState.option4.isBlank() ||
            currentState.correctAnswer.isBlank() ||
            currentState.lessonId.isBlank()
        ) {
            _uiState.value = currentState.copy(message = "Todos los campos son obligatorios")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(isLoading = true)

                val conjugacion = Conjugacion(
                    question = currentState.question,
                    lessonId = currentState.lessonId,
                    option1 = currentState.option1,
                    option2 = currentState.option2,
                    option3 = currentState.option3,
                    option4 = currentState.option4,
                    correctAnswer = currentState.correctAnswer,
                    isVisible = currentState.isVisible
                )

                repository.updateConjugacion(id, conjugacion)
                _uiState.value = AñadirEditarConjugacionUiState(message = "Conjugación actualizada correctamente")

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al actualizar: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Elimina un ejercicio de conjugación por su ID y recarga la lista.
     * @param id El ID del documento a eliminar.
     */
    fun deleteConjugacion(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteConjugacion(id)
                _uiState.value = _uiState.value.copy(message = "Conjugación eliminada correctamente")
                loadConjugacionesByClassCode(_uiState.value.classCode)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al eliminar: ${e.message}")
            }
        }
    }

    /**
     * Cambia la visibilidad de TODOS los ejercicios dentro de una lección/carpeta.
     * Recarga la lista tras la actualización.
     * @param lessonId La ID de la lección a modificar.
     * @param isVisible El nuevo estado de visibilidad (true/false).
     */
    fun toggleLessonVisibility(lessonId: String, isVisible: Boolean) {
        viewModelScope.launch {
            try {
                val items = repository.getAllByLessonId(lessonId)
                items.forEach {
                    if (it.isVisible != isVisible) repository.updateConjugacion(it.id, it.copy(isVisible = isVisible))
                }
                loadConjugacionesByClassCode(_uiState.value.classCode)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = e.message)
            }
        }
    }

    /**
     * Limpia el mensaje transitorio de la UI.
     */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    /**
     * Carga un ejercicio por su ID y establece los valores para la edición.
     * @param id El ID del documento a cargar.
     */
    fun loadConjugacionById(id: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val conjugacion = repository.getConjugacionById(id)
                conjugacion?.let { setInitialValues(it) }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al cargar conjugación: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Establece el código de clase actual para futuras operaciones CRUD.
     * @param code El código de la clase.
     */
    fun setClassCode(code: String) {
        _uiState.value = _uiState.value.copy(classCode = code)
    }

    /**
     * Carga todos los ejercicios de Conjugación de Opción Múltiple asociados a una clase.
     * @param classCode El código de la clase.
     */
    fun loadConjugacionesByClassCode(classCode: String) {
        _uiState.value = _uiState.value.copy(classCode = classCode)
        viewModelScope.launch {
            val result = repository.getConjugacionesByClassCode(classCode)
            _uiState.value = _uiState.value.copy(conjugaciones = result)
        }
    }
}