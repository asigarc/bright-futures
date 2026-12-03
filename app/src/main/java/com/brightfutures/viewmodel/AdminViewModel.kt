package com.brightfutures.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.model.Usuario
import com.brightfutures.repository.UserRepositoy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Estado de la UI para el Panel de Administración.
 *
 * @property pendingRequests Lista de profesores con cuentas pendientes de aprobación.
 * @property activeProfessors Lista de profesores activos y aprobados.
 * @property isLoading Indicador de carga.
 * @property message Mensaje transitorio (ej: "Profesor aprobado con éxito").
 */
data class AdminUiState(
    val pendingRequests: List<Usuario> = emptyList(),
    val activeProfessors: List<Usuario> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null
)

/**
 * ViewModel encargado de la lógica del Panel de Administración.
 * Se utiliza para aprobar, rechazar y gestionar las cuentas de profesor.
 *
 * @property repository Repositorio de Usuarios ([UserRepositoy]) para el acceso a datos.
 */
class AdminViewModel(
    private val repository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    var uiState = mutableStateOf(AdminUiState())
        private set

    init {
        loadData()
    }

    /** Carga la lista de profesores pendientes y activos. */
    fun loadData() {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true)
            try {
                val pending = repository.getPendingProfessors()
                val active = repository.getActiveProfessors()
                uiState.value = uiState.value.copy(
                    pendingRequests = pending,
                    activeProfessors = active,
                    isLoading = false
                )
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(isLoading = false, message = "Error: ${e.message}")
            }
        }
    }

    /**
     * Aprueba la cuenta de un profesor, moviéndola de pendientes a activos.
     * @param user El objeto [Usuario] a aprobar.
     */
    fun approveProfessor(user: Usuario) {
        viewModelScope.launch {
            try {
                repository.approveUser(user.id)
                val currentPending = uiState.value.pendingRequests.filter { it.id != user.id }
                val currentActive = uiState.value.activeProfessors + user.copy(isApproved = true)

                uiState.value = uiState.value.copy(
                    pendingRequests = currentPending,
                    activeProfessors = currentActive,
                    message = "${user.nombre} aprobado."
                )
                delay(1000)
                loadData()

            } catch (e: Exception) {
                uiState.value = uiState.value.copy(message = "Error al aprobar: ${e.message}")
            }
        }
    }

    /**
     * Elimina permanentemente la cuenta de un profesor (aprobado o pendiente).
     * @param user El objeto [Usuario] a eliminar.
     */
    fun deleteProfessor(user: Usuario) {
        viewModelScope.launch {
            try {
                repository.deleteUserById(user.id)

                val currentPending = uiState.value.pendingRequests.filter { it.id != user.id }
                val currentActive = uiState.value.activeProfessors.filter { it.id != user.id }

                uiState.value = uiState.value.copy(
                    pendingRequests = currentPending,
                    activeProfessors = currentActive,
                    message = "${user.nombre} eliminado."
                )
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(message = "Error al borrar: ${e.message}")
            }
        }
    }

    /** Limpia el mensaje transitorio. */
    fun clearMessage() { uiState.value = uiState.value.copy(message = null) }
}