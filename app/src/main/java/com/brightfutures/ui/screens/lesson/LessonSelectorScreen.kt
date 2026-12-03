package com.brightfutures.ui.screens.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.theme.BrightFuturesPink
import com.brightfutures.ui.theme.BrightFuturesPurple
import com.brightfutures.viewmodel.SettingsViewModel

/**
 * Pantalla genérica de selección de lección.
 * Muestra una lista de lecciones disponibles (temas) como botones interactivos.
 *
 * @param lessons Lista de nombres de las lecciones (Strings) disponibles para seleccionar.
 * @param settingsViewModel [SettingsViewModel] para acceder a configuraciones de la aplicación.
 * @param onHomeClick Callback para volver a la pantalla principal.
 * @param onSettingsClick Callback para ir a la pantalla de Ajustes.
 * @param onLessonSelected Callback que se ejecuta al seleccionar una lección, pasando el nombre de la lección.
 */
@Composable
fun LessonSelectScreen(
    lessons: List<String>,
    settingsViewModel: SettingsViewModel,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLessonSelected: (String) -> Unit
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    Box(
        modifier = Modifier.fillMaxSize().background(backgroundBrush).systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                            onClick = { onLessonSelected(lessonName) },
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