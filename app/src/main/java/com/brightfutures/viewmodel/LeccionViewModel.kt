package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Leccion
import com.brightfutures.repository.LeccionRepository
import kotlinx.coroutines.launch

/**
 * Estado de la UI para el listado de Lecciones (Carpetas).
 *
 * @property lecciones Lista de [Leccion] disponibles.
 * @property isLoading Indicador de carga.
 * @property message Mensaje transitorio.
 */
data class LeccionUiState(
    val lecciones: List<Leccion> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null
)

/**
 * ViewModel encargado de la gestión CRUD de las Lecciones (Carpetas) para el profesor.
 *
 * @property repository Repositorio de Lecciones ([LeccionRepository]).
 */
class LeccionViewModel(
    private val repository: LeccionRepository = LeccionRepository()
) : ViewModel() {

    var uiState = mutableStateOf(LeccionUiState())
        private set

    /**
     * Carga las lecciones asociadas a un código de clase y un tipo de juego.
     * @param classCode Código de la clase.
     * @param tipoJuego Tipo de contenido asociado a la lección (ej: "QUIZ", "FLASHCARD").
     */
    fun loadLecciones(classCode: String, tipoJuego: String) {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)
            try {
                val result = repository.getLeccionesByClassAndType(classCode, tipoJuego)
                uiState.value = uiState.value.copy(lecciones = result, isLoading = false)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(message = e.message, isLoading = false)
            }
        }
    }

    /**
     * Añade una nueva lección/carpeta.
     * @param titulo Título de la nueva lección.
     * @param classCode Código de la clase.
     * @param tipoJuego Tipo de contenido asociado.
     */
    fun addLeccion(titulo: String, classCode: String, tipoJuego: String) {
        viewModelScope.launch {
            val nueva = Leccion(titulo = titulo, classCode = classCode, tipoJuego = tipoJuego, isVisible = true)
            repository.addLeccion(nueva)
            loadLecciones(classCode, tipoJuego)
        }
    }

    /**
     * Elimina una lección por su ID y recarga la lista.
     * @param id ID de la lección.
     * @param classCode Código de la clase.
     * @param tipoJuego Tipo de contenido.
     */
    fun deleteLeccion(id: String, classCode: String, tipoJuego: String) {
        viewModelScope.launch {
            repository.deleteLeccion(id)
            loadLecciones(classCode, tipoJuego)
        }
    }

    /**
     * Alterna la visibilidad de una lección.
     * Nota: La implementación en el repositorio solo actualiza la lección, no el contenido asociado.
     * @param leccion La [Leccion] a modificar.
     */
    fun toggleVisibility(leccion: Leccion) {
        viewModelScope.launch {
            val updatedList = uiState.value.lecciones.map {
                if (it.id == leccion.id) it.copy(isVisible = !leccion.isVisible) else it
            }
            uiState.value = uiState.value.copy(lecciones = updatedList)

            try {
                repository.updateLeccionVisibility(leccion.id, !leccion.isVisible)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(message = "Error al actualizar visibilidad")
                loadLecciones(leccion.classCode, leccion.tipoJuego)
            }
        }
    }
}