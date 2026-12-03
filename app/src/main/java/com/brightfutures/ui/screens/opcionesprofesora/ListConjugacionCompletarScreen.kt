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
import com.brightfutures.model.ConjugacionCompletar
import com.brightfutures.viewmodel.UIState.AddConjugacionCompletarUiState

/**
 * Pantalla de listado y gestión de ejercicios de Conjugación (Completar Espacios) para el profesor.
 *
 * @param uiState Estado de la UI ([AddConjugacionCompletarUiState]) con la lista de ejercicios y mensajes.
 * @param onLoad Callback para cargar los ejercicios.
 * @param onEdit Callback para ir a la pantalla de edición.
 * @param onDelete Callback para eliminar un ejercicio por su ID.
 * @param onBack Callback para volver a la pantalla anterior.
 * @param onToggleLessonVisibility Callback para cambiar la visibilidad de toda una lección/carpeta.
 */
@Composable
fun ListConjugacionCompletarScreen(
    uiState: AddConjugacionCompletarUiState,
    onLoad: () -> Unit,
    onEdit: (ConjugacionCompletar) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
    onToggleLessonVisibility: (String, Boolean) -> Unit
) {
    val context = LocalContext.current

    var selectedLesson by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = selectedLesson != null) {
        selectedLesson = null
    }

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
            Text("Conjugación (Escribir)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Selecciona una lección", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedLesson = null }) {
                    Icon(Icons.Default.ArrowBack, "Volver")
                }
                Text(selectedLesson ?: "", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            if (selectedLesson == null) {
                if (grouped.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay contenido.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(grouped.keys.toList().sorted()) { lessonName ->
                            val items = grouped[lessonName] ?: emptyList()
                            val isVisible = items.any { it.isVisible }

                            ConjugacionFolderCard(
                                name = lessonName,
                                count = items.size,
                                isVisible = isVisible,
                                onClick = { selectedLesson = lessonName },
                                onVisibilityToggle = { onToggleLessonVisibility(lessonName, !isVisible) }
                            )
                        }
                    }
                }
            } else {
                val itemsInLesson = grouped[selectedLesson] ?: emptyList()

                if (itemsInLesson.isEmpty()) {
                    Text("Carpeta vacía")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(itemsInLesson) { item ->
                            ConjugacionItemCard(
                                item = item,
                                onEdit = { onEdit(item) },
                                onDelete = { onDelete(item.id) }
                            )
                        }
                    }
                }
            }
        }
        if (selectedLesson == null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}


/**
 * Tarjeta que representa una carpeta (Lección) para el modo de Conjugación (Escribir).
 */
@Composable
fun ConjugacionFolderCard(
    name: String,
    count: Int,
    isVisible: Boolean,
    onClick: () -> Unit,
    onVisibilityToggle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("$count ejercicios", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            IconButton(onClick = onVisibilityToggle) {
                Icon(
                    imageVector = if (isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = "Visibilidad",
                    tint = if (isVisible) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }
        }
    }
}

/**
 * Tarjeta que representa un ítem individual ([ConjugacionCompletar]) dentro de una lección.
 */
@Composable
fun ConjugacionItemCard(
    item: ConjugacionCompletar,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.question, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("R: ${item.correctAnswer}", style = MaterialTheme.typography.bodyMedium)
                if (!item.isVisible) {
                    Text("(Oculto)", color = Color.Red, fontSize = 12.sp)
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, "Editar", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Borrar", tint = Color.Red, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}