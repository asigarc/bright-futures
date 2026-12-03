package com.brightfutures.ui.screens.frases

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
import com.brightfutures.model.Flashcard
import com.brightfutures.viewmodel.UIState.AñadirEditarFlashcardUiState

/**
 * Pantalla de listado y gestión de Flashcards para el profesor.
 * Permite la navegación por carpetas de lecciones y la edición/eliminación de tarjetas.
 *
 * @param uiState Estado de la UI ([AñadirEditarFlashcardUiState]) con la lista de Flashcards y mensajes.
 * @param onLoadFlashcards Callback para cargar las Flashcards.
 * @param onEditClick Callback para ir a la pantalla de edición de una [Flashcard].
 * @param onDeleteClick Callback para eliminar una Flashcard por su ID.
 * @param onMessageShown Callback que se ejecuta tras mostrar un mensaje.
 * @param onAddClick Callback para navegar a la pantalla de añadir nueva Flashcard.
 * @param onBackClick Callback para volver a la pantalla anterior (opciones de profesora).
 * @param onToggleLessonVisibility Callback para cambiar la visibilidad de toda una lección/carpeta.
 */
@Composable
fun ListFlashcardScreen(
    uiState: AñadirEditarFlashcardUiState,
    onLoadFlashcards: () -> Unit,
    onEditClick: (Flashcard) -> Unit,
    onDeleteClick: (String) -> Unit,
    onMessageShown: () -> Unit,
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    onToggleLessonVisibility: (String, Boolean) -> Unit
) {
    val context = LocalContext.current

    var selectedLesson by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = selectedLesson != null) {
        selectedLesson = null
    }

    LaunchedEffect(Unit) { onLoadFlashcards() }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onMessageShown()
        }
    }

    val groupedFlashcards = remember(uiState.flashcards) {
        uiState.flashcards.groupBy { if (it.lessonId.isBlank()) "Sin Lección" else it.lessonId }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Añadir")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {

            if (selectedLesson == null) {
                Text("Mis Lecciones", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Selecciona una carpeta para ver el contenido", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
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

                    if (groupedFlashcards.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No hay contenido. Añade una flashcard.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(groupedFlashcards.keys.toList().sorted()) { lessonName ->
                                val cards = groupedFlashcards[lessonName] ?: emptyList()
                                val isLessonVisible = cards.any { it.isVisible }

                                LessonFolderCard(
                                    name = lessonName,
                                    count = cards.size,
                                    isVisible = isLessonVisible,
                                    onClick = { selectedLesson = lessonName },
                                    onVisibilityToggle = { onToggleLessonVisibility(lessonName, !isLessonVisible) }
                                )
                            }
                        }
                    }
                } else {

                    val cardsInLesson = groupedFlashcards[selectedLesson] ?: emptyList()

                    if (cardsInLesson.isEmpty()) {
                        Text("Carpeta vacía", fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(cardsInLesson) { flashcard ->
                                FlashcardItemCard(
                                    flashcard = flashcard,
                                    onEdit = { onEditClick(flashcard) },
                                    onDelete = { onDeleteClick(flashcard.id) }
                                )
                            }
                        }
                    }
                }
            }

            if (selectedLesson == null) {
                Spacer(Modifier.height(16.dp))
                Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Volver al Inicio")
                }
            }
        }
    }
}


/**
 * Tarjeta que representa una carpeta (Lección) en el listado.
 */
@Composable
fun LessonFolderCard(
    name: String,
    count: Int,
    isVisible: Boolean,
    onClick: () -> Unit,
    onVisibilityToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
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
                    Text(text = name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = "$count elementos", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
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
 * Tarjeta que representa una Flashcard individual dentro de una lección.
 */
@Composable
fun FlashcardItemCard(
    flashcard: Flashcard,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(flashcard.native, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(flashcard.flashcard, style = MaterialTheme.typography.bodyMedium)
                if (!flashcard.isVisible) {
                    Text("(Oculta)", color = Color.Red, fontSize = 10.sp)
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