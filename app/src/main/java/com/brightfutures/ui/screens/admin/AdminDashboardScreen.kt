package com.brightfutures.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brightfutures.model.Usuario
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.theme.BrightFuturesPink
import com.brightfutures.ui.theme.BrightFuturesPurple
import com.brightfutures.viewmodel.AdminViewModel

/**
 * Pantalla principal del Panel de Administración.
 * Permite al director (Admin) ver y gestionar las solicitudes de acceso de los profesores
 * (aprobación/rechazo) y ver la lista de profesores activos.
 *
 * @param viewModel El [AdminViewModel] que gestiona el estado (solicitudes, profesores activos, carga)
 * y la lógica de aprobación/eliminación.
 * @param onLogout Función lambda que se ejecuta al pulsar el botón de retroceso en la TopBar
 * (funciona como botón de cerrar sesión para el Admin).
 */
@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel,
    onLogout: () -> Unit
) {
    val state = viewModel.uiState.value
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    val backgroundBrush = Brush.verticalGradient(listOf(BrightFuturesPink, BrightFuturesPurple))

    Box(modifier = Modifier.fillMaxSize().background(backgroundBrush).systemBarsPadding()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            BrightFuturesTopBar(
                title = "PANEL DIRECTOR",
                showBackButton = true,
                onBackClick = onLogout,
                onHomeClick = onLogout
            )

            Spacer(modifier = Modifier.height(16.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White.copy(alpha = 0.9f),
                contentColor = BrightFuturesPurple
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Solicitudes (${state.pendingRequests.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Profesores (${state.activeProfessors.size})") }
                )
            }

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedTab == 0) {
                        if (state.pendingRequests.isEmpty()) {
                            item { EmptyState("No hay solicitudes pendientes") }
                        } else {
                            items(state.pendingRequests) { user ->
                                RequestCard(
                                    user = user,
                                    onApprove = { viewModel.approveProfessor(user) },
                                    onReject = { viewModel.deleteProfessor(user) }
                                )
                            }
                        }
                    } else {
                        if (state.activeProfessors.isEmpty()) {
                            item { EmptyState("No hay profesores activos") }
                        } else {
                            items(state.activeProfessors) { user ->
                                ActiveProfessorCard(
                                    user = user,
                                    onDelete = { viewModel.deleteProfessor(user) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Composable que se muestra cuando una lista de datos está vacía.
 *
 * @param text Mensaje a mostrar.
 */
@Composable
fun EmptyState(text: String) {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Color.White.copy(alpha = 0.7f))
    }
}

/**
 * Tarjeta Composable para mostrar una solicitud de profesor pendiente de aprobación.
 *
 * @param user El objeto [Usuario] del profesor solicitante.
 * @param onApprove Callback para aprobar al profesor.
 * @param onReject Callback para rechazar/eliminar al usuario.
 */
@Composable
fun RequestCard(user: Usuario, onApprove: () -> Unit, onReject: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(
            Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(user.nombre, fontWeight = FontWeight.Bold, color = Color.Black)
                Text("Solicita acceso", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Row {
                IconButton(onClick = onReject) {
                    Icon(Icons.Default.Delete, "Rechazar", tint = Color.Red)
                }
                IconButton(onClick = onApprove) {
                    Icon(Icons.Default.Check, "Aprobar", tint = Color(0xFF4CAF50))
                }
            }
        }
    }
}

/**
 * Tarjeta Composable para mostrar un profesor ya activo.
 *
 * @param user El objeto [Usuario] del profesor activo.
 * @param onDelete Callback para eliminar al profesor (previa confirmación por diálogo).
 */
@Composable
fun ActiveProfessorCard(user: Usuario, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Profesor") },
            text = { Text("¿Estás seguro de que quieres eliminar a ${user.nombre}? Perderá el acceso.") },
            confirmButton = {
                Button(onClick = { onDelete(); showDeleteDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Eliminar")
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") } }
        )
    }

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))) {
        Row(
            Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, tint = BrightFuturesPurple)
                Spacer(Modifier.width(8.dp))
                Text(user.nombre, fontWeight = FontWeight.Bold, color = Color.Black)
            }
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(Icons.Default.Delete, "Eliminar", tint = Color.Gray)
            }
        }
    }
}