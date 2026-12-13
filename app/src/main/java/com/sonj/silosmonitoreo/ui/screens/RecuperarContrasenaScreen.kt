package com.sonj.silosmonitoreo.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonj.silosmonitoreo.ui.components.CampoContrasena
import com.sonj.silosmonitoreo.ui.components.CampoFormulario
import com.sonj.silosmonitoreo.ui.components.MensajeFormulario
import com.sonj.silosmonitoreo.ui.viewmodel.PasoRecuperacion
import com.sonj.silosmonitoreo.ui.viewmodel.RecuperarContrasenaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarContrasenaScreen(
    onVolver: () -> Unit,
    onListo: () -> Unit,
    viewModel: RecuperarContrasenaViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (estado.paso) {
                PasoRecuperacion.SOLICITAR_CODIGO -> {
                    Text(
                        text = "Paso 1 de 2",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Ingresa el correo de tu cuenta y te generaremos un código de 6 dígitos válido por 15 minutos.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(20.dp))

                    CampoFormulario(
                        valor = estado.email,
                        onCambio = viewModel::onEmailCambiado,
                        etiqueta = "Correo electrónico",
                        error = estado.errorEmail,
                        teclado = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    )
                    MensajeFormulario(estado.mensajeError, esError = true)

                    Spacer(Modifier.height(12.dp))
                    BotonPrincipal(
                        texto = "Enviar código",
                        cargando = estado.cargando,
                        onClick = viewModel::solicitarCodigo
                    )
                }

                PasoRecuperacion.NUEVA_CONTRASENA -> {
                    Text(
                        text = "Paso 2 de 2",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = estado.mensajeInfo ?: "Revisa tu correo e ingresa el código.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    // Modo académico: el servidor no envía correos y entrega el código en la respuesta.
                    if (estado.codigoDemo != null) {
                        Spacer(Modifier.height(12.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    text = "Modo académico: no hay servidor de correo, tu código es",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = estado.codigoDemo ?: "",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = viewModel::usarCodigoDemo) {
                                    Text("Usar este código")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    CampoFormulario(
                        valor = estado.codigo,
                        onCambio = viewModel::onCodigoCambiado,
                        etiqueta = "Código de 6 dígitos",
                        error = estado.errorCodigo,
                        teclado = KeyboardType.Number
                    )
                    Spacer(Modifier.height(4.dp))
                    CampoContrasena(
                        valor = estado.nuevaContrasena,
                        onCambio = viewModel::onContrasenaCambiada,
                        etiqueta = "Nueva contraseña (mín. 6 caracteres)",
                        error = estado.errorContrasena
                    )
                    Spacer(Modifier.height(4.dp))
                    CampoContrasena(
                        valor = estado.confirmacion,
                        onCambio = viewModel::onConfirmacionCambiada,
                        etiqueta = "Repite la nueva contraseña",
                        error = estado.errorConfirmacion,
                        imeAction = ImeAction.Done
                    )
                    MensajeFormulario(estado.mensajeError, esError = true)

                    Spacer(Modifier.height(12.dp))
                    BotonPrincipal(
                        texto = "Cambiar contraseña",
                        cargando = estado.cargando,
                        onClick = viewModel::restablecer
                    )
                    TextButton(onClick = viewModel::volverAPedirCodigo) {
                        Text("Pedir un código nuevo")
                    }
                }

                PasoRecuperacion.LISTO -> {
                    Spacer(Modifier.height(32.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Contraseña cambiada",
                        tint = Color(0xFF1E6E3E),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = estado.mensajeInfo ?: "Contraseña restablecida.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(24.dp))
                    BotonPrincipal(texto = "Volver a iniciar sesión", cargando = false, onClick = onListo)
                }
            }
        }
    }
}

@Composable
private fun BotonPrincipal(texto: String, cargando: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !cargando,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onTertiary
            )
        } else {
            Text(texto)
        }
    }
}
