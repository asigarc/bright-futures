package com.brightfutures.ui.screens.opcionesprofesora

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.brightfutures.viewmodel.UIState.AñadirEditarFlashcardUiState

/**
 * Pantalla para añadir o editar una Flashcard (Tarjeta de vocabulario).
 * Permite definir el vocabulario en ambos idiomas, la URL de una imagen, la lección
 * y el estado de visibilidad individual.
 *
 * @param uiState Estado actual de la UI con los datos del formulario y mensajes.
 * @param onFlashChange Callback al cambiar la palabra en el idioma destino (ej. Español/Detrás).
 * @param onNativeChange Callback al cambiar la palabra nativa (ej. Inglés/Frente).
 * @param onImageUrlChange Callback al cambiar la URL de la imagen.
 * @param onSaveClick Callback para guardar o actualizar la Flashcard.
 * @param onMessageShown Callback que se ejecuta tras mostrar un mensaje (Toast).
 * @param onBackClick Callback para volver a la pantalla anterior.
 * @param onVisibilityChange Callback para cambiar el estado de visibilidad.
 * @param onLessonIdChange Callback al cambiar el nombre de la lección/tema.
 * @param id ID de la Flashcard, `null` si es nueva.
 */
@Composable
fun AddFlashcardScreen(
    uiState: AñadirEditarFlashcardUiState,
    onFlashChange: (String) -> Unit,
    onNativeChange: (String) -> Unit,
    onImageUrlChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onMessageShown: () -> Unit,
    onBackClick: () -> Unit,
    onVisibilityChange: (Boolean) -> Unit,
    onLessonIdChange: (String) -> Unit = {},
    id: String?
) {
    val context = LocalContext.current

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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(if (id == null) "Nueva Flashcard" else "Editar Flashcard", style = MaterialTheme.typography.headlineSmall)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.lessonId,
                onValueChange = onLessonIdChange,
                label = { Text("Nombre de la Lección (Ej. Animales)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.native,
                onValueChange = onNativeChange,
                label = { Text("Palabra en Español (Frente)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.flashcard,
                onValueChange = onFlashChange,
                label = { Text("Palabra traducida (Detrás)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.imageUrl,
                onValueChange = onImageUrlChange,
                label = { Text("URL Imagen (Opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.imageUrl.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.size(100.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    AsyncImage(
                        model = uiState.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Visible individualmente")
                Switch(checked = uiState.isVisible, onCheckedChange = onVisibilityChange)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onSaveClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                Text(if (uiState.isLoading) "Guardando..." else "GUARDAR")
            }

            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onBackClick) { Text("Cancelar") }
        }
    }
}