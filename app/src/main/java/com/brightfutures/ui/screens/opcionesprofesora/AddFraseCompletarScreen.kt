package com.brightfutures.ui.screens.opcionesprofesora

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.brightfutures.viewmodel.UIState.AddFraseCompletarUiState

/**
 * Pantalla para añadir o editar un ejercicio de Frase (Completar Espacios).
 *
 * @param uiState Estado actual de la UI con los datos del formulario.
 * @param onQuestionChange Callback al cambiar el enunciado de la pregunta.
 * @param onAnswerChange Callback al cambiar la respuesta correcta.
 * @param onLessonIdChange Callback al cambiar la lección/tema.
 * @param onVisibilityChange Callback para cambiar el estado de visibilidad.
 * @param onSave Callback para guardar o actualizar el ejercicio.
 * @param onBack Callback para volver.
 * @param id ID del ejercicio, `null` si es nuevo.
 */
@Composable
fun AddFraseCompletarScreen(
    uiState: AddFraseCompletarUiState,
    onQuestionChange: (String) -> Unit,
    onAnswerChange: (String) -> Unit,
    onLessonIdChange: (String) -> Unit,
    onVisibilityChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    id: String?
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (id == null) "Nueva Frase (Escribir)" else "Editar Frase",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = uiState.lessonId, onValueChange = onLessonIdChange,
                label = { Text("Nombre de la Lección") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.question, onValueChange = onQuestionChange,
                label = { Text("Frase (ej. She ___ (to be) happy)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.correctAnswer, onValueChange = onAnswerChange,
                label = { Text("Respuesta (ej. is)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Visible")
                Switch(checked = uiState.isVisible, onCheckedChange = onVisibilityChange)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                else Text(if (id == null) "Guardar" else "Actualizar")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
        }
    }
}