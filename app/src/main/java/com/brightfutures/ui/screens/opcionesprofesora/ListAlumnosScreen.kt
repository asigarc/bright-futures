package com.brightfutures.ui.screens.opcionesprofesora

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.model.Usuario
import com.brightfutures.viewmodel.UIState.ListAlumnosUiState

/**
 * Pantalla de listado y gestión de alumnos de una clase para el profesor.
 * Permite la gestión individual de puntos/monedas, la visualización del historial y el borrado.
 *
 * @param uiState Estado de la UI ([ListAlumnosUiState]) con la lista de alumnos.
 * @param onLoadAlumnos Callback para cargar la lista de alumnos.
 * @param onMessageShown Callback que se ejecuta tras mostrar un mensaje.
 * @param onBackClick Callback para volver a la pantalla anterior.
 * @param onResetPointsClass Callback para reiniciar los puntos de toda la clase.
 * @param onUpdateStudentPoints Callback para actualizar los puntos de un alumno individual.
 * @param onUpdateStudentCoins Callback para actualizar las monedas de un alumno individual.
 * @param onStudentClick Callback de navegación al historial de juegos de un alumno.
 * @param onDeleteStudent Callback para eliminar un alumno por su nombre.
 */
@Composable
fun ListAlumnosScreen(
    uiState: ListAlumnosUiState,
    onLoadAlumnos: () -> Unit,
    onMessageShown: () -> Unit,
    onBackClick: () -> Unit,
    onResetPointsClass: (String) -> Unit,
    onUpdateStudentPoints: (String, Int) -> Unit,
    onUpdateStudentCoins: (String, Int) -> Unit,
    onStudentClick: (String, String) -> Unit,
    onDeleteStudent: (String) -> Unit
) {
    val context = LocalContext.current
    var showResetClassDialog by remember { mutableStateOf(false) }

    var selectedStudent by remember { mutableStateOf<Usuario?>(null) }
    var showManagementDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { onLoadAlumnos() }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onMessageShown()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Clase: ${uiState.classCode}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (uiState.alumnos.isEmpty()) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text("No hay alumnos.") }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.alumnos) { alumno ->
                    AlumnoCard(
                        alumno = alumno,
                        onClick = {
                            selectedStudent = alumno
                            showManagementDialog = true
                        },
                        onDeleteClick = {
                            selectedStudent = alumno
                            showDeleteConfirmDialog = true
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showResetClassDialog = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.Warning, null)
            Spacer(Modifier.width(8.dp))
            Text("Reiniciar Puntos de la Clase")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }

    if (showManagementDialog && selectedStudent != null) {
        val student = uiState.alumnos.find { it.nombre == selectedStudent!!.nombre } ?: selectedStudent!!
        StudentManagementDialog(
            student = student,
            onDismiss = { showManagementDialog = false },
            onUpdatePoints = { pts -> onUpdateStudentPoints(student.nombre, pts) },
            onUpdateCoins = { coins -> onUpdateStudentCoins(student.nombre, coins) },
            onViewHistory = {
                showManagementDialog = false
                onStudentClick(student.id, student.nombre)
            }
        )
    }

    if (showDeleteConfirmDialog && selectedStudent != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Eliminar Alumno") },
            text = { Text("¿Estás seguro de que quieres eliminar a '${selectedStudent!!.nombre}' de la clase? Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteStudent(selectedStudent!!.nombre)
                        showDeleteConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirmDialog = false }) { Text("Cancelar") } }
        )
    }

    if (showResetClassDialog) {
        AlertDialog(
            onDismissRequest = { showResetClassDialog = false },
            title = { Text("Reiniciar Clase") },
            text = { Text("¿Poner a 0 los puntos de TODOS los alumnos?") },
            confirmButton = {
                Button(
                    onClick = { onResetPointsClass(uiState.classCode); showResetClassDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Sí, Reiniciar") }
            },
            dismissButton = { TextButton(onClick = { showResetClassDialog = false }) { Text("Cancelar") } }
        )
    }
}

/**
 * Tarjeta que muestra la información resumida de un alumno en la lista.
 */
@Composable
fun AlumnoCard(
    alumno: Usuario,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(alumno.nombre, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
                    Text(" ${alumno.puntos} pts  ", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.MonetizationOn, null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                    Text(" ${alumno.monedas}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/**
 * Diálogo para la gestión individual de puntos y monedas de un alumno.
 */
@Composable
fun StudentManagementDialog(
    student: Usuario,
    onDismiss: () -> Unit,
    onUpdatePoints: (Int) -> Unit,
    onUpdateCoins: (Int) -> Unit,
    onViewHistory: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Puntos, 1 = Monedas
    val tabs = listOf("Puntos", "Monedas")

    var isManualMode by remember { mutableStateOf(false) }
    var manualValue by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gestionar: ${student.nombre}") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = {
                                selectedTab = index
                                isManualMode = false
                            },
                            text = { Text(title) },
                            icon = {
                                Icon(
                                    if (index == 0) Icons.Default.EmojiEvents else Icons.Default.MonetizationOn,
                                    null
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                val currentValue = if (selectedTab == 0) student.puntos else student.monedas
                val color = if (selectedTab == 0) Color(0xFFFFC107) else Color(0xFFFFD700)

                Text(
                    text = "$currentValue",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(if (selectedTab == 0) "Puntos" else "Monedas", style = MaterialTheme.typography.bodyMedium)

                Spacer(Modifier.height(24.dp))

                if (isManualMode) {
                    OutlinedTextField(
                        value = manualValue,
                        onValueChange = { if (it.all { char -> char.isDigit() }) manualValue = it },
                        label = { Text("Nuevo valor") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { isManualMode = false }) { Text("Cancelar") }
                        Button(onClick = {
                            val newVal = manualValue.toIntOrNull() ?: 0
                            if (selectedTab == 0) onUpdatePoints(newVal) else onUpdateCoins(newVal)
                            isManualMode = false
                            manualValue = ""
                        }) { Text("Guardar") }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FilledTonalIconButton(onClick = {
                            if (selectedTab == 0) onUpdatePoints(currentValue - 1) else onUpdateCoins(currentValue - 1)
                        }) { Text("-1", fontWeight = FontWeight.Bold) }

                        FilledTonalIconButton(onClick = {
                            if (selectedTab == 0) onUpdatePoints(currentValue + 1) else onUpdateCoins(currentValue + 1)
                        }) { Text("+1", fontWeight = FontWeight.Bold) }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FilledTonalIconButton(onClick = {
                            if (selectedTab == 0) onUpdatePoints(currentValue - 10) else onUpdateCoins(currentValue - 10)
                        }) { Text("-10", fontWeight = FontWeight.Bold) }

                        FilledTonalIconButton(onClick = {
                            if (selectedTab == 0) onUpdatePoints(currentValue + 10) else onUpdateCoins(currentValue + 10)
                        }) { Text("+10", fontWeight = FontWeight.Bold) }
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedButton(onClick = { isManualMode = true }) {
                        Icon(Icons.Default.Edit, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Escribir valor...")
                    }

                    Spacer(Modifier.height(8.dp))

                    TextButton(
                        onClick = {
                            if (selectedTab == 0) onUpdatePoints(0) else onUpdateCoins(0)
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Resetear a 0")
                    }
                }
                Spacer(Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onViewHistory,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(Icons.Default.List, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ver Historial de Juegos")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}