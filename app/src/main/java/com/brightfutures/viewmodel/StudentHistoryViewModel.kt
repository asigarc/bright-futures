package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.GameRecord
import com.brightfutures.repository.UserRepositoy
import kotlinx.coroutines.launch

/**
 * Estado de la UI para la pantalla de Historial de Juegos.
 *
 * @property records Lista de [GameRecord]s completados por el alumno.
 * @property isLoading Indicador de carga.
 * @property studentName Nombre del alumno cuyo historial se muestra.
 */
data class StudentHistoryUiState(
    val records: List<GameRecord> = emptyList(),
    val isLoading: Boolean = false,
    val studentName: String = ""
)

/**
 * ViewModel encargado de cargar y gestionar el historial de juegos completados de un alumno.
 *
 * @property repository Repositorio de Usuarios ([UserRepositoy]) para obtener el historial.
 */
class StudentHistoryViewModel(
    private val repository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    val uiState = mutableStateOf(StudentHistoryUiState())

    /**
     * Carga el historial de juegos de un alumno.
     * @param studentId ID del alumno (UID de Firestore).
     * @param name Nombre visible del alumno.
     */
    fun loadHistory(studentId: String, name: String) {
        uiState.value = uiState.value.copy(isLoading = true, studentName = name)
        viewModelScope.launch {
            try {
                val history = repository.getGameHistoryByStudent(studentId)
                uiState.value = uiState.value.copy(records = history, isLoading = false)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(isLoading = false)
            }
        }
    }
}