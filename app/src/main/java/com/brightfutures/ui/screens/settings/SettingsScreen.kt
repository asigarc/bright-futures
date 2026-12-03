package com.brightfutures.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightfutures.ui.theme.BrightFuturesPurple
import com.brightfutures.viewmodel.SettingsViewModel

/**
 * Pantalla de Configuración de Accesibilidad y Apariencia.
 * Permite al usuario ajustar el tamaño de fuente, activar/desactivar el lector de texto (TTS),
 * y cambiar otras opciones de accesibilidad y feedback.
 *
 * @param viewModel [SettingsViewModel] para manejar los cambios de estado de la configuración.
 * @param onCloseClick Callback para cerrar la pantalla de ajustes y volver a la vista anterior.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onCloseClick: () -> Unit
) {
    val backgroundColor = Color(0xFF9FA0C3)

    Scaffold(
        containerColor = backgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = { },
                navigationIcon = { },
                actions = {
                    IconButton(onClick = onCloseClick) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Color.Black,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "AJUSTES",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Text(
                text = "Tamaño de fuente",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.Start)
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { if (viewModel.textSize.value > 0.5f) viewModel.onTextSizeChange(viewModel.textSize.value - 0.1f) },
                    modifier = Modifier.clip(CircleShape).background(Color.Black)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Disminuir", tint = Color.White)
                }

                Slider(
                    value = viewModel.textSize.value,
                    onValueChange = { viewModel.onTextSizeChange(it) },
                    valueRange = 0.5f..1.5f,
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.Black,
                        activeTrackColor = Color.Black,
                        inactiveTrackColor = Color.Gray
                    )
                )

                IconButton(
                    onClick = { if (viewModel.textSize.value < 1.5f) viewModel.onTextSizeChange(viewModel.textSize.value + 0.1f) },
                    modifier = Modifier.clip(CircleShape).background(Color.Black)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Aumentar", tint = Color.White)
                }
            }

            Text(
                text = "Texto de ejemplo",
                fontSize = (16 * viewModel.textSize.value).sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            SettingsSwitchRow("Modo oscuro/ Alto contraste", viewModel.isDarkMode.value) { viewModel.toggleDarkMode(it) }
            SettingsSwitchRow("Espaciado del texto", viewModel.isTextSpacing.value) { viewModel.toggleTextSpacing(it) }
            SettingsSwitchRow("Tipografía amigable", viewModel.isFriendlyFont.value) { viewModel.toggleFriendlyFont(it) }
            SettingsSwitchRow("Lector de texto (TTS)", viewModel.isTtsEnabled.value) { viewModel.toggleTts(it) }
            SettingsSwitchRow("Vibración", viewModel.isVibration.value) { viewModel.toggleVibration(it) }
            SettingsSwitchRow("Sonido", viewModel.isSound.value) { viewModel.toggleSound(it) }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/**
 * Componente reutilizable para un Switch en la pantalla de Ajustes.
 */
@Composable
fun SettingsSwitchRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BrightFuturesPurple,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.Gray
            )
        )
    }
}