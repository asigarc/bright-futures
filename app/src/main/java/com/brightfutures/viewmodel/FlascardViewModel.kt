package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Flashcard
import com.brightfutures.repository.FlashcardRepository
import com.brightfutures.viewmodel.UIState.FlashcardUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica del juego de Flashcards.
 * Gestiona la carga de tarjetas, la navegación entre ellas y el estado de la lista.
 *
 * @property repository Repositorio de Flashcards ([FlashcardRepository]).
 */
class FlashcardViewModel(
    private val repository: FlashcardRepository = FlashcardRepository()
) : ViewModel() {

    private val _uiState = mutableStateOf(FlashcardUiState())
    val uiState: State<FlashcardUiState> = _uiState

    // LISTA COMPLETA (Para el selector de lecciones)
    var fullFlashcardList: List<Flashcard> = emptyList()
        private set

    // 1. CARGA INICIAL (Descarga todo)
    /**
     * Carga todas las Flashcards visibles de la clase.
     * @param classCode Código de la clase.
     */
    fun loadFlashcards(classCode: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // Obtenemos TODAS las cartas visibles de la clase
                fullFlashcardList = repository.getVisibleFlashcardsByClassCode(classCode)

                // Si está vacía de verdad (ni carpetas ni cartas)
                if (fullFlashcardList.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        message = "No hay flashcards disponibles",
                        isLoading = false,
                        flashcards = emptyList() // Asegurar lista vacía
                    )
                } else {
                    // No seteamos 'flashcards' aquí para no mostrar nada hasta elegir lección
                    _uiState.value = _uiState.value.copy(isLoading = false, message = null)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Error al cargar: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    // 2. JUGAR POR LECCIÓN
    /** Inicia el juego con las tarjetas filtradas por la lección seleccionada. */
    fun startFlashcardForLesson(lessonId: String) {
        val filtered = fullFlashcardList.filter { it.lessonId == lessonId }.shuffled()
        startGame(filtered)
    }

    // 3. JUGAR TODO (BYPASS) - ¡NUEVO!
    /** Inicia el juego con todas las tarjetas visibles cargadas. */
    fun startFlashcardWithAllContent() {
        val allContent = fullFlashcardList.shuffled()
        startGame(allContent)
    }

    /** Lógica común de inicio del juego. */
    private fun startGame(list: List<Flashcard>) {
        if (list.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(
                flashcards = list, // Lista activa para el juego
                currentFlashcard = list[0],
                questionIndex = 0,
                totalQuestions = list.size,
                isLoading = false,
                message = null
            )
        } else {
            _uiState.value = _uiState.value.copy(
                message = "No hay flashcards en esta selección",
                isLoading = false
            )
        }
    }

    /** Avanza a la siguiente tarjeta si existe. */
    fun nextCard() {
        val currentList = _uiState.value.flashcards ?: return
        val currentIndex = _uiState.value.questionIndex
        if (currentIndex < currentList.size - 1) {
            val nextIndex = currentIndex + 1
            _uiState.value = _uiState.value.copy(
                currentFlashcard = currentList[nextIndex],
                questionIndex = nextIndex
            )
        }
    }

    /** Retrocede a la tarjeta anterior si existe. */
    fun previousCard() {
        val currentList = _uiState.value.flashcards ?: return
        val currentIndex = _uiState.value.questionIndex
        if (currentIndex > 0) {
            val prevIndex = currentIndex - 1
            _uiState.value = _uiState.value.copy(
                currentFlashcard = currentList[prevIndex],
                questionIndex = prevIndex
            )
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}