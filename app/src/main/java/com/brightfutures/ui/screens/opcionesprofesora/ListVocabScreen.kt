package com.brightfutures.ui.screens.opcionesprofesora

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.brightfutures.model.Vocabulario

/**
 * Pantalla de listado y gestión de Vocabulario para el profesor.
 * Permite filtrar el vocabulario por tema y editar/eliminar entradas.
 *
 * @param uiState Estado de la UI ([com.brightfutures.viewmodel.UIState.AñadirEditarVocabularioUiState]) con la lista de vocabulario y temas únicos.
 * @param onLoadVocabs Callback para cargar el vocabulario inicial.
 * @param onEditClick Callback para ir a la pantalla de edición de una entrada.
 * @param onDeleteClick Callback para eliminar una entrada por su ID.
 * @param onMessageShown Callback que se ejecuta tras mostrar un mensaje.
 * @param onBackClick Callback para volver a la pantalla anterior.
 * @param onTemaFilterChange Callback que se dispara al cambiar la selección del filtro de tema.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListVocabScreen(
    uiState: com.brightfutures.viewmodel.UIState.AñadirEditarVocabularioUiState,
    onLoadVocabs: () -> Unit,
    onEditClick: (Vocabulario) -> Unit,
    onDeleteClick: (String) -> Unit,
    onMessageShown: () -> Unit,
    onBackClick: () -> Unit,
    onTemaFilterChange: (String) -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onLoadVocabs()
    }

    LaunchedEffect(key1 = uiState.message) {
        uiState.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onMessageShown()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        var expanded by remember { mutableStateOf(false) }
        val temasList = remember(uiState.uniqueTemas) {
            listOf("Todos") + uiState.uniqueTemas
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            TextField(
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                readOnly = true,
                value = uiState.selectedTemaFilter,
                onValueChange = { /* Solo lectura */ },
                label = { Text("Filtrar por Tema") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.textFieldColors()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                temasList.forEach { tema ->
                    DropdownMenuItem(
                        text = { Text(tema) },
                        onClick = {
                            onTemaFilterChange(tema)
                            expanded = false
                        }
                    )
                }
            }
        }

        if (uiState.isLoading && uiState.vocabs.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.fillMaxSize().wrapContentSize())
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.vocabs) { vocab ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Inglés: ${vocab.ingles}")
                            Text(text = "Español: ${vocab.espanol}")
                            Text(text = "Tema: ${vocab.tema}")

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onEditClick(vocab) }) {
                                    Text("Editar")
                                }

                                Button(onClick = { onDeleteClick(vocab.id) }) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver a Opciones Profesora")
        }
    }
}