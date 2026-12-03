package com.brightfutures.ui.screens.quiz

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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.theme.*
import com.brightfutures.viewmodel.SettingsViewModel
import com.brightfutures.utils.FeedbackManager

@Composable
fun QuizScreen(
    question: String,
    options: List<String>,
    currentIndex: Int,
    totalQuestions: Int,
    selectedOptionIndex: Int?,
    isReviewMode: Boolean = false,
    correctOptionIndex: Int? = null,
    userCoins: Int,
    hiddenOptions: List<Int>,
    onHintClick: () -> Unit,
    settingsViewModel: SettingsViewModel,
    feedbackManager: FeedbackManager,
    onHomeClick: () -> Unit,
    onBackArrowClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAnteriorClick: () -> Unit,
    onSiguienteClick: () -> Unit,
    onOptionSelected: (String) -> Unit,
    onFinishConfirmed: () -> Unit = {},
    onBackToSummaryClick: () -> Unit = {}
) {
    val fontScale = settingsViewModel.textSize.value
    val useSpacing = settingsViewModel.isTextSpacing.value
    val myLetterSpacing = if (useSpacing) 2.sp else 0.sp

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    var showFinishDialog by remember { mutableStateOf(false) }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text(text = "¿Has terminado?", fontWeight = FontWeight.Bold, fontSize = (20 * fontScale).sp) },
            text = { Text(text = "¿Estás seguro de que quieres enviar tus respuestas y ver el resumen?", fontSize = (16 * fontScale).sp) },
            confirmButton = {
                TextButton(onClick = { showFinishDialog = false; onFinishConfirmed() }) { Text("Sí, terminar", fontSize = (16 * fontScale).sp) }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Cancelar", fontSize = (16 * fontScale).sp) }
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
                title = if (isReviewMode) "REVISIÓN QUIZ" else "QUIZ",
                showBackButton = true,
                onBackClick = {
                    if (isReviewMode) onBackToSummaryClick() else onBackArrowClick()
                },
                onHomeClick = onHomeClick,
                onSettingsClick = onSettingsClick,
                isTtsEnabled = settingsViewModel.isTtsEnabled.value,
                onReadScreenClick = {
                    feedbackManager.speak(
                        text = "Pregunta número $currentIndex de $totalQuestions. $question.",
                        language = java.util.Locale("es", "ES"),
                        queueMode = TextToSpeech.QUEUE_FLUSH
                    )
                    val opcionesTexto = options.mapIndexed { index, op -> "Opción ${'A' + index}: $op" }.joinToString(". ")
                    feedbackManager.speak(text = opcionesTexto, language = null, queueMode = TextToSpeech.QUEUE_ADD)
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
                            fontSize = (20 * fontScale).sp,
                            letterSpacing = myLetterSpacing,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = question,
                        color = Color.White,
                        fontSize = (30 * fontScale).sp,
                        letterSpacing = myLetterSpacing,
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

                                QuizOptionButton(
                                    text = "${'A' + index} - $option",
                                    backgroundColor = backgroundColor,
                                    borderColor = borderColor,
                                    fontSize = (18 * fontScale).sp,
                                    letterSpacing = myLetterSpacing,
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
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NavigationButton(
                    text = if (isReviewMode) "Ant." else "anterior",
                    icon = Icons.Default.ArrowBack,
                    onClick = onAnteriorClick,
                    modifier = Modifier.weight(1f),
                    isReversed = false,
                    fontSize = if (isReviewMode) (12 * fontScale).sp else (16 * fontScale).sp,
                    compact = isReviewMode
                )

                if (isReviewMode) {
                    NavigationButton(text = "Resumen", icon = Icons.Default.List, onClick = onBackToSummaryClick, modifier = Modifier.weight(1.2f), isReversed = true, fontSize = (12 * fontScale).sp, compact = true)
                    NavigationButton(text = "Sig.", icon = Icons.Default.ArrowForward, onClick = { if (currentIndex == totalQuestions) onBackToSummaryClick() else onSiguienteClick() }, modifier = Modifier.weight(1f), isReversed = true, fontSize = (12 * fontScale).sp, compact = true)
                } else {
                    val isLastQuestion = currentIndex == totalQuestions
                    NavigationButton(
                        text = if (isLastQuestion) "finalizar" else "siguiente",
                        icon = if (isLastQuestion) Icons.Default.Check else Icons.Default.ArrowForward,
                        onClick = { if (isLastQuestion) showFinishDialog = true else onSiguienteClick() },
                        modifier = Modifier.weight(1f),
                        isReversed = true,
                        fontSize = (16 * fontScale).sp,
                        compact = false
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizOptionButton(text: String, backgroundColor: Color, borderColor: Color?, fontSize: TextUnit, letterSpacing: TextUnit, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = backgroundColor), border = if (borderColor != null) BorderStroke(2.dp, borderColor) else null, elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)) {
        Box(modifier = Modifier.fillMaxWidth()) { Text(text = text, color = Color.White, fontSize = fontSize, letterSpacing = letterSpacing, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp)) }
    }
}

@Composable
private fun NavigationButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, isReversed: Boolean = false, fontSize: TextUnit, compact: Boolean = false) {
    Button(onClick = onClick, modifier = modifier.height(56.dp), shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = CardBackground.copy(alpha = 0.5f)), contentPadding = if (compact) PaddingValues(horizontal = 8.dp) else ButtonDefaults.ContentPadding, elevation = ButtonDefaults.buttonElevation(6.dp, 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            val iconModifier = if (compact) Modifier.size(18.dp) else Modifier.size(24.dp)
            if (isReversed) { Text(text = text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize); Spacer(Modifier.width(4.dp)); Icon(imageVector = icon, contentDescription = text, tint = Color.White, modifier = iconModifier) } else { Icon(imageVector = icon, contentDescription = text, tint = Color.White, modifier = iconModifier); Spacer(Modifier.width(4.dp)); Text(text = text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize) }
        }
    }
}