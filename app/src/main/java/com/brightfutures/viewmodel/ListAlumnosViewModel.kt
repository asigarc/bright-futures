package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.ListAlumnosUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la gestión y listado de alumnos de una clase específica para el profesor.
 * Permite actualizar puntos, monedas y eliminar alumnos.
 *
 * @property repository Repositorio de Usuarios ([UserRepositoy]).
 */
class ListAlumnosViewModel(
    private val repository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(ListAlumnosUiState())
    val uiState: State<ListAlumnosUiState> = _uiState

    /**
     * Carga la lista de alumnos de la clase especificada.
     * @param classCode El código de la clase.
     */
    fun loadAlumnosByClassCode(classCode: String) {
        _uiState.value = _uiState.value.copy(classCode = classCode, isLoading = true)
        viewModelScope.launch {
            try {
                val result = repository.getUsersByClassCode(classCode)
                _uiState.value = _uiState.value.copy(alumnos = result, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error: ${e.message}", isLoading = false)
            }
        }
    }

    /**
     * Actualiza directamente la puntuación de un alumno en la clase actual.
     * @param username Nombre de usuario del alumno.
     * @param newPoints Nueva puntuación total.
     */
    fun updateStudentPoints(username: String, newPoints: Int) {
        val currentClassCode = _uiState.value.classCode
        viewModelScope.launch {
            try {
                val points = newPoints.coerceAtLeast(0)
                repository.updateUserPointsDirectly(username, points, currentClassCode)

                val updatedList = repository.getUsersByClassCode(currentClassCode)
                _uiState.value = _uiState.value.copy(alumnos = updatedList)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error: ${e.message}")
            }
        }
    }

    /**
     * Actualiza directamente la cantidad de monedas de un alumno.
     * @param username Nombre de usuario del alumno.
     * @param newCoins Nueva cantidad total de monedas.
     */
    fun updateStudentCoins(username: String, newCoins: Int) {
        val currentClassCode = _uiState.value.classCode
        viewModelScope.launch {
            try {
                val coins = newCoins.coerceAtLeast(0)
                repository.setUserCoinsDirectly(username, coins)
                val updatedList = repository.getUsersByClassCode(currentClassCode)
                _uiState.value = _uiState.value.copy(alumnos = updatedList)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error monedas: ${e.message}")
            }
        }
    }

    /**
     * Elimina a un alumno por su nombre de usuario y recarga la lista.
     * @param username Nombre de usuario del alumno a eliminar.
     */
    fun deleteStudent(username: String) {
        val currentClassCode = _uiState.value.classCode
        viewModelScope.launch {
            try {
                repository.deleteUser(username)
                val updatedList = repository.getUsersByClassCode(currentClassCode)
                _uiState.value = _uiState.value.copy(alumnos = updatedList, message = "Alumno eliminado")
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al eliminar: ${e.message}")
            }
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() { _uiState.value = _uiState.value.copy(message = null) }
}