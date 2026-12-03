package com.brightfutures.ui.screens.opcionesprofesora

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brightfutures.model.GameRecord
import com.brightfutures.viewmodel.StudentHistoryUiState
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Pantalla que muestra el historial de juegos completados por un alumno específico.
 * Es accesible desde la gestión individual de alumnos del profesor.
 *
 * @param uiState Estado de la UI ([StudentHistoryUiState]) con la lista de registros de juego.
 * @param onBack Callback para volver a la pantalla de gestión de alumnos.
 * @param onGameClick Callback para ver el resumen detallado de un registro de juego específico.
 */
@Composable
fun StudentHistoryScreen(
    uiState: StudentHistoryUiState,
    onBack: () -> Unit,
    onGameClick: (GameRecord) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text(
            text = "Historial de ${uiState.studentName}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.records.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("Este alumno no ha completado ningún juego aún.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.records) { record ->
                    Card(
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onGameClick(record) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(record.gameType, fontWeight = FontWeight.Bold)
                                Text("Lección: ${record.lessonId}", style = MaterialTheme.typography.bodyMedium)

                                val date = record.timestamp.toDate()
                                val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                Text(format.format(date), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }

                            Text(
                                text = "${record.score}/${record.maxScore}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (record.score == record.maxScore) Color(0xFF4CAF50) else Color.Black,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}