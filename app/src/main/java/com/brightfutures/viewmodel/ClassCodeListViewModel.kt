package com.brightfutures.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.repository.UserRepositoy
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de gestionar la lista de códigos de clase que pertenecen
 * al profesor logueado y el código de clase seleccionado actualmente.
 *
 * @property repository Repositorio de Usuarios ([UserRepositoy]).
 */
class ClassCodeListViewModel(
    private val repository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    var classCodes = mutableStateListOf<String>()
        private set

    /** El código de clase actualmente seleccionado por el profesor. */
    var selectedCode by mutableStateOf<String?>(null)
        private set

    /**
     * Carga los códigos de clase creados por el profesor logueado.
     * Si no hay ninguno seleccionado, selecciona el primero.
     * @param username El nombre de usuario del profesor actual.
     */
    fun loadClassCodes(username: String) {
        viewModelScope.launch {
            try {
                val codesFromDb = repository.getClassCodesByOwner(username)

                classCodes.clear()
                classCodes.addAll(codesFromDb)

                if (selectedCode == null && classCodes.isNotEmpty()) {
                    selectedCode = classCodes.first()
                }
            } catch (e: Exception) {
            }
        }
    }

    /**
     * Establece el código de clase seleccionado.
     * @param code El código de clase seleccionado en el dropdown.
     */
    fun selectCode(code: String) {
        selectedCode = code
    }
}