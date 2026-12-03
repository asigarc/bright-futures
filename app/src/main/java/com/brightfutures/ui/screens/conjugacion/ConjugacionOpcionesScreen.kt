package com.brightfutures.ui.screens.conjugacion

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.theme.*
import com.brightfutures.utils.FeedbackManager
import com.brightfutures.viewmodel.SettingsViewModel
import java.util.Locale

/**
 * Pantalla de juego para los ejercicios de conjugación/frases de opción múltiple.
 * Maneja tanto el modo de juego activo como el modo de revisión de respuestas.
 *
 * @param question El enunciado de la pregunta actual.
 * @param options La lista de opciones de respuesta.
 * @param currentIndex Índice de la pregunta actual (ej: 3 de 10).
 * @param totalQuestions Número total de preguntas en la lección.
 * @param selectedOptionIndex Índice de la opción seleccionada por el usuario (o `null`).
 * @param isReviewMode `true` si se está en modo revisión (muestra corrección), `false` si es juego activo.
 * @param correctOptionIndex Índice de la respuesta correcta (solo relevante en modo revisión).
 * @param onHomeClick Callback para volver a Home.
 * @param onSettingsClick Callback para ir a la pantalla de Ajustes.
 * @param onBackArrowClick Callback para volver a la lista de lecciones (en modo juego).
 * @param settingsViewModel [SettingsViewModel] para acceder a configuraciones (ej: TTS).
 * @param feedbackManager [FeedbackManager] para la reproducción de audio (TTS).
 * @param onAnteriorClick Callback para navegar a la pregunta anterior.
 * @param onSiguienteClick Callback para navegar a la siguiente pregunta.
 * @param onOptionSelected Callback que se dispara al seleccionar una opción, recibiendo el índice como [String].
 * @param onFinishConfirmed Callback que se dispara tras confirmar que se quiere finalizar el juego.
 * @param userCoins Cantidad actual de monedas del usuario.
 * @param hiddenOptions Lista de índices de opciones ocultas por el uso de pistas.
 * @param onHintClick Callback para solicitar una pista.
 * @param onBackToSummaryClick Callback para volver a la pantalla de resumen del juego (en modo revisión).
 */
@Composable
fun ConjugacionOpcionesScreen(
    question: String,
    options: List<String>,
    currentIndex: Int,
    totalQuestions: Int,
    selectedOptionIndex: Int?,
    isReviewMode: Boolean = false,
    correctOptionIndex: Int? = null,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBackArrowClick: () -> Unit,
    settingsViewModel: SettingsViewModel,
    feedbackManager: FeedbackManager,
    onAnteriorClick: () -> Unit,
    onSiguienteClick: () -> Unit,
    onOptionSelected: (String) -> Unit,
    onFinishConfirmed: () -> Unit = {},
    userCoins: Int,
    hiddenOptions: List<Int>,
    onHintClick: () -> Unit,
    onBackToSummaryClick: () -> Unit = {}
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    var showFinishDialog by remember { mutableStateOf(false) }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text(text = "¿Has terminado?", fontWeight = FontWeight.Bold) },
            text = { Text("¿Estás seguro de que quieres enviar tus respuestas y ver el resumen?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFinishDialog = false
                        onFinishConfirmed()
                    }
                ) { Text("Sí, terminar") }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Cancelar") }
            },
            containerColor = Color.White,
            titleContentColor = BrightFuturesPurple,
            textContentColor = Color.Black
        )
    }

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
                title = if (isReviewMode) "REVISIÓN" else "CONJUGACIÓN",
                showBackButton = true,
                onBackClick = {
                    if (isReviewMode) onBackToSummaryClick() else onBackArrowClick()
                },
                onHomeClick = onHomeClick,
                onSettingsClick = onSettingsClick,
                isTtsEnabled = settingsViewModel.isTtsEnabled.value,
                onReadScreenClick = {
                    feedbackManager.speak(
                        text = "Pregunta número $currentIndex de $totalQuestions.",
                        language = Locale("es", "ES"),
                        queueMode = TextToSpeech.QUEUE_FLUSH
                    )

                    val opcionesTexto = options.mapIndexed { index, op -> "Opción ${'A' + index}: $op" }.joinToString(". ")
                    val textoIdioma = "$question. $opcionesTexto"

                    feedbackManager.speak(
                        text = textoIdioma,
                        language = null,
                        queueMode = TextToSpeech.QUEUE_ADD
                    )
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFD700),
                    shadowElevation = 4.dp
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Icon(Icons.Default.MonetizationOn, null, tint = Color.Black, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(text = "$userCoins", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }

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
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardBackground.copy(alpha = 0.5f),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "$currentIndex/$totalQuestions",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = question,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        options.forEachIndexed { index, option ->
                            val isVisible = isReviewMode || (index !in hiddenOptions)

                            if (!isVisible) {
                                Spacer(modifier = Modifier.height(56.dp))
                            } else {
                                var backgroundColor = CardBackground.copy(alpha = 0.15f)
                                var borderColor: Color? = null

                                if (isReviewMode) {
                                    if (index == correctOptionIndex) {
                                        backgroundColor = Color(0xFF4CAF50).copy(alpha = 0.6f)
                                        borderColor = Color.Green
                                    } else if (index == selectedOptionIndex && index != correctOptionIndex) {
                                        backgroundColor = Color(0xFFF44336).copy(alpha = 0.6f)
                                        borderColor = Color.Red
                                    }
                                } else {
                                    if (index == selectedOptionIndex) {
                                        backgroundColor = Color.White.copy(alpha = 0.3f)
                                        borderColor = Color.White
                                    }
                                }

                                ConjugacionOptionButton(
                                    text = "${'A' + index} - $option",
                                    backgroundColor = backgroundColor,
                                    borderColor = borderColor,
                                    onClick = {
                                        if (!isReviewMode) {
                                            onOptionSelected(index.toString())
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (!isReviewMode) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 80.dp, end = 24.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    SmallFloatingActionButton(
                        onClick = onHintClick,
                        containerColor = Color(0xFF673AB7),
                        contentColor = Color(0xFFFFD700),
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = "Pedir Pista")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NavigationButton(
                    text = "Ant.",
                    icon = Icons.Default.ArrowBack,
                    onClick = onAnteriorClick,
                    modifier = Modifier.weight(1f),
                    isReversed = false,
                    compact = isReviewMode
                )

                if (isReviewMode) {
                    NavigationButton(
                        text = "Resumen",
                        icon = Icons.Default.List,
                        onClick = onBackToSummaryClick,
                        modifier = Modifier.weight(1.2f),
                        isReversed = true,
                        compact = true
                    )

                    NavigationButton(
                        text = "Sig.",
                        icon = Icons.Default.ArrowForward,
                        onClick = {
                            if (currentIndex == totalQuestions) {
                                onBackToSummaryClick()
                            } else {
                                onSiguienteClick()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        isReversed = true,
                        compact = true
                    )

                } else {
                    val isLastQuestion = currentIndex == totalQuestions
                    NavigationButton(
                        text = if (isLastQuestion) "finalizar" else "siguiente",
                        icon = if (isLastQuestion) Icons.Default.Check else Icons.Default.ArrowForward,
                        onClick = {
                            if (isLastQuestion) showFinishDialog = true else onSiguienteClick()
                        },
                        modifier = Modifier.weight(1f),
                        isReversed = true,
                        compact = false
                    )
                }
            }
        }
    }
}

/**
 * Componente privado para el botón de opción en el Quiz/Conjugación de opción múltiple.
 *
 * @param text Texto de la opción (ej: "A - Palabra").
 * @param backgroundColor Color de fondo del botón.
 * @param borderColor Color del borde (usado para resaltar selección o corrección).
 * @param onClick Acción al seleccionar la opción.
 */
@Composable
private fun ConjugacionOptionButton(
    text: String,
    backgroundColor: Color,
    borderColor: Color?,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor
        ),
        border = if (borderColor != null) BorderStroke(2.dp, borderColor) else null,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp)
            )
        }
    }
}

/**
 * Componente privado para los botones de navegación (Anterior/Siguiente/Resumen).
 *
 * @param text Texto del botón.
 * @param icon Icono del botón.
 * @param onClick Acción al hacer clic.
 * @param modifier Modificador de Compose.
 * @param isReversed `true` si el icono va a la derecha (ej: Siguiente).
 * @param compact `true` si el botón debe ser más pequeño (uso en modo revisión).
 */
@Composable
private fun NavigationButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isReversed: Boolean = false,
    compact: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = CardBackground.copy(alpha = 0.5f)
        ),
        contentPadding = if (compact) PaddingValues(horizontal = 8.dp) else ButtonDefaults.ContentPadding,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            val fontSize = if (compact) 12.sp else 16.sp
            val iconModifier = if (compact) Modifier.size(18.dp) else Modifier.size(24.dp)

            if (isReversed) {
                Text(text = text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize)
                Spacer(Modifier.width(4.dp))
                Icon(imageVector = icon, contentDescription = text, tint = Color.White, modifier = iconModifier)
            } else {
                Icon(imageVector = icon, contentDescription = text, tint = Color.White, modifier = iconModifier)
                Spacer(Modifier.width(4.dp))
                Text(text = text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize)
            }
        }
    }
}