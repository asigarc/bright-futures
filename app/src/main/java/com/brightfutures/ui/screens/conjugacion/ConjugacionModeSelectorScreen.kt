package com.brightfutures.ui.screens.conjugacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.components.BrightFuturesTopBar
import com.brightfutures.ui.theme.BrightFuturesPink
import com.brightfutures.ui.theme.BrightFuturesPurple

/**
 * Pantalla de selección del modo de juego para los ejercicios de conjugación.
 * Permite al alumno elegir entre el modo de opción múltiple (Opciones) o el modo de completar espacios (Completar).
 *
 * @param onOpcionesClick Callback que se ejecuta al seleccionar el modo de opción múltiple.
 * @param onCompletarClick Callback que se ejecuta al seleccionar el modo de completar.
 * @param onHomeClick Callback para volver a la pantalla principal (Home).
 */
@Composable
fun ConjugacionModeSelectorScreen(
    onOpcionesClick: () -> Unit,
    onCompletarClick: () -> Unit,
    onHomeClick: () -> Unit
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
                title = "MODO DE JUEGO",
                showBackButton = true,
                onBackClick = onHomeClick,
                onHomeClick = onHomeClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onOpcionesClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(8.dp)
                ) {
                    Text(
                        text = "Conjugación con Opciones\n(A, B, C, D)",
                        color = BrightFuturesPurple,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = onCompletarClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(8.dp)
                ) {
                    Text(
                        text = "Conjugación Completar\n(Escribir)",
                        color = BrightFuturesPurple,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}