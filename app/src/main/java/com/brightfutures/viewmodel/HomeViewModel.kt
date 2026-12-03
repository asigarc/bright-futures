package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.HomeUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de la pantalla de inicio (Home Screen).
 * Su principal función es cargar y mostrar los datos del usuario logueado.
 *
 * @property repository Repositorio de Usuarios ([UserRepositoy]) para el acceso a datos.
 */
class HomeViewModel(
    private val repository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(HomeUiState())
    val uiState: State<HomeUiState> = _uiState

    /**
     * Carga el nombre de usuario y los puntos específicos de la clase del usuario logueado.
     *
     * @param username El nombre de usuario.
     * @param classCode El código de clase actual del usuario.
     */
    fun loadUserData(username: String, classCode: String) {
        _uiState.value = _uiState.value.copy(isLoading = true)

        viewModelScope.launch {
            val user = repository.getUserByUsername(username)

            if (user != null) {
                val puntos = user.puntosPorClase[classCode] ?: 0

                _uiState.value = _uiState.value.copy(
                    username = user.nombre,
                    points = puntos,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Usuario no encontrado",
                    isLoading = false
                )
            }
        }
    }
}