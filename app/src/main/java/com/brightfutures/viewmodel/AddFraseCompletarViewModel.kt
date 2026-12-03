package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.FraseCompletar
import com.brightfutures.repository.FraseCompletarRepository
import com.brightfutures.viewmodel.UIState.AddFraseCompletarUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de negocio para añadir, editar y listar ejercicios
 * de Frase de Completar Espacios ([FraseCompletar]).
 *
 * @property repository Repositorio para interactuar con la colección 'frases_completar'.
 */
class AddFraseCompletarViewModel(
    private val repository: FraseCompletarRepository = FraseCompletarRepository()
) : ViewModel() {

    val uiState = mutableStateOf(AddFraseCompletarUiState())

    fun setClassCode(code: String) { uiState.value = uiState.value.copy(classCode = code) }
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
            uiState.value = uiState.value.copy(isLoading = true)
            repository.getById(id)?.let {
                uiState.value = uiState.value.copy(
                    question = it.question,
                    correctAnswer = it.correctAnswer,
                    lessonId = it.lessonId,
                    classCode = it.classcode,
                    isVisible = it.isVisible,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Guarda un nuevo ejercicio de Frase (Completar Espacios) en Firestore.
     */
    fun save() {
        val s = uiState.value
        if (s.question.isBlank() || s.correctAnswer.isBlank() || s.lessonId.isBlank()) {
            uiState.value = s.copy(message = "Todos los campos son obligatorios")
            return
        }
        viewModelScope.launch {
            uiState.value = s.copy(isLoading = true)
            repository.add(FraseCompletar(
                classcode = s.classCode,
                lessonId = s.lessonId,
                question = s.question,
                correctAnswer = s.correctAnswer.trim(),
                isVisible = s.isVisible
            ))
            uiState.value = uiState.value.copy(
                isLoading = false,
                message = "Frase guardada",
                question = "", correctAnswer = ""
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
            repository.update(id, FraseCompletar(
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
     * Cambia la visibilidad de TODOS los ejercicios dentro de una lección/carpeta.
     * Recarga la lista tras la actualización.
     * @param lessonId La ID de la lección a modificar.
     * @param isVisible El nuevo estado de visibilidad (true/false).
     */
    fun toggleLessonVisibility(lessonId: String, isVisible: Boolean) {
        viewModelScope.launch {
            try {
                val items = repository.getByLessonId(lessonId)
                items.forEach {
                    if (it.isVisible != isVisible) repository.update(it.id, it.copy(isVisible = isVisible))
                }
                loadByClassCode(uiState.value.classCode)
                uiState.value = uiState.value.copy(message = "Visibilidad actualizada")
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(message = e.message)
            }
        }
    }

    /**
     * Carga todos los ejercicios de Frase (Completar Espacios) asociados a una clase.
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
     * Limpia el mensaje transitorio de la UI.
     */
    fun clearMessage() { uiState.value = uiState.value.copy(message = null) }
}