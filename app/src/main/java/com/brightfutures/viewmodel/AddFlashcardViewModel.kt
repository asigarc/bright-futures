package com.brightfutures.viewmodel

import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Flashcard
import com.brightfutures.repository.FlashcardRepository
import com.brightfutures.viewmodel.UIState.AñadirEditarFlashcardUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de negocio para añadir, editar y listar Flashcards
 * para el profesor. Maneja la subida de imágenes a Firebase Storage.
 *
 * @property repository Repositorio para interactuar con la colección 'flashcard' y Firebase Storage.
 */
class AddFlashcardViewModel(
    private val repository: FlashcardRepository = FlashcardRepository()
) : ViewModel() {

    private val _uiState = mutableStateOf(AñadirEditarFlashcardUiState())
    val uiState: State<AñadirEditarFlashcardUiState> = _uiState

    private var selectedImageUri: Uri? = null

    fun setLessonId(id: String) {
        _uiState.value = _uiState.value.copy(lessonId = id)
    }

    fun onVisibilityChange(value: Boolean) {
        _uiState.value = _uiState.value.copy(isVisible = value)
    }

    fun onFlashcardChange(value: String) {
        _uiState.value = _uiState.value.copy(flashcard = value)
    }

    fun onNativeChange(value: String) {
        _uiState.value = _uiState.value.copy(native = value)
    }

    /**
     * Captura la URI local de una imagen seleccionada de la galería.
     */
    fun onImageSelected(uri: Uri?) {
        selectedImageUri = uri
        _uiState.value = _uiState.value.copy(imageUrl = uri.toString())
    }

    /**
     * Maneja el cambio de URL de imagen, realizando una limpieza si es una URL de Google Images.
     */
    fun onImageUrlChange(value: String) {
        var cleanUrl = value
        if (value.contains("google.com/imgres") || value.contains("google.es/imgres")) {
            try {
                val uri = Uri.parse(value)
                val imgUrl = uri.getQueryParameter("imgurl")
                if (!imgUrl.isNullOrEmpty()) cleanUrl = imgUrl
            } catch (e: Exception) { e.printStackTrace() }
        }
        _uiState.value = _uiState.value.copy(imageUrl = cleanUrl)
    }

    /**
     * Establece los valores iniciales del formulario para la edición de una Flashcard.
     * @param flashcard El objeto [Flashcard] a editar.
     */
    fun setInitialValues(flashcard: Flashcard) {
        _uiState.value = _uiState.value.copy(
            native = flashcard.native,
            flashcard = flashcard.flashcard,
            imageUrl = flashcard.imageUrl,
            classCode = flashcard.classcode,
            lessonId = flashcard.lessonId,
            isVisible = flashcard.isVisible
        )
    }

    /**
     * Carga todas las Flashcards (visibles e invisibles) asociadas a una clase.
     * Utilizado para la vista de gestión del profesor.
     * @param classCode El código de la clase.
     */
    fun loadFlashcardByClassCode(classCode: String) {
        _uiState.value = _uiState.value.copy(classCode = classCode, isLoading = true)
        viewModelScope.launch {
            try {
                val result = repository.getAllFlashcardsByClassCode(classCode)

                _uiState.value = _uiState.value.copy(
                    flashcards = result,
                    message = null,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Error: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /**
     * Guarda una nueva Flashcard. Si existe una URI local ([selectedImageUri]),
     * sube la imagen a Storage antes de guardar la URL en Firestore.
     */
    fun saveFlash() {
        val currentState = _uiState.value
        if (currentState.flashcard.isBlank() || currentState.native.isBlank()) {
            _uiState.value = currentState.copy(message = "Rellena los textos")
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, message = "Guardando...")
            try {
                var finalImageUrl = currentState.imageUrl

                if (selectedImageUri != null) {
                    finalImageUrl = repository.uploadImage(selectedImageUri!!)
                }

                val flashcard = Flashcard(
                    classcode = currentState.classCode,
                    lessonId = currentState.lessonId,
                    native = currentState.native,
                    flashcard = currentState.flashcard,
                    imageUrl = finalImageUrl,
                    isVisible = currentState.isVisible
                )
                repository.addFlashcard(flashcard)
                selectedImageUri = null
                _uiState.value = _uiState.value.copy(
                    flashcard = "", native = "", imageUrl = "",
                    message = "Flashcard guardada correctamente",
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error: ${e.message}", isLoading = false)
            }
        }
    }

    /**
     * Cambia la visibilidad de TODAS las Flashcards dentro de una lección/carpeta.
     * Recarga la lista tras la actualización.
     * @param lessonId La ID de la lección a modificar.
     * @param isVisible El nuevo estado de visibilidad (true/false).
     */
    fun toggleLessonVisibility(lessonId: String, isVisible: Boolean) {
        viewModelScope.launch {
            try {
                val cards = repository.getAllFlashcardsByLessonId(lessonId)
                cards.forEach { card ->
                    if (card.isVisible != isVisible) {
                        repository.updateFlashcard(card.id, card.copy(isVisible = isVisible))
                    }
                }

                loadFlashcardByClassCode(_uiState.value.classCode)

                _uiState.value = _uiState.value.copy(
                    message = if (isVisible) "Lección '$lessonId' visible" else "Lección '$lessonId' oculta"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error visibilidad: ${e.message}")
            }
        }
    }

    /**
     * Actualiza una Flashcard existente. Si hay una nueva URI local, sube la imagen.
     * @param id El ID del documento a actualizar.
     */
    fun updateFlashcard(id: String) {
        val currentState = _uiState.value
        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, message = "Actualizando...")
            try {
                var finalImageUrl = currentState.imageUrl
                if (selectedImageUri != null) {
                    finalImageUrl = repository.uploadImage(selectedImageUri!!)
                }

                val flashcard = Flashcard(
                    native = currentState.native,
                    flashcard = currentState.flashcard,
                    imageUrl = finalImageUrl,
                    isVisible = currentState.isVisible,
                    lessonId = currentState.lessonId
                )
                repository.updateFlashcard(id, flashcard)
                _uiState.value = currentState.copy(message = "Actualizado correctamente", isLoading = false)
            } catch (e: Exception) {
                _uiState.value = currentState.copy(message = "Error: ${e.message}", isLoading = false)
            }
        }
    }

    /**
     * Carga TODAS las cartas de una lección específica (Visibles y Ocultas).
     * @param lessonId El ID de la lección.
     */
    fun loadFlashcardsByLessonId(lessonId: String) {
        _uiState.value = _uiState.value.copy(lessonId = lessonId, isLoading = true)
        viewModelScope.launch {
            try {
                val result = repository.getAllFlashcardsByLessonId(lessonId)
                _uiState.value = _uiState.value.copy(flashcards = result, message = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Elimina una Flashcard por su ID y recarga la lista.
     * @param id El ID del documento a eliminar.
     */
    fun deleteFlashcard(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteFlashcard(id)
                _uiState.value = _uiState.value.copy(message = "Eliminada correctamente")
                loadFlashcardByClassCode(_uiState.value.classCode)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al eliminar: ${e.message}")
            }
        }
    }

    /**
     * Carga una Flashcard por su ID para su edición.
     * @param id El ID del documento a cargar.
     */
    fun loadFlashcardById(id: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val item = repository.getFlashcardById(id)
                item?.let { setInitialValues(it) }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al cargar: ${e.message}")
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
     * Limpia el mensaje transitorio de la UI.
     */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}