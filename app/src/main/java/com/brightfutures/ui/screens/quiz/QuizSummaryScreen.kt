package com.brightfutures.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.model.QuestionSummary
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.components.GradientButton
import com.brightfutures.ui.theme.*
import com.brightfutures.utils.FeedbackManager
import com.brightfutures.viewmodel.SettingsViewModel

/**
 * Pantalla de resumen de un Quiz/Juego completado.
 * Muestra la puntuación total y un desglose de las respuestas, permitiendo navegar
 * a la revisión individual de cada pregunta.
 *
 * @param score Puntuación obtenida.
 * @param totalQuestions Número total de preguntas.
 * @param summaryList Lista de [QuestionSummary] detallando las respuestas.
 * @param settingsViewModel [SettingsViewModel] para configuraciones.
 * @param feedbackManager [FeedbackManager] para TTS.
 * @param onHomeClick Callback para ir a Home.
 * @param onSettingsClick Callback para ir a Ajustes.
 * @param onQuestionClick Callback que se dispara al hacer clic en un ítem de resumen, devolviendo el índice de la pregunta.
 * @param onFinishClick Callback que se ejecuta al pulsar "Finalizar" (navegación).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizSummaryScreen(
    score: Int,
    totalQuestions: Int,
    summaryList: List<QuestionSummary>,
    settingsViewModel: SettingsViewModel,
    feedbackManager: FeedbackManager,
    onHomeClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onQuestionClick: (Int) -> Unit = {},
    onFinishClick: () -> Unit = {}
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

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
                title = "RESUMEN",
                showBackButton = false,
                onHomeClick = onHomeClick,
                onSettingsClick = onSettingsClick,
                isTtsEnabled = settingsViewModel.isTtsEnabled.value,
                onReadScreenClick = {
                    feedbackManager.speak(
                        text = "Resumen. $score de $totalQuestions acertadas.",
                        language = java.util.Locale("es", "ES")
                    )
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text("Tu Puntuación", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("$score / $totalQuestions", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)

                Spacer(modifier = Modifier.height(32.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(summaryList) { index, item ->
                        SummaryItem(
                            number = index + 1,
                            summary = item,
                            onClick = { onQuestionClick(item.questionIndex) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                GradientButton(text = "FINALIZAR", onClick = onFinishClick)
            }
        }
    }
}

/**
 * Ítem individual dentro del resumen de puntuación.
 *
 * @param number Número de la pregunta.
 * @param summary El objeto [QuestionSummary] con los detalles de la respuesta.
 * @param onClick Acción al hacer clic para iniciar la revisión detallada.
 */
@Composable
private fun SummaryItem(
    number: Int,
    summary: QuestionSummary,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = number.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = summary.questionText,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = if (summary.isCorrect) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = null,
                    tint = if (summary.isCorrect) Color.Green else Color.Red,
                    modifier = Modifier.size(28.dp)
                )
            }

            if (summary.userAnswer.isNotEmpty() || summary.correctAnswer.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(8.dp))

                if (summary.isCorrect) {
                    Text("Respuesta: ${summary.userAnswer}", color = Color.Green.copy(alpha = 0.8f), fontSize = 14.sp)
                } else {
                    Text("Su respuesta: ${summary.userAnswer}", color = Color.Red.copy(alpha = 0.8f), fontSize = 14.sp)
                    Text("Correcta: ${summary.correctAnswer}", color = Color.Green.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}