package com.brightfutures.ui.screens.opcionesprofesora

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.brightfutures.viewmodel.UIState.AddConjugacionCompletarUiState

/**
 * Pantalla para añadir o editar un ejercicio de Conjugación (Completar Espacios).
 *
 * @param uiState Estado actual de la UI con los datos del formulario.
 * @param onQuestionChange Callback al cambiar el enunciado de la pregunta.
 * @param onAnswerChange Callback al cambiar la respuesta correcta.
 * @param onLessonIdChange Callback al cambiar la lección/tema.
 * @param onSave Callback para guardar o actualizar el ejercicio.
 * @param onBack Callback para volver.
 * @param onVisibilityChange Callback para cambiar el estado de visibilidad.
 * @param id ID del ejercicio, `null` si es nuevo.
 */
@Composable
fun AddConjugacionCompletarScreen(
    uiState: AddConjugacionCompletarUiState,
    onQuestionChange: (String) -> Unit,
    onAnswerChange: (String) -> Unit,
    onLessonIdChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onVisibilityChange: (Boolean) -> Unit,
    id: String?
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Añadir Conjugación (Modo Escribir)", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.lessonId, onValueChange = onLessonIdChange,
            label = { Text("Lección") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.question, onValueChange = onQuestionChange,
            label = { Text("Pregunta (ej. Yo ___ (ir))") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.correctAnswer, onValueChange = onAnswerChange,
            label = { Text("Respuesta correcta (ej. voy)") }, modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Visible individualmente")
            Switch(checked = uiState.isVisible, onCheckedChange = onVisibilityChange)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text(if (id == null) "Guardar" else "Actualizar")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
    }
}