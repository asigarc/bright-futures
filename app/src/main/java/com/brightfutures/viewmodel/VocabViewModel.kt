package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Vocabulario
import com.brightfutures.repository.VocabRepository
import com.brightfutures.viewmodel.UIState.VocabUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de negocio para la pantalla de visualización de Vocabulario
 * por parte del alumno.
 *
 * @property repo Repositorio de Vocabulario ([VocabRepository]).
 */
class VocabViewModel(
    private val repo: VocabRepository = VocabRepository()
) : ViewModel() {

    private val _uiState = mutableStateOf(VocabUiState())
    val uiState: State<VocabUiState> = _uiState

    /**
     * Carga el vocabulario visible asociado a un código de clase.
     * @param classCode Código de la clase.
     */
    fun loadVocabs(classCode: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val vocabs = repo.getVocabByClassCode(classCode)
                _uiState.value = _uiState.value.copy(
                    vocabList = vocabs,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    message = "Error al cargar vocabulario: ${e.message}"
                )
            }
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}