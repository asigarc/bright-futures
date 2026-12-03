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
import com.brightfutures.ui.theme.*

import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import com.brightfutures.ui.components.GradientButton

/**
 * Pantalla de inicio de sesión para profesores.
 * Requiere nombre de usuario y contraseña, e incluye un enlace a la pantalla de registro
 * para nuevos profesores.
 *
 * @param uiState El estado de la UI ([com.brightfutures.viewmodel.UIState.LoginUiState]) con credenciales.
 * @param onNombreChange Callback al cambiar el nombre de usuario.
 * @param onContraseñaChange Callback al cambiar la contraseña.
 * @param onEnterClick Callback para iniciar el proceso de autenticación.
 * @param onRegisterClick Callback para navegar a la pantalla de registro de profesor.
 */
@Composable
fun LoginProfesoraScreen(
    uiState: com.brightfutures.viewmodel.UIState.LoginUiState,
    onNombreChange: (String) -> Unit,
    onContraseñaChange: (String) -> Unit,
    onEnterClick: () -> Unit,
    onRegisterClick: () -> Unit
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

            Text(
                text = "ACCESO PROFESOR/A",
                color = Color.White,
                fontSize = 12.sp,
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
                onValueChange = { onContraseñaChange(it) },
                modifier = Modifier.fillMaxWidth(0.8f),
                label = { Text("CONTRASEÑA", color = Color.White.copy(alpha = 0.8f)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = Color.White
                    )
                },
                trailingIcon = {
                    val image = if (passwordVisible)
                        Icons.Filled.Visibility
                    else Icons.Filled.VisibilityOff

                    Icon(
                        imageVector = image,
                        contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                        modifier = Modifier.clickable { passwordVisible = !passwordVisible },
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
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()
            )

            GradientButton(
                text = "ENTRAR",
                onClick = onEnterClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onRegisterClick) {
                Text(
                    text = "¿Nuevo profesor? Regístrate aquí",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}