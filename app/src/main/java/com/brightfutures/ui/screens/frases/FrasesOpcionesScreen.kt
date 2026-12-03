package com.brightfutures.ui.screens.frases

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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.theme.*
import com.brightfutures.utils.FeedbackManager
import com.brightfutures.viewmodel.SettingsViewModel

/**
 * Pantalla de juego para los ejercicios de Frases de Opción Múltiple.
 * Implementa la lógica de selección de opciones, control de pistas, modo revisión y navegación.
 *
 * @param currentIndex Índice de la pregunta actual (1-based).
 * @param totalQuestions Número total de preguntas.
 * @param fraseRaw La frase que contiene el hueco a completar (ej: "Yo [ ] a casa").
 * @param options Lista de opciones de respuesta.
 * @param selectedOptionIndex Índice de la opción seleccionada por el usuario.
 * @param isReviewMode `true` si se está revisando el juego, `false` si es juego activo.
 * @param correctOptionIndex Índice de la respuesta correcta (solo en modo revisión).
 * @param userCoins Cantidad actual de monedas del usuario.
 * @param hiddenOptions Lista de índices de opciones ocultas por el uso de pistas.
 * @param onHintClick Callback para solicitar una pista.
 * @param settingsViewModel [SettingsViewModel] para acceder a la configuración.
 * @param feedbackManager [FeedbackManager] para la reproducción de audio (TTS).
 * @param onHomeClick Callback para ir a Home.
 * @param onBackArrowClick Callback para volver a la lista de lecciones.
 * @param onSettingsClick Callback para ir a ajustes.
 * @param onAnteriorClick Callback para ir a la pregunta anterior.
 * @param onSiguienteClick Callback para ir a la pregunta siguiente.
 * @param onOptionSelected Callback al seleccionar una opción.
 * @param onFinishConfirmed Callback al confirmar el fin del juego.
 * @param onBackToSummaryClick Callback para volver al resumen del juego (desde el modo revisión).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrasesOpcionesScreen(
    currentIndex: Int,
    totalQuestions: Int,
    fraseRaw: String,
    options: List<String>,

    selectedOptionIndex: Int?,
    isReviewMode: Boolean = false,
    correctOptionIndex: Int? = null,

    userCoins: Int,
    hiddenOptions: List<Int>,
    onHintClick: () -> Unit,

    settingsViewModel: SettingsViewModel,
    feedbackManager: FeedbackManager,

    onHomeClick: () -> Unit = {},
    onBackArrowClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onAnteriorClick: () -> Unit = {},
    onSiguienteClick: () -> Unit = {},
    onOptionSelected: (String) -> Unit = {},
    onFinishConfirmed: () -> Unit = {},
    onBackToSummaryClick: () -> Unit = {}
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    var showFinishDialog by remember { mutableStateOf(false) }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("¿Has terminado?", fontWeight = FontWeight.Bold) },
            text = { Text("¿Estás seguro de que quieres enviar tus respuestas?") },
            confirmButton = {
                TextButton(onClick = { showFinishDialog = false; onFinishConfirmed() }) {
                    Text("Sí, terminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Cancelar") }
            },
            containerColor = Color.White
        )
    }

    val (parte1, parte2) = remember(fraseRaw) {
        val start = fraseRaw.indexOf("[")
        val end = fraseRaw.indexOf("]")
        if (start != -1 && end != -1) {
            Pair(fraseRaw.substring(0, start), fraseRaw.substring(end + 1))
        } else {
            Pair(fraseRaw, "")
        }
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
                title = if (isReviewMode) "REVISIÓN FRASES" else "FRASES",
                showBackButton = true,
                onBackClick = {

                    if (isReviewMode) onBackToSummaryClick() else onBackArrowClick()
                },
                onHomeClick = onHomeClick,
                isTtsEnabled = settingsViewModel.isTtsEnabled.value,
                onSettingsClick = onSettingsClick,
                onReadScreenClick = {
                    feedbackManager.speak(
                        text = "Frase número $currentIndex de $totalQuestions.",
                        language = java.util.Locale("es", "ES"),
                        queueMode = TextToSpeech.QUEUE_FLUSH
                    )
                    val opcionesTexto = options.mapIndexed { index, op -> "Opción ${'A' + index}: $op" }.joinToString(". ")
                    val textoIdioma = "$fraseRaw. $opcionesTexto"
                    feedbackManager.speak(text = textoIdioma, language = null, queueMode = TextToSpeech.QUEUE_ADD)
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
                        text = "Completa la frase:",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = buildAnnotatedString {
                            append(parte1)
                            withStyle(style = SpanStyle(textDecoration = TextDecoration.Underline, background = Color.White.copy(alpha=0.2f))) {
                                append("       ")
                            }
                            append(parte2)
                        },
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(0.9f),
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

                                FraseOptionButton(
                                    text = "${'A' + index} - $option",
                                    backgroundColor = backgroundColor,
                                    borderColor = borderColor,
                                    onClick = { if (!isReviewMode) onOptionSelected(index.toString()) }
                                )
                            }
                        }
                    }
                }
            }

            if (!isReviewMode) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 80.dp, end = 24.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    SmallFloatingActionButton(
                        onClick = onHintClick,
                        containerColor = Color(0xFF673AB7),
                        contentColor = Color(0xFFFFD700),
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = "Pista")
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
                    text = if (isReviewMode) "Ant." else "anterior",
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
                        onClick = { if (currentIndex == totalQuestions) onBackToSummaryClick() else onSiguienteClick() },
                        modifier = Modifier.weight(1f),
                        isReversed = true,
                        compact = true
                    )
                } else {
                    Spacer(modifier = Modifier.width(16.dp))
                    val isLastQuestion = currentIndex == totalQuestions
                    NavigationButton(
                        text = if (isLastQuestion) "finalizar" else "siguiente",
                        icon = if (isLastQuestion) Icons.Default.Check else Icons.Default.ArrowForward,
                        onClick = { if (isLastQuestion) showFinishDialog = true else onSiguienteClick() },
                        modifier = Modifier.weight(1f),
                        isReversed = true
                    )
                }
            }
        }
    }
}

/**
 * Componente privado para el botón de opción en el ejercicio de Frases.
 */
@Composable
private fun FraseOptionButton(text: String, backgroundColor: Color, borderColor: Color?, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = backgroundColor), border = if (borderColor != null) BorderStroke(2.dp, borderColor) else null, elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)) {
        Box(modifier = Modifier.fillMaxWidth()) { Text(text = text, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp)) }
    }
}

/**
 * Componente privado para los botones de navegación (Anterior/Siguiente/Resumen).
 */
@Composable
private fun NavigationButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, isReversed: Boolean = false, compact: Boolean = false) {
    Button(onClick = onClick, modifier = modifier.height(56.dp), shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = CardBackground.copy(alpha = 0.5f)), contentPadding = if (compact) PaddingValues(horizontal = 8.dp) else ButtonDefaults.ContentPadding, elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            val fontSize = if (compact) 12.sp else 16.sp
            if (isReversed) { Text(text = text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize); Spacer(Modifier.width(4.dp)); Icon(imageVector = icon, contentDescription = text, tint = Color.White) } else { Icon(imageVector = icon, contentDescription = text, tint = Color.White); Spacer(Modifier.width(4.dp)); Text(text = text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize) }
        }
    }
}