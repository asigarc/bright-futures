package com.brightfutures.ui.screens.register

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.components.GradientButton
import com.brightfutures.ui.theme.*

/**
 * Pantalla de registro de nuevos alumnos (rol "alumno").
 * Permite introducir nombre de usuario y contraseña para crear la cuenta.
 *
 * @param uiState El estado de la UI ([com.brightfutures.viewmodel.UIState.UsuarioUiState]) con las credenciales introducidas.
 * @param onNombreChange Callback al cambiar el nombre de usuario.
 * @param onContraseñaChange Callback al cambiar la contraseña.
 * @param onRegisterClick Callback para iniciar el registro, pasando el rol ("alumno").
 * @param onBackClick Callback para volver a la pantalla anterior.
 */
@Composable
fun RegisterScreen(
    uiState: com.brightfutures.viewmodel.UIState.UsuarioUiState,
    onNombreChange: (String) -> Unit,
    onContraseñaChange: (String) -> Unit,
    onRegisterClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(BrightFuturesPink, BrightFuturesPurple)
    )

    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.85f)
                .background(
                    color = CardBackground,
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(vertical = 32.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {

            Text(
                text = "CREAR CUENTA",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.LightGray,
                    focusedLabelColor = Color.White,
                    unfocusedLabelColor = Color.LightGray,
                    cursorColor = Color.White
                )

                OutlinedTextField(
                    value = uiState.nombre,
                    onValueChange = { onNombreChange(it) },
                    label = { Text("Nombre de usuario")},
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(0.85f),
                    colors = textFieldColors
                )

                OutlinedTextField(
                    value = uiState.contraseña,
                    onValueChange = { onContraseñaChange(it) },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(0.85f),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (passwordVisible)
                            Icons.Filled.Visibility
                        else Icons.Filled.VisibilityOff

                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = "Toggle Password Visibility")

                        }
                    },

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.LightGray,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.LightGray,
                        cursorColor = Color.White,
                        focusedTrailingIconColor = Color.White,
                        unfocusedTrailingIconColor = Color.LightGray
                    )
                )
            }

            val buttonBrush = Brush.horizontalGradient(
                colors = listOf(ButtonGoldStart, ButtonGoldEnd)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GradientButton(
                    text = "REGISTRARSE",
                    onClick = { onRegisterClick("alumno") }
                )

                GradientButton(
                    text = "VOLVER",
                    onClick = onBackClick
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegisterScreenPreview() {
    BRIGHTFUTURESTheme {
        RegisterScreen(
            uiState = com.brightfutures.viewmodel.UIState.UsuarioUiState(),
            onNombreChange = {},
            onContraseñaChange = {},
            onRegisterClick = {},
            onBackClick = {}
        )
    }
}