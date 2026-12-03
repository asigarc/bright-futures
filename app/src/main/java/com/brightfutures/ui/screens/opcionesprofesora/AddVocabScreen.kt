package com.brightfutures.ui.screens.vocabulario

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.brightfutures.viewmodel.UIState.AñadirEditarVocabularioUiState

/**
 * Pantalla para añadir o editar una entrada de Vocabulario.
 * Permite definir las palabras en dos idiomas y asociarlas a un tema.
 *
 * @param uiState Estado actual de la UI con los datos del formulario.
 * @param onInglesChange Callback al cambiar la palabra en inglés.
 * @param onEspanolChange Callback al cambiar la palabra en español.
 * @param onTemaChange Callback al cambiar el tema/categoría.
 * @param onSaveClick Callback para guardar o actualizar el vocabulario.
 * @param onMessageShown Callback que se ejecuta tras mostrar un mensaje (Toast).
 * @param onBackClick Callback para volver.
 * @param id ID del vocabulario, `null` si es nuevo.
 */
@Composable
fun AddVocabScreen(
    uiState: AñadirEditarVocabularioUiState,
    onInglesChange: (String) -> Unit,
    onEspanolChange: (String) -> Unit,
    onTemaChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onMessageShown: () -> Unit,
    onBackClick: () -> Unit,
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
            OutlinedTextField(
                value = uiState.palabraIngles,
                onValueChange = onInglesChange,
                label = { Text("Palabra en Inglés") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.palabraEspanol,
                onValueChange = onEspanolChange,
                label = { Text("Palabra en Español") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.tema,
                onValueChange = onTemaChange,
                label = { Text("Tema") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSaveClick,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (id == null) "Guardar Vocabulario" else "Actualizar Vocabulario")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }
        }
    }
}