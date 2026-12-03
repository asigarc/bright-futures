package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Vocabulario
import com.brightfutures.repository.VocabRepository
import com.brightfutures.viewmodel.UIState.AñadirEditarVocabularioUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de negocio para añadir, editar, listar y filtrar
 * el vocabulario ([Vocabulario]) para el profesor.
 *
 * @property repository Repositorio para interactuar con la colección 'vocabulario'.
 */
class AddVocabViewModel(
    private val repository: VocabRepository = VocabRepository()
) : ViewModel() {

    private val _uiState = mutableStateOf(AñadirEditarVocabularioUiState())
    val uiState: State<AñadirEditarVocabularioUiState> = _uiState

    fun onPalabraInglesChange(value: String) {
        _uiState.value = _uiState.value.copy(palabraIngles = value)
    }

    fun onPalabraEspanolChange(value: String) {
        _uiState.value = _uiState.value.copy(palabraEspanol = value)
    }

    fun onTemaChange(value: String) {
        _uiState.value = _uiState.value.copy(tema = value)
    }

    /**
     * Establece los valores iniciales del formulario para la edición.
     * @param vocab El objeto [Vocabulario] a editar.
     */
    fun setInitialValues(vocab: Vocabulario) {
        _uiState.value = _uiState.value.copy(
            palabraIngles = vocab.ingles,
            palabraEspanol = vocab.espanol,
            tema = vocab.tema
        )
    }

    /** Guarda una nueva entrada de Vocabulario. */
    fun saveVocab() {
        val currentState = _uiState.value
        if (currentState.palabraIngles.isBlank() || currentState.palabraEspanol.isBlank() || currentState.tema.isBlank()) {
            _uiState.value = currentState.copy(message = "Todos los campos son obligatorios")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(isLoading = true)
                val vocab = Vocabulario(
                    classcode = currentState.classCode,
                    ingles = currentState.palabraIngles,
                    espanol = currentState.palabraEspanol,
                    tema = currentState.tema
                )
                repository.addVocab(vocab)

                reloadUniqueTemas(currentState.classCode)

                _uiState.value = _uiState.value.copy(
                    palabraIngles = "",
                    palabraEspanol = "",
                    tema = "",
                    message = "Vocabulario guardado correctamente",
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al guardar: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Actualiza una entrada de Vocabulario existente.
     * @param id ID del documento a actualizar.
     */
    fun updateVocab(id: String) {
        val currentState = _uiState.value
        if (currentState.palabraIngles.isBlank() || currentState.palabraEspanol.isBlank() || currentState.tema.isBlank()) {
            _uiState.value = currentState.copy(message = "Todos los campos son obligatorios")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(isLoading = true)
                val vocab = Vocabulario(
                    ingles = currentState.palabraIngles,
                    espanol = currentState.palabraEspanol,
                    tema = currentState.tema
                )
                repository.updateVocab(id, vocab)

                reloadUniqueTemas(currentState.classCode)

                _uiState.value = AñadirEditarVocabularioUiState(message = "Vocabulario actualizado correctamente")
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al actualizar: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /** Carga todo el vocabulario (solo para uso de administrador o pruebas). */
    fun loadVocabs() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val result = repository.getAllVocabs()
                _uiState.value = _uiState.value.copy(vocabs = result)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al cargar vocabularios: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * Elimina una entrada de Vocabulario y fuerza la recarga de temas.
     * @param id ID del documento a eliminar.
     */
    fun deleteVocab(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteVocab(id)

                reloadUniqueTemas(uiState.value.classCode)

                _uiState.value = _uiState.value.copy(message = "Vocabulario eliminado correctamente")
                loadVocabsByClassCode(uiState.value.classCode)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al eliminar: ${e.message}")
            }
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    /**
     * Carga una entrada de Vocabulario por su ID para la edición.
     * @param id ID del documento a cargar.
     */
    suspend fun loadVocabById(id: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val vocab = repository.getVocabById(id)
                vocab?.let { setInitialValues(it) }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al cargar vocabulario: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /** Establece el código de clase actual. */
    fun setClassCode(code: String) {
        _uiState.value = _uiState.value.copy(classCode = code)
    }

    /**
     * Recarga la lista de temas únicos para el filtro.
     * @param classCode Código de la clase.
     */
    private suspend fun reloadUniqueTemas(classCode: String) {
        val uniqueTemas = repository.getUniqueTemasByClassCode(classCode)
        _uiState.value = _uiState.value.copy(uniqueTemas = uniqueTemas)
    }

    /**
     * Maneja el cambio de filtro de tema y recarga el vocabulario correspondiente.
     * @param tema Tema seleccionado ("Todos" o un nombre de tema).
     */
    fun onSelectedTemaFilterChange(tema: String) {
        _uiState.value = _uiState.value.copy(selectedTemaFilter = tema)
        loadVocabsByClassCode(
            classCode = uiState.value.classCode,
            filterTema = if (tema == "Todos") null else tema
        )
    }

    /**
     * Carga el vocabulario asociado a una clase, con filtro opcional por tema.
     * También garantiza que los temas únicos estén cargados si es necesario.
     *
     * @param classCode Código de la clase.
     * @param filterTema Tema opcional para filtrar.
     */
    fun loadVocabsByClassCode(classCode: String, filterTema: String? = null) {

        _uiState.value = _uiState.value.copy(classCode = classCode, isLoading = true)

        viewModelScope.launch {
            try {
                if (_uiState.value.uniqueTemas.isEmpty()) {
                    reloadUniqueTemas(classCode)
                }

                val vocabs = if (filterTema == null || filterTema == "Todos") {
                    repository.getVocabByClassCode(classCode)
                } else {
                    repository.getVocabByClassCodeAndTema(classCode, filterTema)
                }

                _uiState.value = _uiState.value.copy(
                    vocabs = vocabs,
                    isLoading = false,
                    message = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    message = "Error al cargar vocabulario: ${e.message}"
                )
            }
        }
    }
}