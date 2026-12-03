package com.brightfutures.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
val BrightFuturesPink = Color(0xFFE6007E) // Un rosa/rojo vibrante (estimado)
val BrightFuturesPurple = Color(0xFF3A1C71) // Un morado/azul oscuro (estimado)
val ButtonGoldStart = Color(0xFFD4AF37) // Oro inicio (estimado)
val ButtonGoldEnd = Color(0xFFA88B2D) // Oro fin (estimado)
val CardBackground = Color(0x33FFFFFF) // Blanco semi-transparente para la tarjeta



// Un degradado dorado moderno y elegante
val ElegantGoldStart = Color(0xFFF7D18B)
val ElegantGoldEnd = Color(0xFFDDAA55)

// El texto para poner sobre el dorado (un marrón oscuro)
val ButtonTextDark = Color(0xFF42320B)

// El Brush (pincel) que usaremos en los botones
val ElegantGoldBrush = Brush.horizontalGradient(
    colors = listOf(ElegantGoldStart, ElegantGoldEnd)
)
// --- Fin de la adición ---