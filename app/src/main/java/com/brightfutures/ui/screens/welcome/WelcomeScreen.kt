package com.brightfutures.ui.screens.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
 * Pantalla de bienvenida, primer punto de interacción del usuario.
 * Permite seleccionar el tipo de acceso (Alumno o Profesor) y la opción de registro.
 *
 * @param onStudentLoginClick Callback para navegar al Login de Alumnos.
 * @param onTeacherLoginClick Callback para navegar al Login de Profesores.
 * @param onRegisterClick Callback para navegar a la pantalla de Registro de Alumnos.
 */
@Composable
fun WelcomeScreen(
    onStudentLoginClick: () -> Unit = {},
    onTeacherLoginClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {}
) {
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

            Text(
                text = "LEARN, JOUER Y APRENDER",
                color = Color.White,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                GradientButton(
                    text = "INICIAR SESIÓN ALUMNO",
                    onClick = onStudentLoginClick,
                    modifier = Modifier.fillMaxWidth(0.85f)
                )

                GradientButton(
                    text = "INICIAR SESIÓN PROFESOR/A",
                    onClick = onTeacherLoginClick,
                    modifier = Modifier.fillMaxWidth(0.85f)
                )

                GradientButton(
                    text = "REGISTRARSE",
                    onClick = onRegisterClick,
                    modifier = Modifier.fillMaxWidth(0.85f)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WelcomeScreenPreview() {
    BRIGHTFUTURESTheme {
        WelcomeScreen()
    }
}