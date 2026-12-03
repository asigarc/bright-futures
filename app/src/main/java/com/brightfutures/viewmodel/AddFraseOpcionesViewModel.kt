package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Frase
import com.brightfutures.repository.FraseOpcionesRepository
import com.brightfutures.viewmodel.UIState.AddFraseOpcionesUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de negocio para añadir, editar y listar ejercicios
 * de Frase de Opción Múltiple ([Frase]) para el profesor.
 *
 * @property repository Repositorio para interactuar con la colección 'frases'.
 */
class AddFraseOpcionesViewModel(
    private val repository: FraseOpcionesRepository = FraseOpcionesRepository()
) : ViewModel() {

    private val _uiState = mutableStateOf(AddFraseOpcionesUiState())
    val uiState: State<AddFraseOpcionesUiState> = _uiState

    fun onQuestionChange(v: String) { _uiState.value = _uiState.value.copy(frase = v) }
    fun onLessonIdChange(v: String) { _uiState.value = _uiState.value.copy(lessonId = v) }
    fun onOption1Change(v: String) { _uiState.value = _uiState.value.copy(option1 = v) }
    fun onOption2Change(v: String) { _uiState.value = _uiState.value.copy(option2 = v) }
    fun onOption3Change(v: String) { _uiState.value = _uiState.value.copy(option3 = v) }
    fun onOption4Change(v: String) { _uiState.value = _uiState.value.copy(option4 = v) }
    fun onCorrectAnswerChange(v: String) { _uiState.value = _uiState.value.copy(correctAnswer = v) }

    fun onVisibilityChange(v: Boolean) { _uiState.value = _uiState.value.copy(isVisible = v) }

    /**
     * Establece los valores iniciales del formulario para la edición.
     * @param frase El objeto [Frase] a editar.
     */
    fun setInitialValues(frase: Frase) {
        _uiState.value = _uiState.value.copy(
            frase = frase.frase,
            lessonId = frase.lessonId,
            option1 = frase.option1,
            option2 = frase.option2,
            option3 = frase.option3,
            option4 = frase.option4,
            correctAnswer = frase.correctAnswer,
            classCode = frase.classcode,
            isVisible = frase.isVisible
        )
    }

    /**
     * Guarda una nueva frase de opción múltiple en Firestore.
     */
    fun saveFrase() {
        val s = _uiState.value
        if (s.frase.isBlank() || s.lessonId.isBlank()) {
            _uiState.value = s.copy(message = "Rellena los campos obligatorios")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = s.copy(isLoading = true)
                val frase = Frase(
                    frase = s.frase,
                    lessonId = s.lessonId,
                    classcode = s.classCode,
                    option1 = s.option1,
                    option2 = s.option2,
                    option3 = s.option3,
                    option4 = s.option4,
                    correctAnswer = s.correctAnswer,
                    isVisible = s.isVisible
                )
                repository.addFrase(frase)
                _uiState.value = s.copy(
                    frase = "", option1 = "", option2 = "", option3 = "", option4 = "", correctAnswer = "",
                    message = "Guardado", isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = s.copy(message = e.message, isLoading = false)
            }
        }
    }

    /**
     * Actualiza una frase existente.
     * @param id El ID del documento a actualizar.
     */
    fun updateFrase(id: String) {
        val s = _uiState.value
        viewModelScope.launch {
            try {
                _uiState.value = s.copy(isLoading = true)
                val frase = Frase(
                    frase = s.frase,
                    lessonId = s.lessonId,
                    classcode = s.classCode,
                    option1 = s.option1,
                    option2 = s.option2,
                    option3 = s.option3,
                    option4 = s.option4,
                    correctAnswer = s.correctAnswer,
                    isVisible = s.isVisible
                )
                repository.updateFrase(id, frase)
                _uiState.value = s.copy(message = "Actualizado", isLoading = false)
            } catch (e: Exception) {
                _uiState.value = s.copy(message = e.message, isLoading = false)
            }
        }
    }

    /**
     * Elimina una frase por su ID y recarga la lista.
     * @param id El ID del documento a eliminar.
     */
    fun deleteFrase(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteFrase(id)
                loadFrasesByClassCode(_uiState.value.classCode)
                _uiState.value = _uiState.value.copy(message = "Eliminado")
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = e.message)
            }
        }
    }

    /**
     * Cambia la visibilidad de TODAS las frases dentro de una lección/carpeta.
     * Recarga la lista tras la actualización.
     * @param lessonId La ID de la lección a modificar.
     * @param isVisible El nuevo estado de visibilidad (true/false).
     */
    fun toggleLessonVisibility(lessonId: String, isVisible: Boolean) {
        viewModelScope.launch {
            try {
                val items = repository.getAllByLessonId(lessonId)
                items.forEach {
                    if (it.isVisible != isVisible) repository.updateFrase(it.id, it.copy(isVisible = isVisible))
                }
                loadFrasesByClassCode(_uiState.value.classCode)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = e.message)
            }
        }
    }

    /**
     * Carga todos los ejercicios de Frase de Opción Múltiple asociados a una clase.
     * @param classCode El código de la clase.
     */
    fun loadFrasesByClassCode(classCode: String) {
        _uiState.value = _uiState.value.copy(classCode = classCode)
        viewModelScope.launch {
            try {
                val result = repository.getFrasesByClassCode(classCode)
                _uiState.value = _uiState.value.copy(frases = result)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = e.message)
            }
        }
    }

    /**
     * Carga una frase por su ID y establece los valores para la edición.
     * @param id El ID del documento a cargar.
     */
    fun loadFraseById(id: String) {
        viewModelScope.launch {
            val item = repository.getFraseById(id)
            item?.let { setInitialValues(it) }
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
     * Limpia el mensaje transitorio de la UI.
     */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}