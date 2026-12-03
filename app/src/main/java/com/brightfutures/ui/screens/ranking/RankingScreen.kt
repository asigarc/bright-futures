package com.brightfutures.ui.screens.ranking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brightfutures.model.Usuario
import com.brightfutures.ui.theme.BrightFuturesPink
import com.brightfutures.ui.theme.BrightFuturesPurple
import com.brightfutures.utils.FeedbackManager
import com.brightfutures.viewmodel.RankingViewModel
import com.brightfutures.viewmodel.SettingsViewModel

/**
 * Pantalla de Ranking de Puntos.
 * Muestra el podio (Top 3) y la lista completa de alumnos de una clase, resaltando la posición del usuario actual.
 *
 * @param classCode Código de la clase cuyo ranking se muestra.
 * @param currentUsername Nombre del usuario logueado.
 * @param settingsViewModel [SettingsViewModel] para accesibilidad (TTS).
 * @param feedbackManager [FeedbackManager] para TTS.
 * @param onHomeClick Callback para volver a la pantalla principal.
 * @param onSettingsClick Callback para ir a la pantalla de ajustes.
 */
@Composable
fun RankingScreen(
    classCode: String,
    currentUsername: String,
    settingsViewModel: SettingsViewModel,
    feedbackManager: FeedbackManager,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val viewModel: RankingViewModel = viewModel()
    val uiState = viewModel.uiState.value
    val context = LocalContext.current

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    LaunchedEffect(Unit) {
        viewModel.loadRanking(classCode, currentUsername)
    }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show()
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
                .padding(top = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.isLoading) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else {
                if (uiState.leaderboard.isNotEmpty()) {
                    PodiumView(uiState.leaderboard.take(3))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
                ) {
                    Text(
                        text = "Tu posición actual: #${uiState.userRank}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val remainingUsers = if (uiState.leaderboard.size > 3) uiState.leaderboard.drop(3) else emptyList()

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.White, shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        .padding(16.dp)
                ) {
                    item {
                        Text(
                            "Tabla de Clasificación",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    itemsIndexed(remainingUsers) { index, usuario ->
                        RankingItem(
                            rank = index + 4,
                            usuario = usuario,
                            isMe = usuario.nombre == currentUsername
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onHomeClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = "CLASIFICACIÓN $classCode",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            if(settingsViewModel.isTtsEnabled.value == true) {
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = {
                    feedbackManager.speak(
                        text = "Estás en la clasificación de la clase $classCode. Tu posición actual es la número ${uiState.userRank}.",
                        language = java.util.Locale("es", "ES")
                    )
                }) {
                    Icon(
                        Icons.Filled.RecordVoiceOver,
                        "Leer",
                        tint = Color.Yellow,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Ajustes",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

/**
 * Vista del Podio (Top 3), con columnas de diferentes alturas.
 *
 * @param topUsers Lista de los 3 mejores usuarios.
 */
@Composable
fun PodiumView(topUsers: List<Usuario>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {

            if (topUsers.size >= 2) {
                PodiumColumn(
                    usuario = topUsers[1],
                    rank = 2,
                    color = Color(0xFFC0C0C0),
                    height = 140.dp,
                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (topUsers.isNotEmpty()) {
                PodiumColumn(
                    usuario = topUsers[0],
                    rank = 1,
                    color = Color(0xFFFFD700),
                    height = 190.dp,
                    modifier = Modifier.weight(1.2f).padding(horizontal = 4.dp).zIndex(1f)
                )
            } else {
                Spacer(modifier = Modifier.weight(1.2f))
            }

            if (topUsers.size >= 3) {
                PodiumColumn(
                    usuario = topUsers[2],
                    rank = 3,
                    color = Color(0xFFCD7F32),
                    height = 100.dp,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

/**
 * Columna individual que representa la posición en el podio.
 */
@Composable
fun PodiumColumn(usuario: Usuario, rank: Int, color: Color, height: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(32.dp).padding(bottom = 4.dp)
        )

        Text(
            text = usuario.nombre,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            textAlign = TextAlign.Center
        )

        Text(
            text = "${usuario.puntos} pts",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .background(color.copy(alpha = 0.9f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .border(2.dp, Color.White.copy(alpha=0.3f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#$rank",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Ítem individual en la lista de ranking (a partir de la posición 4).
 */
@Composable
fun RankingItem(rank: Int, usuario: Usuario, isMe: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMe) BrightFuturesPurple.copy(alpha = 0.1f) else Color(0xFFF5F5F5)
        ),
        border = if (isMe) androidx.compose.foundation.BorderStroke(2.dp, BrightFuturesPurple) else null
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(36.dp).background(Color.Gray.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "$rank", fontWeight = FontWeight.Bold, color = Color.Black)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMe) "${usuario.nombre} (Tú)" else usuario.nombre,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            Text(text = "${usuario.puntos} pts", fontWeight = FontWeight.Bold, color = BrightFuturesPurple)
        }
    }
}