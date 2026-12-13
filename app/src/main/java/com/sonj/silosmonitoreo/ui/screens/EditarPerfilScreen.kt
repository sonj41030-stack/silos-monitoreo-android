package com.sonj.silosmonitoreo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonj.silosmonitoreo.ui.components.CampoContrasena
import com.sonj.silosmonitoreo.ui.components.CampoFormulario
import com.sonj.silosmonitoreo.ui.components.MensajeFormulario
import com.sonj.silosmonitoreo.ui.viewmodel.EditarPerfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPerfilScreen(
    onVolver: () -> Unit,
    viewModel: EditarPerfilViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.inicializar() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar perfil") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // ── Datos personales ──
            Text(
                text = "Datos personales",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))

            // El correo identifica la cuenta y no se puede cambiar
            CampoFormulario(
                valor = estado.email,
                onCambio = {},
                etiqueta = "Correo (no editable)",
                error = null,
                habilitado = false
            )
            Spacer(Modifier.height(4.dp))
            CampoFormulario(
                valor = estado.nombre,
                onCambio = viewModel::onNombreCambiado,
                etiqueta = "Nombre completo",
                error = estado.errorNombre
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Fecha de nacimiento (mayor de 18 años)",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoFecha("Día", estado.dia, estado.errorFecha != null, viewModel::onDiaCambiado, Modifier.weight(1f))
                CampoFecha("Mes", estado.mes, estado.errorFecha != null, viewModel::onMesCambiado, Modifier.weight(1f))
                CampoFecha("Año", estado.anio, estado.errorFecha != null, viewModel::onAnioCambiado, Modifier.weight(1.5f))
            }
            MensajeFormulario(estado.errorFecha, esError = true)

            MensajeFormulario(estado.mensajePerfilError, esError = true)
            MensajeFormulario(estado.mensajePerfilOk, esError = false)

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { viewModel.guardarPerfil(context.applicationContext) },
                enabled = !estado.guardandoPerfil,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (estado.guardandoPerfil) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                } else {
                    Text("Guardar cambios")
                }
            }

            Spacer(Modifier.height(28.dp))
            HorizontalDivider()
            Spacer(Modifier.height(20.dp))

            // ── Cambio de contraseña ──
            Text(
                text = "Cambiar contraseña",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            CampoContrasena(
                valor = estado.contrasenaActual,
                onCambio = viewModel::onContrasenaActualCambiada,
                etiqueta = "Contraseña actual",
                error = estado.errorActual
            )
            Spacer(Modifier.height(4.dp))
            CampoContrasena(
                valor = estado.contrasenaNueva,
                onCambio = viewModel::onContrasenaNuevaCambiada,
                etiqueta = "Nueva contraseña (mín. 6 caracteres)",
                error = estado.errorNueva
            )
            Spacer(Modifier.height(4.dp))
            CampoContrasena(
                valor = estado.confirmacion,
                onCambio = viewModel::onConfirmacionCambiada,
                etiqueta = "Repite la nueva contraseña",
                error = estado.errorConfirmacion,
                imeAction = ImeAction.Done
            )

            MensajeFormulario(estado.mensajeClaveError, esError = true)
            MensajeFormulario(estado.mensajeClaveOk, esError = false)

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = viewModel::cambiarContrasena,
                enabled = !estado.cambiandoClave,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (estado.cambiandoClave) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Cambiar contraseña")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CampoFecha(
    etiqueta: String,
    valor: String,
    hayError: Boolean,
    onCambio: (String) -> Unit,
    modifier: Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = hayError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}
