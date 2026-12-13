package com.sonj.silosmonitoreo.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sonj.silosmonitoreo.data.api.Resultado
import com.sonj.silosmonitoreo.data.auth.AuthRepository
import com.sonj.silosmonitoreo.data.auth.ValidadorCuenta
import com.sonj.silosmonitoreo.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EditarPerfilUiState(
    // Datos personales
    val email: String = "",
    val nombre: String = "",
    val dia: String = "",
    val mes: String = "",
    val anio: String = "",
    val errorNombre: String? = null,
    val errorFecha: String? = null,
    val mensajePerfilError: String? = null,
    val mensajePerfilOk: String? = null,
    val guardandoPerfil: Boolean = false,
    // Cambio de contraseña
    val contrasenaActual: String = "",
    val contrasenaNueva: String = "",
    val confirmacion: String = "",
    val errorActual: String? = null,
    val errorNueva: String? = null,
    val errorConfirmacion: String? = null,
    val mensajeClaveError: String? = null,
    val mensajeClaveOk: String? = null,
    val cambiandoClave: Boolean = false
)

class EditarPerfilViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(EditarPerfilUiState())
    val uiState: StateFlow<EditarPerfilUiState> = _uiState.asStateFlow()

    private var inicializado = false

    /** Carga los datos actuales del usuario en el formulario (una sola vez). */
    fun inicializar(usuario: Usuario? = AuthRepository.usuarioAutenticado) {
        if (inicializado) return
        inicializado = true
        if (usuario == null) return
        _uiState.update {
            it.copy(
                email = usuario.email,
                nombre = usuario.nombre,
                dia = usuario.fechaNacimiento.dayOfMonth.toString(),
                mes = usuario.fechaNacimiento.monthValue.toString(),
                anio = usuario.fechaNacimiento.year.toString()
            )
        }
    }

    // ── Datos personales ──

    fun onNombreCambiado(valor: String) = _uiState.update {
        it.copy(
            nombre = valor,
            errorNombre = ValidadorCuenta.errorNombre(valor),
            mensajePerfilError = null,
            mensajePerfilOk = null
        )
    }

    fun onDiaCambiado(valor: String) = cambiarFecha { it.copy(dia = valor.filter(Char::isDigit).take(2)) }
    fun onMesCambiado(valor: String) = cambiarFecha { it.copy(mes = valor.filter(Char::isDigit).take(2)) }
    fun onAnioCambiado(valor: String) = cambiarFecha { it.copy(anio = valor.filter(Char::isDigit).take(4)) }

    private fun cambiarFecha(transformar: (EditarPerfilUiState) -> EditarPerfilUiState) =
        _uiState.update { transformar(it).copy(errorFecha = null, mensajePerfilError = null, mensajePerfilOk = null) }

    fun guardarPerfil(context: Context) {
        val e = _uiState.value
        if (e.guardandoPerfil) return

        val errNombre = ValidadorCuenta.errorNombre(e.nombre)
        val errFecha = ValidadorCuenta.errorFechaNacimiento(e.dia, e.mes, e.anio)
        if (errNombre != null || errFecha != null) {
            _uiState.update {
                it.copy(
                    errorNombre = errNombre,
                    errorFecha = errFecha,
                    mensajePerfilError = "Revisa los campos marcados en rojo.",
                    mensajePerfilOk = null
                )
            }
            return
        }

        val fecha = LocalDate.of(e.anio.trim().toInt(), e.mes.trim().toInt(), e.dia.trim().toInt())
        viewModelScope.launch {
            _uiState.update { it.copy(guardandoPerfil = true, mensajePerfilError = null, mensajePerfilOk = null) }
            when (val r = AuthRepository.actualizarPerfil(context, e.nombre, fecha)) {
                is Resultado.Ok -> _uiState.update {
                    it.copy(
                        guardandoPerfil = false,
                        nombre = e.nombre.trim(),
                        mensajePerfilOk = "Perfil actualizado correctamente."
                    )
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(guardandoPerfil = false, mensajePerfilError = r.mensaje)
                }
            }
        }
    }

    // ── Cambio de contraseña ──

    fun onContrasenaActualCambiada(valor: String) = _uiState.update {
        it.copy(contrasenaActual = valor, errorActual = null, mensajeClaveError = null, mensajeClaveOk = null)
    }

    fun onContrasenaNuevaCambiada(valor: String) = _uiState.update {
        it.copy(
            contrasenaNueva = valor,
            errorNueva = if (valor.isEmpty()) null else ValidadorCuenta.errorContrasenaNueva(valor, it.contrasenaActual),
            errorConfirmacion = if (it.confirmacion.isEmpty()) null
            else ValidadorCuenta.errorConfirmacion(valor, it.confirmacion),
            mensajeClaveError = null,
            mensajeClaveOk = null
        )
    }

    fun onConfirmacionCambiada(valor: String) = _uiState.update {
        it.copy(
            confirmacion = valor,
            errorConfirmacion = if (valor.isEmpty()) null
            else ValidadorCuenta.errorConfirmacion(it.contrasenaNueva, valor),
            mensajeClaveError = null,
            mensajeClaveOk = null
        )
    }

    fun cambiarContrasena() {
        val e = _uiState.value
        if (e.cambiandoClave) return

        val errActual = ValidadorCuenta.errorContrasenaActual(e.contrasenaActual)
        val errNueva = ValidadorCuenta.errorContrasenaNueva(e.contrasenaNueva, e.contrasenaActual)
        val errConfirmacion = ValidadorCuenta.errorConfirmacion(e.contrasenaNueva, e.confirmacion)
        if (errActual != null || errNueva != null || errConfirmacion != null) {
            _uiState.update {
                it.copy(
                    errorActual = errActual,
                    errorNueva = errNueva,
                    errorConfirmacion = errConfirmacion,
                    mensajeClaveError = "Revisa los campos marcados en rojo.",
                    mensajeClaveOk = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cambiandoClave = true, mensajeClaveError = null, mensajeClaveOk = null) }
            when (val r = AuthRepository.cambiarContrasena(e.contrasenaActual, e.contrasenaNueva)) {
                is Resultado.Ok -> _uiState.update {
                    it.copy(
                        cambiandoClave = false,
                        contrasenaActual = "",
                        contrasenaNueva = "",
                        confirmacion = "",
                        mensajeClaveOk = r.data.mensaje
                    )
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(cambiandoClave = false, mensajeClaveError = r.mensaje)
                }
            }
        }
    }
}
