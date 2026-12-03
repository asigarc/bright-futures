package com.brightfutures.ui.screens.conjugacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.theme.*
import com.brightfutures.viewmodel.UIState.ConjugacionCompletarUiState

/**
 * Pantalla de juego para los ejercicios de Conjugación/Frase de tipo "Completar Espacios".
 * Permite al usuario introducir su respuesta en un campo de texto. Soporta el modo juego activo
 * y el modo revisión, donde se muestra la respuesta correcta.
 *
 * @param uiState El estado de la UI que contiene el progreso, la pregunta actual, la respuesta del usuario, etc.
 * @param onUserAnswerChange Callback que se dispara al cambiar el texto introducido por el usuario.
 * @param onNext Callback para avanzar a la siguiente pregunta.
 * @param onPrev Callback para volver a la pregunta anterior.
 * @param onFinish Callback que se ejecuta al finalizar el juego (tras confirmación).
 * @param onHint Callback para solicitar una pista (consume monedas).
 * @param onBackArrow Callback para volver a la lista de lecciones (en modo juego).
 * @param onHome Callback para volver al Home.
 * @param onBackToSummary Callback para volver al resumen del juego (en modo revisión).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConjugacionCompletarGameScreen(
    uiState: ConjugacionCompletarUiState,
    onUserAnswerChange: (String) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onFinish: () -> Unit,
    onHint: () -> Unit,
    onBackArrow: () -> Unit,
    onHome: () -> Unit,
    onBackToSummary: () -> Unit
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )
    val focusManager = LocalFocusManager.current

    val isReviewMode = uiState.isReviewMode
    val currentIndex = uiState.questionIndex + 1
    val totalQuestions = uiState.totalQuestions

    val onAnteriorClick = onPrev
    val onSiguienteClick = onNext
    val onBackToSummaryClick = onBackToSummary

    var showFinishDialog by remember { mutableStateOf(false) }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("¿Has terminado?") },
            text = { Text("¿Seguro que quieres enviar tus respuestas?") },
            confirmButton = {
                Button(onClick = { showFinishDialog = false; onFinish() }) {
                    Text("Sí, terminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Cancelar") }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize().background(backgroundBrush).systemBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            BrightFuturesTopBar(
                title = if (isReviewMode) "REVISIÓN" else "CONJUGACIÓN",
                showBackButton = true,
                onBackClick = {
                    if (isReviewMode) onBackToSummary() else onBackArrow()
                },
                onHomeClick = onHome
            )

            if (!isReviewMode) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFFD700),
                        shadowElevation = 4.dp
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Default.MonetizationOn, null, tint = Color.Black, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(text = "${uiState.userCoins}", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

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

                    uiState.currentItem?.let { item ->
                        Text(
                            text = item.question,
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        OutlinedTextField(
                            value = uiState.userTypedAnswer,
                            onValueChange = onUserAnswerChange,
                            label = {
                                Text(
                                    text = if (isReviewMode) "Tu respuesta" else "Escribe la respuesta",
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            readOnly = isReviewMode,
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = if (isReviewMode) Color.Yellow else Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
                                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                                cursorColor = Color.White,
                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                            )
                        )

                        if (isReviewMode) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50)),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Respuesta Correcta:", color = Color.White, fontSize = 14.sp)
                                    Text(item.correctAnswer, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!isReviewMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 24.dp, bottom = 16.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        SmallFloatingActionButton(
                            onClick = onHint,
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
                Spacer(modifier = Modifier.height(24.dp))
            }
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
        colors = ButtonDefaults.buttonColors(containerColor = CardBackground.copy(alpha = 0.5f)),
        elevation = ButtonDefaults.buttonElevation(6.dp),
        contentPadding = if (compact) PaddingValues(horizontal = 8.dp) else ButtonDefaults.ContentPadding
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            val fontSize = if (compact) 12.sp else 16.sp
            val iconSize = if (compact) 18.dp else 24.dp
            val spacing = if (compact) 4.dp else 8.dp

            if (isReversed) {
                Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize)
                Spacer(Modifier.width(spacing))
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(iconSize))
            } else {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(iconSize))
                Spacer(Modifier.width(spacing))
                Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize)
            }
        }
    }
}