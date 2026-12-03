package com.brightfutures.ui.screens.opcionesprofesora

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brightfutures.viewmodel.LeccionViewModel

/**
 * Pantalla de listado y gestión de Lecciones (Carpetas) para un tipo de juego específico.
 * Permite al profesor crear nuevas lecciones, eliminarlas y navegar a la gestión de su contenido.
 *
 * @param classCode Código de la clase a la que pertenecen las lecciones.
 * @param tipoJuego Tipo de contenido gestionado (ej: "FLASHCARD", "QUIZ").
 * @param onLeccionClick Callback que se ejecuta al seleccionar una lección, devolviendo su ID.
 * @param onBackClick Callback para volver a la pantalla anterior (Opciones de Profesora).
 */
@Composable
fun ListLeccionesScreen(
    classCode: String,
    tipoJuego: String,
    onLeccionClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val viewModel: LeccionViewModel = viewModel()
    val uiState = viewModel.uiState.value
    var showDialog by remember { mutableStateOf(false) }
    var newLeccionTitle by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadLecciones(classCode, tipoJuego)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Lección", tint = Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text("Lecciones de $tipoJuego ($classCode)", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.lecciones) { leccion ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onLeccionClick(leccion.id) },
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Folder, contentDescription = null, tint = Color(0xFFFFC107))
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(leccion.titulo, style = MaterialTheme.typography.titleMedium)
                                }
                                IconButton(onClick = { viewModel.deleteLeccion(leccion.id, classCode, tipoJuego) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Borrar", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Nueva Carpeta/Lección") },
            text = { OutlinedTextField(value = newLeccionTitle, onValueChange = { newLeccionTitle = it }, label = { Text("Nombre de la lección") }) },
            confirmButton = {
                Button(onClick = {
                    if (newLeccionTitle.isNotBlank()) {
                        viewModel.addLeccion(newLeccionTitle, classCode, tipoJuego)
                        newLeccionTitle = ""
                        showDialog = false
                    }
                }) { Text("Crear") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancelar") } }
        )
    }
}