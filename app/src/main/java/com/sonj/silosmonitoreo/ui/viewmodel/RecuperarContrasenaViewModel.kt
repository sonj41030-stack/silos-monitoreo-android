package com.sonj.silosmonitoreo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sonj.silosmonitoreo.data.api.Resultado
import com.sonj.silosmonitoreo.data.auth.AuthRepository
import com.sonj.silosmonitoreo.data.auth.ValidadorCuenta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Pasos de la pantalla "Recuperar contraseña". */
enum class PasoRecuperacion { SOLICITAR_CODIGO, NUEVA_CONTRASENA, LISTO }

data class RecuperarUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.SOLICITAR_CODIGO,
    val email: String = "",
    val codigo: String = "",
    val nuevaContrasena: String = "",
    val confirmacion: String = "",
    val errorEmail: String? = null,
    val errorCodigo: String? = null,
    val errorContrasena: String? = null,
    val errorConfirmacion: String? = null,
    val mensajeError: String? = null,
    val mensajeInfo: String? = null,
    /** Modo académico: el servidor devuelve el código porque no envía correos. */
    val codigoDemo: String? = null,
    val cargando: Boolean = false
)

class RecuperarContrasenaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarUiState())
    val uiState: StateFlow<RecuperarUiState> = _uiState.asStateFlow()

    fun onEmailCambiado(valor: String) = _uiState.update {
        it.copy(email = valor, errorEmail = null, mensajeError = null)
    }

    fun onCodigoCambiado(valor: String) = _uiState.update {
        // Solo dígitos y máximo 6
        val limpio = valor.filter { c -> c.isDigit() }.take(6)
        it.copy(codigo = limpio, errorCodigo = null, mensajeError = null)
    }

    fun onContrasenaCambiada(valor: String) = _uiState.update {
        it.copy(
            nuevaContrasena = valor,
            errorContrasena = if (valor.isEmpty()) null else ValidadorCuenta.errorContrasena(valor),
            errorConfirmacion = if (it.confirmacion.isEmpty()) null
            else ValidadorCuenta.errorConfirmacion(valor, it.confirmacion),
            mensajeError = null
        )
    }

    fun onConfirmacionCambiada(valor: String) = _uiState.update {
        it.copy(
            confirmacion = valor,
            errorConfirmacion = if (valor.isEmpty()) null
            else ValidadorCuenta.errorConfirmacion(it.nuevaContrasena, valor),
            mensajeError = null
        )
    }

    /** Rellena el campo de código con el que entregó el servidor (modo académico). */
    fun usarCodigoDemo() {
        val demo = _uiState.value.codigoDemo ?: return
        onCodigoCambiado(demo)
    }

    fun volverAPedirCodigo() = _uiState.update {
        it.copy(
            paso = PasoRecuperacion.SOLICITAR_CODIGO,
            codigo = "",
            codigoDemo = null,
            mensajeError = null,
            mensajeInfo = null
        )
    }

    /** Paso 1: valida el correo y pide el código al servidor. */
    fun solicitarCodigo() {
        val estado = _uiState.value
        if (estado.cargando) return
        val errEmail = ValidadorCuenta.errorEmail(estado.email)
        if (errEmail != null) {
            _uiState.update { it.copy(errorEmail = errEmail) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            when (val r = AuthRepository.solicitarRecuperacion(estado.email)) {
                is Resultado.Ok -> _uiState.update {
                    it.copy(
                        cargando = false,
                        paso = PasoRecuperacion.NUEVA_CONTRASENA,
                        mensajeInfo = r.data.mensaje,
                        codigoDemo = r.data.codigo
                    )
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(cargando = false, mensajeError = r.mensaje)
                }
            }
        }
    }

    /** Paso 2: valida código y contraseña nueva, y la cambia. */
    fun restablecer() {
        val e = _uiState.value
        if (e.cargando) return
        val errCodigo = ValidadorCuenta.errorCodigo(e.codigo)
        val errContrasena = ValidadorCuenta.errorContrasena(e.nuevaContrasena)
        val errConfirmacion = ValidadorCuenta.errorConfirmacion(e.nuevaContrasena, e.confirmacion)
        if (errCodigo != null || errContrasena != null || errConfirmacion != null) {
            _uiState.update {
                it.copy(
                    errorCodigo = errCodigo,
                    errorContrasena = errContrasena,
                    errorConfirmacion = errConfirmacion,
                    mensajeError = "Revisa los campos marcados en rojo."
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            when (val r = AuthRepository.restablecerContrasena(e.email, e.codigo, e.nuevaContrasena)) {
                is Resultado.Ok -> _uiState.update {
                    it.copy(
                        cargando = false,
                        paso = PasoRecuperacion.LISTO,
                        mensajeInfo = r.data.mensaje,
                        codigoDemo = null,
                        nuevaContrasena = "",
                        confirmacion = ""
                    )
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(cargando = false, mensajeError = r.mensaje)
                }
            }
        }
    }
}
