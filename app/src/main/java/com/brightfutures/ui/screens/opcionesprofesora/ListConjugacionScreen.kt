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
import com.brightfutures.model.Conjugacion
import com.brightfutures.viewmodel.UIState.AñadirEditarConjugacionUiState

/**
 * Pantalla de listado y gestión de ejercicios de Conjugación (Opción Múltiple) para el profesor.
 * Permite la navegación por carpetas de lecciones y la edición/eliminación de ítems.
 *
 * @param uiState Estado de la UI ([AñadirEditarConjugacionUiState]) con la lista de Conjugaciones y mensajes.
 * @param onLoadConjugaciones Callback para cargar los ejercicios.
 * @param onEditClick Callback para ir a la pantalla de edición.
 * @param onDeleteClick Callback para eliminar un ejercicio por su ID.
 * @param onMessageShown Callback que se ejecuta tras mostrar un mensaje.
 * @param onBackClick Callback para volver a la pantalla anterior.
 * @param onToggleLessonVisibility Callback para cambiar la visibilidad de toda una lección/carpeta.
 */
@Composable
fun ListConjugacionScreen(
    uiState: AñadirEditarConjugacionUiState,
    onLoadConjugaciones: () -> Unit,
    onEditClick: (Conjugacion) -> Unit,
    onDeleteClick: (String) -> Unit,
    onMessageShown: () -> Unit,
    onBackClick: () -> Unit,
    onToggleLessonVisibility: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var selectedLesson by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = selectedLesson != null) { selectedLesson = null }

    LaunchedEffect(Unit) { onLoadConjugaciones() }
    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onMessageShown()
        }
    }

    val grouped = remember(uiState.conjugaciones) {
        uiState.conjugaciones.groupBy { if (it.lessonId.isBlank()) "Sin Lección" else it.lessonId }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        if (selectedLesson == null) {
            Text("Lecciones Conjugación", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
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

                        FolderCard(
                            name = lesson,
                            count = items.size,
                            isVisible = isVisible,
                            onClick = { selectedLesson = lesson },
                            onToggle = { onToggleLessonVisibility(lesson, !isVisible) }
                        )
                    }
                }
            } else {
                val items = grouped[selectedLesson] ?: emptyList()
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items) { item ->
                        ItemCard(
                            title = item.question,
                            subtitle = "R: ${item.correctAnswer}",
                            isVisible = item.isVisible,
                            onEdit = { onEditClick(item) },
                            onDelete = { onDeleteClick(item.id) }
                        )
                    }
                }
            }
        }

        if (selectedLesson == null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
        }
    }
}

/**
 * Tarjeta que representa una carpeta (Lección) en el listado.
 */
@Composable
fun FolderCard(name: String, count: Int, isVisible: Boolean, onClick: () -> Unit, onToggle: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), elevation = CardDefaults.cardElevation(4.dp)) {
        Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Folder, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(name, fontWeight = FontWeight.Bold)
                    Text("$count preguntas", style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = onToggle) {
                Icon(if (isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = if (isVisible) MaterialTheme.colorScheme.primary else Color.Gray)
            }
        }
    }
}

/**
 * Tarjeta que representa un ítem individual (Pregunta) dentro de una lección.
 */
@Composable
fun ItemCard(title: String, subtitle: String, isVisible: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                if (!isVisible) Text("(Oculta)", color = Color.Red, fontSize = 10.sp)
            }
            Row {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, null, modifier = Modifier.size(20.dp)) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = Color.Red, modifier = Modifier.size(20.dp)) }
            }
        }
    }
}