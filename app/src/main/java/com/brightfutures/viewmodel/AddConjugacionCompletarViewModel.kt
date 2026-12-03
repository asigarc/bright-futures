package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.ConjugacionCompletar
import com.brightfutures.repository.ConjugacionCompletarRepository
import com.brightfutures.viewmodel.UIState.AddConjugacionCompletarUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de negocio para añadir, editar y listar ejercicios
 * de Conjugación de Completar Espacios ([ConjugacionCompletar]).
 *
 * @property repository Repositorio para interactuar con la colección 'conjugacion_completar'.
 */
class AddConjugacionCompletarViewModel(
    private val repository: ConjugacionCompletarRepository = ConjugacionCompletarRepository()
) : ViewModel() {

    val uiState = mutableStateOf(AddConjugacionCompletarUiState())

    fun setClassCode(code: String) {
        uiState.value = uiState.value.copy(classCode = code)
    }

    fun onQuestionChange(v: String) { uiState.value = uiState.value.copy(question = v) }
    fun onAnswerChange(v: String) { uiState.value = uiState.value.copy(correctAnswer = v) }
    fun onLessonIdChange(v: String) { uiState.value = uiState.value.copy(lessonId = v) }
    fun onVisibilityChange(v: Boolean) { uiState.value = uiState.value.copy(isVisible = v) }

    /**
     * Carga un ejercicio por su ID para su edición.
     * @param id El ID del documento a cargar.
     */
    fun loadById(id: String) {
        viewModelScope.launch {
            repository.getById(id)?.let {
                uiState.value = uiState.value.copy(
                    question = it.question,
                    correctAnswer = it.correctAnswer,
                    lessonId = it.lessonId,
                    classCode = it.classcode,
                    isVisible = it.isVisible
                )
            }
        }
    }

    /**
     * Guarda un nuevo ejercicio de Conjugación (Completar Espacios) en Firestore.
     */
    fun save() {
        val s = uiState.value
        viewModelScope.launch {
            repository.add(ConjugacionCompletar(
                classcode = s.classCode,
                lessonId = s.lessonId,
                question = s.question,
                correctAnswer = s.correctAnswer,
                isVisible = s.isVisible
            ))
            uiState.value = uiState.value.copy(
                isLoading = false,
                message = "Guardado correctamente",
                question = "", correctAnswer = "",
                isVisible = false
            )
        }
    }

    /**
     * Actualiza un ejercicio existente.
     * @param id El ID del documento a actualizar.
     */
    fun update(id: String) {
        val s = uiState.value
        viewModelScope.launch {
            uiState.value = s.copy(isLoading = true)
            repository.update(id, ConjugacionCompletar(
                classcode = s.classCode,
                lessonId = s.lessonId,
                question = s.question,
                correctAnswer = s.correctAnswer.trim(),
                isVisible = s.isVisible
            ))
            uiState.value = s.copy(isLoading = false, message = "Actualizado")
        }
    }

    /**
     * Elimina un ejercicio por su ID y recarga la lista.
     * @param id El ID del documento a eliminar.
     */
    fun delete(id: String) {
        viewModelScope.launch {
            repository.delete(id)
            loadByClassCode(uiState.value.classCode)
        }
    }

    /**
     * Carga todos los ejercicios de Conjugación (Completar Espacios) asociados a una clase.
     * @param code El código de la clase.
     */
    fun loadByClassCode(code: String) {
        uiState.value = uiState.value.copy(classCode = code, isLoading = true)
        viewModelScope.launch {
            val list = repository.getByClassCode(code)
            uiState.value = uiState.value.copy(lista = list, isLoading = false)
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
                val items = repository.getByLessonId(lessonId)

                items.forEach { item ->
                    if (item.isVisible != isVisible) {
                        repository.update(item.id, item.copy(isVisible = isVisible))
                    }
                }

                loadByClassCode(uiState.value.classCode)

                uiState.value = uiState.value.copy(
                    message = if (isVisible) "Lección visible" else "Lección oculta"
                )
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(message = "Error: ${e.message}")
            }
        }
    }

    /**
     * Limpia el mensaje transitorio de la UI.
     */
    fun clearMessage() { uiState.value = uiState.value.copy(message = null) }
}