package com.brightfutures.ui.screens.opcionesprofesora

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.screens.register.RegisterScreen
import com.brightfutures.ui.theme.*

/**
 * Pantalla para que un profesor pueda añadir un nuevo código de clase.
 *
 * @param onCodeChange Callback que se dispara al cambiar el código de clase introducido.
 * @param onSaveClick Callback para guardar el nuevo código de clase.
 * @param onBackClick Callback para volver a la pantalla anterior (opciones de profesora).
 */
@Composable
fun AddClassCodeScreen(
    onCodeChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var classCode by remember { mutableStateOf("") }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(
                    color = CardBackground,
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            Text(
                text = "Añadir Código de Clase",
                color = Color.White,
                fontSize = 24.sp
            )

            OutlinedTextField(
                value = classCode,
                onValueChange = {
                    classCode = it
                    onCodeChange(it)
                },
                label = { Text("Código de clase") },
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ButtonGoldStart, RoundedCornerShape(50))
                    .clickable { onSaveClick() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("GUARDAR", color = Color.White, fontSize = 18.sp)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ButtonGoldEnd, RoundedCornerShape(50))
                    .clickable { onBackClick() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("VOLVER", color = Color.White, fontSize = 18.sp)
            }
        }
    }
}

