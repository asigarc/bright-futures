package com.brightfutures.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brightfutures.repository.UserRepositoy
import com.brightfutures.viewmodel.UIState.RankingUiState
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica de la pantalla de Ranking.
 * Carga la lista de usuarios, los ordena por puntos de clase y calcula el rango del usuario actual.
 *
 * @property userRepository Repositorio de Usuarios ([UserRepositoy]).
 */
class RankingViewModel(
    private val userRepository: UserRepositoy = UserRepositoy()
) : ViewModel() {

    private val _uiState = mutableStateOf(RankingUiState())
    val uiState: State<RankingUiState> = _uiState

    /**
     * Carga el ranking de usuarios para una clase específica.
     * @param classCode El código de la clase.
     * @param currentUsername El nombre del usuario actual.
     */
    fun loadRanking(classCode: String, currentUsername: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // 1. Obtener usuarios ordenados por puntos (DESC)
                val users = userRepository.getUsersByClassCode(classCode)

                println("RankingVM: Buscando a '$currentUsername'")
                users.forEach { println("RankingVM: En lista -> '${it.nombre}'") }
                // -------------\r\n
                // Buscamos en qué índice está el usuario actual
                val myIndex = users.indexOfFirst { it.nombre == currentUsername }

                // Si el índice es -1 (no encontrado), le damos una posición muy alta.
                // Si lo encuentra (ej: índice 0), le sumamos 1 para que sea la posición 1.
                val myRank = if (myIndex != -1) myIndex + 1 else users.size + 1

                _uiState.value = _uiState.value.copy(
                    leaderboard = users,
                    userRank = myRank,
                    isLoading = false
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    message = "Error al cargar ranking: ${e.message}"
                )
            }
        }
    }
}