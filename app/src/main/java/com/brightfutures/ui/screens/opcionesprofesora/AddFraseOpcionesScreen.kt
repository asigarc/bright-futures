package com.brightfutures.ui.screens.opcionesprofesora

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.brightfutures.viewmodel.UIState.AddFraseOpcionesUiState
import com.brightfutures.ui.theme.BrightFuturesPurple

/**
 * Pantalla para añadir o editar un ejercicio de Frase (Opción Múltiple).
 * Permite la gestión del enunciado con un hueco ([hueco]), las opciones,
 * la respuesta correcta, la lección y la visibilidad.
 *
 * @param uiState Estado actual de la UI con los datos del formulario.
 * @param onQuestionChange Callback al cambiar la frase con [hueco].
 * @param onOption1Change Callback al cambiar la Opción 1.
 * @param onOption2Change Callback al cambiar la Opción 2.
 * @param onOption3Change Callback al cambiar la Opción 3.
 * @param onOption4Change Callback al cambiar la Opción 4.
 * @param onCorrectAnswerChange Callback al cambiar la respuesta correcta (índice 1-4).
 * @param onLessonIdChange Callback al cambiar el nombre de la lección/tema.
 * @param onSaveClick Callback para guardar o actualizar el ejercicio.
 * @param onMessageShown Callback que se ejecuta tras mostrar un mensaje.
 * @param onBackClick Callback para volver.
 * @param onVisibilityChange Callback para cambiar el estado de visibilidad.
 * @param id ID del ejercicio, `null` si es nuevo.
 */
@Composable
fun AddFraseOpcionesScreen(
    uiState: AddFraseOpcionesUiState,
    onQuestionChange: (String) -> Unit,
    onOption1Change: (String) -> Unit,
    onOption2Change: (String) -> Unit,
    onOption3Change: (String) -> Unit,
    onOption4Change: (String) -> Unit,
    onCorrectAnswerChange: (String) -> Unit,
    onLessonIdChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onMessageShown: () -> Unit,
    onBackClick: () -> Unit,
    onVisibilityChange: (Boolean) -> Unit,
    id: String?
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onMessageShown()
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = uiState.lessonId,
                onValueChange = onLessonIdChange,
                label = { Text("Nombre de la Lección") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Ejemplo: 'Le chat [ ] le poisson'",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = uiState.frase,
                onValueChange = onQuestionChange,
                label = { Text("Frase con [hueco]") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.option1,
                onValueChange = onOption1Change,
                label = { Text("Opción 1") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.option2,
                onValueChange = onOption2Change,
                label = { Text("Opción 2") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.option3,
                onValueChange = onOption3Change,
                label = { Text("Opción 3") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.option4,
                onValueChange = onOption4Change,
                label = { Text("Opción 4") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Visible")
                Switch(checked = uiState.isVisible, onCheckedChange = onVisibilityChange)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Respuesta Correcta:", style = MaterialTheme.typography.bodyMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("1", "2", "3", "4").forEach { optionNum ->
                    FilterChip(
                        selected = uiState.correctAnswer == optionNum,
                        onClick = { onCorrectAnswerChange(optionNum) },
                        label = { Text(optionNum) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrightFuturesPurple,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onSaveClick,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (id == null) "Guardar Frase" else "Actualizar Frase")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }
        }
    }
}