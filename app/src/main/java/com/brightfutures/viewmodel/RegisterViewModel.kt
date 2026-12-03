package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Usuario
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.UsuarioUiState
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * ViewModel encargado del proceso de registro de nuevos alumnos (rol "alumno").
 *
 * @property repository Repositorio de Usuarios ([UserRepositoy]).
 */
class RegisterViewModel(
    private val repository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(UsuarioUiState())
    val uiState: State<UsuarioUiState> = _uiState

    fun onNombreChange(value: String) {
        _uiState.value = _uiState.value.copy(nombre = value)
    }

    fun onContraseñaChange(value: String){
        _uiState.value = _uiState.value.copy(contraseña = value)
    }

    /** Establece los valores iniciales del formulario para edición (si fuera necesario). */
    fun setInitialValues(usuario: Usuario) {
        _uiState.value = _uiState.value.copy(
            nombre = usuario.nombre,
            contraseña = usuario.contraseña
        )
    }

    /**
     * Guarda el nuevo usuario en la base de datos con el rol "alumno".
     * Realiza validación de campos vacíos y longitud de contraseña.
     */
    fun saveUsuario(){
        val currentState = _uiState.value
        if(currentState.nombre.isBlank() || currentState.contraseña.isBlank()){
            _uiState.value = currentState.copy(message = "Todos los campos son obligatorios")
            return
        }

        if(currentState.contraseña.length < 8){
            _uiState.value = currentState.copy(message = "La contraseña debe tener al menos 8 caracteres")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(isLoading = true)

                if (repository.userExists(currentState.nombre)) {
                    _uiState.value = currentState.copy(message = "El usuario ya existe")
                    return@launch
                }

                // Creamos el usuario con rol "alumno"
                val usuario = Usuario(
                    id = UUID.randomUUID().toString(),
                    nombre = currentState.nombre,
                    contraseña = currentState.contraseña,
                    puntos = currentState.puntos,
                    rol = "alumno" // <-- aquí asignamos el rol
                )

                repository.addUser(usuario)
                _uiState.value = UsuarioUiState(message = "Usuario guardado correctamente")
            }
            catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error al guardar: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}