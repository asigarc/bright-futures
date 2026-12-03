package com.brightfutures.ui.screens.opcionesprofesora

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.model.FraseCompletar
import com.brightfutures.viewmodel.UIState.AddFraseCompletarUiState

/**
 * Pantalla de listado y gestión de ejercicios de Frases (Completar Espacios) para el profesor.
 *
 * @param uiState Estado de la UI ([AddFraseCompletarUiState]) con la lista de ejercicios y mensajes.
 * @param onLoad Callback para cargar los ejercicios.
 * @param onEdit Callback para ir a la pantalla de edición.
 * @param onDelete Callback para eliminar un ejercicio por su ID.
 * @param onBack Callback para volver a la pantalla anterior.
 * @param onToggleLessonVisibility Callback para cambiar la visibilidad de toda una lección/carpeta.
 */
@Composable
fun ListFraseCompletarScreen(
    uiState: AddFraseCompletarUiState,
    onLoad: () -> Unit,
    onEdit: (FraseCompletar) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
    onToggleLessonVisibility: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var selectedLesson by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = selectedLesson != null) { selectedLesson = null }

    LaunchedEffect(Unit) { onLoad() }
    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }

    val grouped = remember(uiState.lista) {
        uiState.lista.groupBy { if (it.lessonId.isBlank()) "Sin Lección" else it.lessonId }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        if (selectedLesson == null) {
            Text("Frases (Escribir)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedLesson = null }) { Icon(Icons.Default.ArrowBack, "Volver") }
                Text(selectedLesson ?: "", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            if (selectedLesson == null) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(grouped.keys.toList().sorted()) { lesson ->
                        val items = grouped[lesson] ?: emptyList()
                        val isVisible = items.any { it.isVisible }

                        Card(Modifier.fillMaxWidth().clickable { selectedLesson = lesson }, elevation = CardDefaults.cardElevation(4.dp)) {
                            Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Folder, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                    Spacer(Modifier.width(16.dp))
                                    Column {
                                        Text(lesson, fontWeight = FontWeight.Bold)
                                        Text("${items.size} frases", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                IconButton(onClick = { onToggleLessonVisibility(lesson, !isVisible) }) {
                                    Icon(if (isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = if (isVisible) MaterialTheme.colorScheme.primary else Color.Gray)
                                }
                            }
                        }
                    }
                }
            } else {
                val items = grouped[selectedLesson] ?: emptyList()
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items) { item ->
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.question, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("R: ${item.correctAnswer}", style = MaterialTheme.typography.bodyMedium)
                                    if (!item.isVisible) Text("(Oculto)", color = Color.Red, fontSize = 10.sp)
                                }
                                Row {
                                    IconButton(onClick = { onEdit(item) }) { Icon(Icons.Default.Edit, null) }
                                    IconButton(onClick = { onDelete(item.id) }) { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedLesson == null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
        }
    }
}