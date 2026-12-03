package com.brightfutures.viewmodel.UIState

import com.brightfutures.model.Vocabulario

/**
 * Estado de la UI para la pantalla de añadir/editar entradas de Vocabulario.
 * También gestiona la lista completa y los filtros por tema para la vista de listado.
 *
 * @property classCode Código de la clase.
 * @property palabraIngles Palabra en el idioma inglés.
 * @property palabraEspanol Palabra en el idioma español.
 * @property tema El tema o categoría al que pertenece el vocabulario.
 * @property vocabs Lista completa de entradas de vocabulario (filtrada según [selectedTemaFilter]).
 * @property uniqueTemas Lista de temas únicos extraídos de [vocabs] para el filtro dropdown.
 * @property selectedTemaFilter El tema actualmente seleccionado para filtrar ("Todos" por defecto).
 * @property message Mensaje transitorio para la UI.
 * @property isLoading Indica si hay una operación en curso.
 */
data class AñadirEditarVocabularioUiState(
    val classCode: String = "",
    val palabraIngles: String = "",
    val palabraEspanol: String = "",
    val tema: String = "",
    val vocabs: List<Vocabulario> = emptyList(),
    val uniqueTemas: List<String> = emptyList(),
    val selectedTemaFilter: String = "Todos",
    val message: String? = null,
    val isLoading: Boolean = false
)