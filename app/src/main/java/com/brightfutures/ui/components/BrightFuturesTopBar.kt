package com.brightfutures.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RecordVoiceOver // Icono de hablar/leer
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.theme.BRIGHTFUTURESTheme
import com.brightfutures.ui.theme.CardBackground

@Composable
fun BrightFuturesTopBar(
    title: String,
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},

    // --- NUEVOS PARÁMETROS PARA TTS ---
    isTtsEnabled: Boolean = false, // ¿Está activado en ajustes?
    onReadScreenClick: () -> Unit = {} // ¿Qué hago cuando pulsan el altavoz?
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = CardBackground.copy(alpha = 0.5f),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Filled.ArrowBack, "Volver", tint = Color.White)
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }

            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            // --- NUEVO ICONO DE LECTURA (Solo sale si TTS está activo) ---
            if (isTtsEnabled) {
                IconButton(onClick = onReadScreenClick) {
                    Icon(
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = "Leer pantalla",
                        tint = Color(0xFFFFD700) // Un color dorado para destacar
                    )
                }
            }

            IconButton(onClick = onHomeClick) {
                Icon(Icons.Filled.Home, "Inicio", tint = Color.White)
            }

            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Filled.Settings, "Ajustes", tint = Color.White)
            }
        }
    }
}

// Preview para ver el componente
@Preview(showBackground = true)
@Composable
fun BrightFuturesTopBarPreview() {
    BRIGHTFUTURESTheme {
        // Ponemos un fondo oscuro en el preview para ver el efecto
        Surface(color = Color.DarkGray) {
            Column {
                // Ejemplo de cómo se ve en una pantalla interna (con botón de atrás)
                BrightFuturesTopBar(
                    title = "Pantalla Interna",
                    showBackButton = true,
                    onBackClick = {},
                    onHomeClick = {},
                    onSettingsClick = {}
                )

                Spacer(modifier = Modifier.padding(16.dp))

                // Ejemplo de cómo se ve en una pantalla principal (sin botón de atrás)
                BrightFuturesTopBar(
                    title = "Pantalla Principal",
                    showBackButton = false,
                    onBackClick = {},
                    onHomeClick = {},
                    onSettingsClick = {}
                )
            }
        }
    }
}