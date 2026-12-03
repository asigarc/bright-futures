package com.brightfutures.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.brightfutures.R

// 1. Definimos la fuente Amigable (Asegúrate que el nombre R.font.tu_fuente coincida)
val FriendlyFontFamily = FontFamily(
    Font(R.font.opendyslexic_regular) // <--- CAMBIA ESTO POR EL NOMBRE DE TU ARCHIVO
)

// 2. Definimos la fuente por Defecto (Material usa sans-serif por defecto)
val DefaultFontFamily = FontFamily.Default

// 3. Tipografía Base (La original)
val AppTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = DefaultFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    // Puedes añadir titleLarge, labelSmall, etc. aquí si los has personalizado
)

// 4. Función mágica para cambiar la fuente de TODO
fun getTypography(isFriendly: Boolean): Typography {
    val targetFontFamily = if (isFriendly) FriendlyFontFamily else DefaultFontFamily

    return Typography(
        displayLarge = AppTypography.displayLarge.copy(fontFamily = targetFontFamily),
        displayMedium = AppTypography.displayMedium.copy(fontFamily = targetFontFamily),
        displaySmall = AppTypography.displaySmall.copy(fontFamily = targetFontFamily),
        headlineLarge = AppTypography.headlineLarge.copy(fontFamily = targetFontFamily),
        headlineMedium = AppTypography.headlineMedium.copy(fontFamily = targetFontFamily),
        headlineSmall = AppTypography.headlineSmall.copy(fontFamily = targetFontFamily),
        titleLarge = AppTypography.titleLarge.copy(fontFamily = targetFontFamily),
        titleMedium = AppTypography.titleMedium.copy(fontFamily = targetFontFamily),
        titleSmall = AppTypography.titleSmall.copy(fontFamily = targetFontFamily),
        bodyLarge = AppTypography.bodyLarge.copy(fontFamily = targetFontFamily),
        bodyMedium = AppTypography.bodyMedium.copy(fontFamily = targetFontFamily),
        bodySmall = AppTypography.bodySmall.copy(fontFamily = targetFontFamily),
        labelLarge = AppTypography.labelLarge.copy(fontFamily = targetFontFamily),
        labelMedium = AppTypography.labelMedium.copy(fontFamily = targetFontFamily),
        labelSmall = AppTypography.labelSmall.copy(fontFamily = targetFontFamily)
    )
}