package com.brightfutures.ui.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.R
import com.brightfutures.ui.components.GradientButton
import com.brightfutures.ui.theme.*

/**
 * Pantalla de inicio de sesión para los alumnos.
 * Requiere el nombre de usuario y el código de la clase para acceder.
 *
 * @param uiState El estado de la UI ([com.brightfutures.viewmodel.UIState.LoginUiState]) que contiene
 * el nombre de usuario y el código de clase introducidos.
 * @param onNombreChange Callback que se dispara al cambiar el nombre de usuario.
 * @param onCodigoChange Callback que se dispara al cambiar el código de clase.
 * @param onEnterClick Callback para iniciar el proceso de autenticación.
 */
@Composable
fun LoginScreen(
    uiState: com.brightfutures.viewmodel.UIState.LoginUiState,
    onNombreChange: (String) -> Unit,
    onCodigoChange: (String) -> Unit,
    onEnterClick: () -> Unit
) {

    var username by remember { mutableStateOf("") }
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
                .fillMaxHeight(0.85f)
                .background(
                    color = CardBackground,
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(vertical = 32.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {

            Image(
                painter = painterResource(id = R.drawable.logo_colegio),
                contentDescription = "Logo del Colegio",
                modifier = Modifier.size(120.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                text = "BRIGHT FUTURES FONÉTICA",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "COLEGIO RÉAL DE HUELGAS DE VALLADOLID",
                color = Color.White,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                value = uiState.username,
                onValueChange = { onNombreChange(it) },
                modifier = Modifier.fillMaxWidth(0.8f),
                label = { Text("NOMBRE DE USUARIO", color = Color.White.copy(alpha = 0.8f)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = Color.White
                    )
                },
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                ),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.classCode,
                onValueChange = { onCodigoChange(it) },
                modifier = Modifier.fillMaxWidth(0.8f),
                label = { Text("CÓDIGO DE CLASE", color = Color.White.copy(alpha = 0.8f)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = Color.White
                    )
                },
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                ),
                singleLine = true
            )

            GradientButton(
                text = "ENTRAR",
                onClick = onEnterClick
            )
        }
    }
}


