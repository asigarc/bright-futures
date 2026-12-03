package com.brightfutures.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.R
import com.brightfutures.ui.theme.*
import com.brightfutures.viewmodel.UIState.HomeUiState
import com.brightfutures.viewmodel.SettingsViewModel
import com.brightfutures.utils.FeedbackManager

/**
 * Pantalla principal (Home Screen) que actúa como dashboard para el alumno.
 * Muestra el progreso del usuario (puntos) y proporciona acceso a todos los modos de juego y al ranking.
 *
 * @param uiState El estado que contiene la información del usuario logueado (nombre, puntos).
 * @param settingsViewModel [SettingsViewModel] para controlar la accesibilidad (ej. TTS).
 * @param feedbackManager [FeedbackManager] para la función de lectura de texto (TTS).
 * @param onNavigateToConjugacion Callback para ir a la selección de modos de Conjugación.
 * @param onNavigateToFlashcard Callback para ir a la pantalla de Flashcards.
 * @param onNavigateToQuiz Callback para ir a la selección de Quizzes.
 * @param onNavigateToFrases Callback para ir a la selección de modos de Frases.
 * @param onNavigateToVocabulario Callback para ir a la sección de Vocabulario.
 * @param onNavigateToRanking Callback para ir a la pantalla de Ranking.
 * @param onSettingsClick Callback para ir a la pantalla de Ajustes/Configuración.
 */
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    settingsViewModel: SettingsViewModel,
    feedbackManager: FeedbackManager,
    onNavigateToConjugacion: () -> Unit,
    onNavigateToFlashcard: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    onNavigateToFrases: () -> Unit,
    onNavigateToVocabulario: () -> Unit,
    onNavigateToRanking: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    val isTtsEnabled = settingsViewModel.isTtsEnabled.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                if (isTtsEnabled) {
                    IconButton(onClick = {
                        val textoALeer = "Estás en el Inicio. Hola ${uiState.username}, tienes ${uiState.points} puntos. " +
                                "Juegos disponibles: Conjugación, Flashcard, Quiz, Completar frases y Vocabulario."
                        feedbackManager.speak(
                            textoALeer,
                            language = java.util.Locale("es", "ES")
                        )
                    }) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = "Leer pantalla",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Ajustes",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Image(
                painter = painterResource(id = R.drawable.logo_colegio),
                contentDescription = "Logo del Colegio",
                modifier = Modifier.size(100.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "BRIGHT FUTURES FONÉTICA",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardBackground, shape = RoundedCornerShape(24.dp))
                            .padding(vertical = 16.dp, horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "¡Hola ${uiState.username}!",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Tus puntos actuales: ${uiState.points}",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 16.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = onNavigateToRanking,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.2f)
                                ),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, Color.White),
                                elevation = ButtonDefaults.buttonElevation(0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "Ranking",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ver Clasificación",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MenuButton(
                            text = "Conjugación",
                            onClick = onNavigateToConjugacion,
                            modifier = Modifier.weight(1f)
                        )
                        MenuButton(
                            text = "Flashcard",
                            onClick = onNavigateToFlashcard,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MenuButton(
                            text = "Quiz",
                            onClick = onNavigateToQuiz,
                            modifier = Modifier.weight(1f)
                        )
                        MenuButton(
                            text = "Completar frases",
                            onClick = onNavigateToFrases,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = onNavigateToVocabulario,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CardBackground
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Vocabulario de la profesora",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "UNIDAD 3",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Componente privado para los botones de acceso a los modos de juego.
 *
 * @param text Texto del botón (nombre del juego).
 * @param onClick Acción al hacer clic.
 * @param modifier Modificador de Compose.
 */
@Composable
private fun MenuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CardBackground
        )
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )
    }
}