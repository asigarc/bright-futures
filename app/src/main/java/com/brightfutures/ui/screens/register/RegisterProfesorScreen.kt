package com.brightfutures.ui.screens.register

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.components.GradientButton
import com.brightfutures.ui.theme.BrightFuturesPink
import com.brightfutures.ui.theme.BrightFuturesPurple
import com.brightfutures.ui.theme.CardBackground
import com.brightfutures.viewmodel.RegisterProfesorViewModel

/**
 * Pantalla para la solicitud de registro de un nuevo profesor.
 * Tras el registro, la cuenta queda pendiente de aprobación por el Administrador.
 *
 * @param viewModel [RegisterProfesorViewModel] para manejar la lógica de registro y el estado del formulario.
 * @param onBackClick Callback para volver a la pantalla anterior (Login de Profesor).
 * @param onSuccess Callback que se ejecuta tras un registro exitoso, generalmente navegando al Login.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterProfesorScreen(
    viewModel: RegisterProfesorViewModel,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val state = viewModel.uiState.value
    val context = LocalContext.current
    val gradient = Brush.verticalGradient(listOf(BrightFuturesPink, BrightFuturesPurple))

    LaunchedEffect(state.message, state.isSuccess) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearMessage()
        }
        if (state.isSuccess) {
            onSuccess()
        }
    }

    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(color = CardBackground, shape = RoundedCornerShape(32.dp))
                .padding(vertical = 32.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "SOLICITUD PROFESOR",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Tu cuenta quedará pendiente de aprobación.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            val textFieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                focusedLabelColor = Color.White,
                unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                cursorColor = Color.White,
                focusedTrailingIconColor = Color.White,
                unfocusedTrailingIconColor = Color.White.copy(alpha = 0.7f)
            )

            OutlinedTextField(
                value = state.username,
                onValueChange = { viewModel.onUsernameChange(it) },
                label = { Text("Usuario") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = Color.White) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors
            )

            OutlinedTextField(
                value = state.password,
                onValueChange = { viewModel.onPasswordChange(it) },
                label = { Text("Contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.White) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = "Toggle Password Visibility")
                    }
                },
                colors = textFieldColors
            )

            Spacer(Modifier.height(8.dp))

            GradientButton(
                text = "ENVIAR SOLICITUD",
                onClick = { viewModel.register() }
            )

            TextButton(onClick = onBackClick) {
                Text("Cancelar", color = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}