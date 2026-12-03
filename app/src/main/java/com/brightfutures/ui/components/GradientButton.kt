package com.brightfutures.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.theme.ElegantGoldBrush // Importamos el nuevo Brush
import com.brightfutures.ui.theme.ButtonTextDark     // Importamos el nuevo color de texto

/**
 * Un botón personalizado que usa el degradado dorado de la app.
 */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            // Usamos fillMaxWidth(0.7f) como en tu RegisterScreen
            .fillMaxWidth(0.7f)
            // Usamos el Brush importado del tema
            .background(ElegantGoldBrush, shape = RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            // Usamos el color de texto oscuro
            color = ButtonTextDark,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}