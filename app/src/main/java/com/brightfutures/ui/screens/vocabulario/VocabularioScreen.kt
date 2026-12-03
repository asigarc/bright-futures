package com.brightfutures.ui.screens.vocabulario

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.model.Vocabulario
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.theme.*
import com.brightfutures.utils.FeedbackManager
import com.brightfutures.viewmodel.SettingsViewModel

data class VocabWord(
    val wordOriginal: String,
    val wordTranslated: String,
    val imageResId: Int,
    val unidad: Int
)

/**
 * Pantalla de visualización de vocabulario para el alumno.
 * Muestra el vocabulario agrupado por unidades y lo presenta en formato de tarjeta con imagen.
 *
 * @param vocabList Lista del vocabulario disponible ([VocabWord]).
 * @param onHomeClick Callback para ir a Home.
 * @param settingsViewModel [SettingsViewModel] para configuraciones.
 * @param feedbackManager [FeedbackManager] para TTS.
 * @param onSettingsClick Callback para ir a Ajustes.
 * @param onWordClick Callback que se dispara al hacer clic en una tarjeta de vocabulario.
 */
@Composable
fun VocabularioScreen(
    vocabList: List<VocabWord>,
    onHomeClick: () -> Unit = {},
    settingsViewModel: SettingsViewModel,
    feedbackManager: FeedbackManager,
    onSettingsClick: () -> Unit = {},
    onWordClick: (VocabWord) -> Unit = {}
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    var selectedUnit by remember { mutableStateOf(1) }
    var expanded by remember { mutableStateOf(false) }

    val filteredList = vocabList.filter { it.unidad == selectedUnit }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            BrightFuturesTopBar(
                title = "VOCABULARIO",
                showBackButton = true,
                onBackClick = onHomeClick,
                onHomeClick = onHomeClick,
                onSettingsClick = onSettingsClick,
                isTtsEnabled = settingsViewModel.isTtsEnabled.value,
                onReadScreenClick = {
                    feedbackManager.speak(
                        text = "Pantalla de vocabulario. Selecciona una unidad para ver las palabras.",
                        language = java.util.Locale("es", "ES")
                    )
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(16.dp))

                Box {
                    Button(
                        onClick = { expanded = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CardBackground
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Unidad $selectedUnit",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        (1..10).forEach { unit ->
                            DropdownMenuItem(
                                text = { Text("Unidad $unit", color = Color.Black) },
                                onClick = {
                                    selectedUnit = unit
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    if (filteredList.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No hay vocabulario para la unidad $selectedUnit",
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredList) { word ->
                                VocabItem(word = word, onClick = { onWordClick(word) })
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Componente de tarjeta individual para una palabra de vocabulario.
 */
@Composable
private fun VocabItem(
    word: VocabWord,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.85f)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.2f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = word.imageResId),
                contentDescription = word.wordOriginal,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(4.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = word.wordOriginal,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = word.wordTranslated,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}