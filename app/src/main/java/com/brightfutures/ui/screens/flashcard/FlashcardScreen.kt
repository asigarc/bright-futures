package com.brightfutures.ui.screens.flashcard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.brightfutures.model.Flashcard
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.theme.*
import com.brightfutures.utils.FeedbackManager
import com.brightfutures.viewmodel.SettingsViewModel

/**
 * Pantalla de Flashcards. Permite primero la selección de la lección (tema) y luego
 * presenta las tarjetas de vocabulario en un formato giratorio interactivo.
 *
 * @param allFlashcards La lista completa de [Flashcard] disponibles (sin filtrar inicialmente).
 * @param settingsViewModel [SettingsViewModel] para acceder a configuraciones de accesibilidad (ej: tamaño de fuente).
 * @param feedbackManager [FeedbackManager] para la función de lectura de texto (TTS).
 * @param onHomeClick Callback para navegar a la pantalla principal.
 * @param onSettingsClick Callback para navegar a la pantalla de ajustes.
 */
@Composable
fun FlashcardScreen(
    allFlashcards: List<Flashcard>,
    settingsViewModel: SettingsViewModel,
    feedbackManager: FeedbackManager,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    var selectedLessonId by remember { mutableStateOf<String?>(null) }
    androidx.activity.compose.BackHandler(enabled = selectedLessonId != null) {
        selectedLessonId = null
    }

    var currentIndex by remember { mutableStateOf(0) }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    val gameCards = remember(selectedLessonId, allFlashcards) {
        if (selectedLessonId == null) emptyList()
        else allFlashcards.filter { it.lessonId == selectedLessonId && it.isVisible }
    }

    if (selectedLessonId == null) {
        val lessons = allFlashcards.filter { it.isVisible }.map { it.lessonId }.distinct().filter { it.isNotBlank() }

        Box(
            modifier = Modifier.fillMaxSize().background(backgroundBrush).systemBarsPadding()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                BrightFuturesTopBar(
                    title = "ELIGE TEMA",
                    showBackButton = true,
                    onBackClick = onHomeClick,
                    onHomeClick = onHomeClick,
                    onSettingsClick = onSettingsClick
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (lessons.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay lecciones disponibles.", color = Color.White, fontSize = 18.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(lessons) { lessonName ->
                            Button(
                                onClick = {
                                    selectedLessonId = lessonName
                                    currentIndex = 0
                                },
                                modifier = Modifier.fillMaxWidth().height(80.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.9f)
                                ),
                                elevation = ButtonDefaults.buttonElevation(8.dp)
                            ) {
                                Text(
                                    text = lessonName,
                                    fontSize = 24.sp,
                                    color = BrightFuturesPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    else {
        val currentCard = gameCards.getOrNull(currentIndex)
        val fontScale = settingsViewModel.textSize.value

        var isFlipped by remember(currentCard?.native) { mutableStateOf(false) }
        val rotation by animateFloatAsState(
            targetValue = if (isFlipped) 180f else 0f,
            animationSpec = tween(durationMillis = 400),
            label = "rotation"
        )

        if (currentCard != null) {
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
                        title = selectedLessonId ?: "FLASHCARD",
                        showBackButton = true,
                        onBackClick = { selectedLessonId = null },
                        onHomeClick = {
                            selectedLessonId = null
                            onHomeClick()
                        },
                        onSettingsClick = onSettingsClick
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardBackground.copy(alpha = 0.5f),
                        shadowElevation = 0.dp
                    ) {
                        Text(
                            text = "${currentIndex + 1}/${gameCards.size}",
                            color = Color.White,
                            fontSize = (20 * fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .aspectRatio(0.75f)
                            .graphicsLayer {
                                rotationY = rotation
                                cameraDistance = 12f * density
                            }
                            .clickable { isFlipped = !isFlipped }
                    ) {
                        if (rotation <= 90f) {
                            FlashcardFace(
                                word = currentCard.native,
                                imageUrl = null,
                                fontScale = fontScale,
                                onAudioClick = {
                                    feedbackManager.speak(
                                        text = currentCard.native,
                                        language = java.util.Locale("es", "ES")
                                    )
                                },
                                isBack = false
                            )
                        } else {
                            Box(Modifier.graphicsLayer { rotationY = 180f }) {
                                FlashcardFace(
                                    word = currentCard.flashcard,
                                    imageUrl = currentCard.imageUrl,
                                    fontScale = fontScale,
                                    onAudioClick = { feedbackManager.speak(currentCard.flashcard) },
                                    isBack = true
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isFlipped) "Toca para ver el anverso" else "Toca para ver la respuesta",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = {
                                isFlipped = false
                                if (currentIndex > 0) currentIndex--
                            },
                            enabled = currentIndex > 0,
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha=0.3f))
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Anterior")
                        }

                        Button(
                            onClick = {
                                isFlipped = false
                                if (currentIndex < gameCards.size - 1) currentIndex++
                            },
                            enabled = currentIndex < gameCards.size - 1,
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha=0.3f))
                        ) {
                            Text("Siguiente")
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize().background(backgroundBrush), contentAlignment = Alignment.Center) {
                Text("Error: Lección vacía", color = Color.White)
                Button(onClick = { selectedLessonId = null }) { Text("Volver") }
            }
        }
    }
}

/**
 * Composable que define el anverso o reverso de una tarjeta de vocabulario.
 *
 * @param word La palabra a mostrar (nativo o idioma destino).
 * @param imageUrl URL de la imagen asociada (solo en el reverso).
 * @param fontScale Escala de fuente para accesibilidad.
 * @param onAudioClick Callback para reproducir la palabra usando TTS.
 * @param isBack Indica si se está mostrando el reverso (`true`) o el anverso (`false`).
 */
@Composable
fun FlashcardFace(
    word: String,
    imageUrl: String?,
    fontScale: Float,
    onAudioClick: () -> Unit,
    isBack: Boolean
) {
    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.25f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isBack && !imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = word,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(8.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = word,
                color = Color.White,
                fontSize = (48 * fontScale).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 50.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            FilledTonalIconButton(
                onClick = onAudioClick,
                modifier = Modifier.size(64.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Color.White.copy(alpha = 0.3f)
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.VolumeUp,
                    contentDescription = "Escuchar",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            if (!isBack || imageUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}