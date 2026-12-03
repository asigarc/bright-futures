package com.brightfutures.ui.screens.profesora

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Pantalla de panel de control para el profesor.
 * Permite seleccionar el código de clase activo y navegar a las diversas opciones
 * de gestión de contenido (CRUD) y gestión de alumnos.
 *
 * @param classCodes Lista de códigos de clase gestionados por el profesor.
 * @param selectedCode El código de clase actualmente seleccionado.
 * @param onCodeSelected Callback que se dispara al seleccionar un nuevo código.
 * @param onQuizClick Callback para añadir un nuevo Quiz.
 * @param onVocabClick Callback para añadir una nueva entrada de Vocabulario.
 * @param onFraseOpcionesClick Callback para añadir una nueva Frase (Opciones).
 * @param onFlashCardClick Callback para añadir una nueva Flashcard.
 * @param onListVocabClick Callback para ver/editar la lista de Vocabulario.
 * @param onListQuizClick Callback para ver/editar la lista de Quizzes.
 * @param onListFraseOpcionesClick Callback para ver/editar la lista de Frases (Opciones).
 * @param onListFlashCardClick Callback para ver/editar la lista de Flashcards.
 * @param onAddClassCodeClick Callback para añadir un nuevo código de clase.
 * @param onConjugacionClick Callback para añadir una nueva Conjugación (Opciones).
 * @param onListConjugacionClick Callback para ver/editar la lista de Conjugación (Opciones).
 * @param onListAlumnosClick Callback para ver/gestionar la lista de alumnos de la clase seleccionada.
 * @param onAddConjugacionCompletarClick Callback para añadir una nueva Conjugación (Escribir).
 * @param onListConjugacionCompletarClick Callback para ver/editar la lista de Conjugación (Escribir).
 * @param onAddFraseCompletarClick Callback para añadir una nueva Frase (Escribir).
 * @param onListFraseCompletarClick Callback para ver/editar la lista de Frase (Escribir).
 * @param onBackClick Callback para volver al inicio.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpcionesProfesoraScreen(
    classCodes: List<String>,
    selectedCode: String?,
    onCodeSelected: (String) -> Unit,
    onQuizClick: () -> Unit,
    onVocabClick: () -> Unit,
    onFraseOpcionesClick: () -> Unit,
    onFlashCardClick: () -> Unit,
    onListVocabClick: () -> Unit,
    onListQuizClick: () -> Unit,
    onListFraseOpcionesClick: () -> Unit,
    onListFlashCardClick: () -> Unit,
    onAddClassCodeClick: () -> Unit,
    onConjugacionClick: () -> Unit,
    onListConjugacionClick: () -> Unit,
    onListAlumnosClick: () -> Unit,
    onAddConjugacionCompletarClick: () -> Unit,
    onListConjugacionCompletarClick: () -> Unit,
    onAddFraseCompletarClick: () -> Unit,
    onListFraseCompletarClick : () -> Unit,
    onBackClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val codesSnapshot = classCodes.toList()

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            TextField(
                value = selectedCode ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Seleccionar código de clase") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                codesSnapshot.forEach { code ->
                    DropdownMenuItem(
                        text = { Text(code) },
                        onClick = {
                            onCodeSelected(code)
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onQuizClick
        ) { Text("Añadir Quiz") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onConjugacionClick
        ) { Text("Añadir Conjugación (Opciones)") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onAddConjugacionCompletarClick
        ) { Text("Añadir Conjugación (Escribir)") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onFraseOpcionesClick
        ) { Text("Añadir Frase Opciones") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onAddFraseCompletarClick
        ) { Text("Añadir Frase (Escribir)") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onVocabClick
        ) { Text("Añadir Vocabulario") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onFlashCardClick
        ) { Text("Añadir Flashcard") }

        Spacer(modifier = Modifier.height(8.dp))
        Text("---- GESTIÓN ----")
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onListVocabClick
        ) { Text("Ver/Editar Vocabulario") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onListQuizClick
        ) { Text("Ver/Editar Quizzes") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onListFraseOpcionesClick
        ) { Text("Ver/Editar Frase Opciones") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onListFraseCompletarClick
        ) { Text("Ver/Editar Frase (Escribir)") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onListFlashCardClick
        ) { Text("Ver/Editar Flashcard") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onListConjugacionClick
        ) { Text("Ver/Editar Conjugación (Opciones)") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onListConjugacionCompletarClick
        ) { Text("Ver/Editar Conjugación (Escribir)") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onListAlumnosClick
        ) { Text("Ver Alumnos") }

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onAddClassCodeClick
        ) { Text("Añadir Código de Clase") }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            onClick = onBackClick
        ) { Text("Volver al Inicio") }
    }
}