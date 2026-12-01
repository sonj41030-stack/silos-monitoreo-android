package com.sonj.silosmonitoreo.data

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.sonj.silosmonitoreo.model.EstiloTipografia
import com.sonj.silosmonitoreo.model.MensajeChat
import com.sonj.silosmonitoreo.model.RolUsuario
import com.sonj.silosmonitoreo.model.TamanoFuente
import java.io.File
import java.time.LocalDateTime
import java.util.UUID

/**
 * Preferencias de la app. Los valores viven en estados de Compose (la UI se actualiza sola)
 * y cada cambio se guarda en SharedPreferences, así sobreviven al cierre de la app.
 * Hay que llamar a [iniciar] una vez (MainActivity.onCreate) para cargar lo guardado.
 */
object PreferenciasManager {
    private const val ARCHIVO = "preferencias_silos"
    private const val ARCHIVO_FOTO = "foto_perfil.png"
    private const val K_MODO = "modo_oscuro"
    private const val K_TAMANO = "tamano_fuente"
    private const val K_ESTILO = "estilo_tipografia"
    private const val K_SONIDO = "alertas_sonoras"
    private const val K_VIBRACION = "vibracion"
    private const val K_COLOR_CRITICO = "color_critico"
    private const val K_COLOR_ADVERTENCIA = "color_advertencia"
    private const val K_UMBRAL = "umbral_critico"

    private val COLOR_CRITICO_DEFECTO = Color(0xFFD64545)
    private val COLOR_ADVERTENCIA_DEFECTO = Color(0xFFE5A100)

    private var prefs: SharedPreferences? = null
    private var carpetaArchivos: File? = null

    private var _modoOscuroManual by mutableStateOf<Boolean?>(null)
    private var _tamanoFuente by mutableStateOf(TamanoFuente.NORMAL)
    private var _estiloTipografia by mutableStateOf(EstiloTipografia.MODERNA)
    private var _alertasSonoras by mutableStateOf(true)
    private var _vibracionActiva by mutableStateOf(true)
    private var _fotoPerfilBitmap by mutableStateOf<Bitmap?>(null)
    private var _colorCritico by mutableStateOf(COLOR_CRITICO_DEFECTO)
    private var _colorAdvertencia by mutableStateOf(COLOR_ADVERTENCIA_DEFECTO)
    private var _umbralCritico by mutableFloatStateOf(15f)

    // null = Automático / Sistema, true = Oscuro, false = Claro
    var modoOscuroManual: Boolean?
        get() = _modoOscuroManual
        set(valor) {
            _modoOscuroManual = valor
            editar { if (valor == null) remove(K_MODO) else putBoolean(K_MODO, valor) }
        }

    var tamanoFuente: TamanoFuente
        get() = _tamanoFuente
        set(valor) {
            _tamanoFuente = valor
            editar { putString(K_TAMANO, valor.name) }
        }

    var estiloTipografia: EstiloTipografia
        get() = _estiloTipografia
        set(valor) {
            _estiloTipografia = valor
            editar { putString(K_ESTILO, valor.name) }
        }

    var alertasSonoras: Boolean
        get() = _alertasSonoras
        set(valor) {
            _alertasSonoras = valor
            editar { putBoolean(K_SONIDO, valor) }
        }

    var vibracionActiva: Boolean
        get() = _vibracionActiva
        set(valor) {
            _vibracionActiva = valor
            editar { putBoolean(K_VIBRACION, valor) }
        }

    // Foto de perfil (cámara o galería). Se guarda como archivo PNG en el almacenamiento privado.
    var fotoPerfilBitmap: Bitmap?
        get() = _fotoPerfilBitmap
        set(valor) {
            _fotoPerfilBitmap = valor
            guardarFoto(valor)
        }

    // ── Configuraciones EXCLUSIVAS de JEFATURA ──
    // Color personalizado de alerta crítica (por defecto rojo industrial 0xFFD64545)
    var colorCriticoPersonalizado: Color
        get() = _colorCritico
        set(valor) {
            _colorCritico = valor
            editar { putInt(K_COLOR_CRITICO, valor.toArgb()) }
        }

    // Color personalizado de advertencia (por defecto amarillo/ámbar 0xFFE5A100)
    var colorAdvertenciaPersonalizado: Color
        get() = _colorAdvertencia
        set(valor) {
            _colorAdvertencia = valor
            editar { putInt(K_COLOR_ADVERTENCIA, valor.toArgb()) }
        }

    // Umbral de stock crítico en porcentaje (por defecto 15%)
    var umbralCriticoPorcentaje: Float
        get() = _umbralCritico
        set(valor) {
            _umbralCritico = valor
            editar { putFloat(K_UMBRAL, valor) }
        }

    /** Carga lo guardado en disco. Llamar una sola vez al abrir la app. */
    fun iniciar(context: Context) {
        if (prefs != null) return
        val app = context.applicationContext
        val p = app.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        prefs = p
        carpetaArchivos = app.filesDir

        _modoOscuroManual = if (p.contains(K_MODO)) p.getBoolean(K_MODO, false) else null
        _tamanoFuente = TamanoFuente.entries.firstOrNull { it.name == p.getString(K_TAMANO, null) }
            ?: TamanoFuente.NORMAL
        _estiloTipografia = EstiloTipografia.entries.firstOrNull { it.name == p.getString(K_ESTILO, null) }
            ?: EstiloTipografia.MODERNA
        _alertasSonoras = p.getBoolean(K_SONIDO, true)
        _vibracionActiva = p.getBoolean(K_VIBRACION, true)
        _colorCritico = if (p.contains(K_COLOR_CRITICO)) Color(p.getInt(K_COLOR_CRITICO, 0)) else COLOR_CRITICO_DEFECTO
        _colorAdvertencia = if (p.contains(K_COLOR_ADVERTENCIA)) Color(p.getInt(K_COLOR_ADVERTENCIA, 0)) else COLOR_ADVERTENCIA_DEFECTO
        _umbralCritico = p.getFloat(K_UMBRAL, 15f)

        val archivoFoto = File(app.filesDir, ARCHIVO_FOTO)
        if (archivoFoto.exists()) {
            _fotoPerfilBitmap = BitmapFactory.decodeFile(archivoFoto.absolutePath)
        }
    }

    private fun editar(cambio: SharedPreferences.Editor.() -> Unit) {
        prefs?.edit()?.apply(cambio)?.apply()
    }

    private fun guardarFoto(bitmap: Bitmap?) {
        val carpeta = carpetaArchivos ?: return
        val archivo = File(carpeta, ARCHIVO_FOTO)
        try {
            if (bitmap == null) {
                archivo.delete()
            } else {
                archivo.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        } catch (e: Exception) {
            // Si no se puede guardar, la foto sigue en memoria durante la sesión.
        }
    }
}

object ChatRepository {
    val mensajes = mutableStateListOf<MensajeChat>().apply {
        add(
            MensajeChat(
                id = "c1",
                remitenteNombre = "Carlos Operador",
                remitenteRol = RolUsuario.OPERADOR,
                mensaje = "Recepción de 30 Tn de maíz en Planta Tarapacá completada sin incidentes.",
                fechaHora = LocalDateTime.now().minusMinutes(45),
                esUrgente = false
            )
        )
        add(
            MensajeChat(
                id = "c2",
                remitenteNombre = "Ana Administradora",
                remitenteRol = RolUsuario.ADMINISTRADOR,
                mensaje = "Enterada Carlos. Ya autoricé el despacho para la molienda de alimento broiler.",
                fechaHora = LocalDateTime.now().minusMinutes(30),
                esUrgente = false
            )
        )
        add(
            MensajeChat(
                id = "c3",
                remitenteNombre = "Roberto Jefe",
                remitenteRol = RolUsuario.JEFATURA,
                mensaje = "Atención todos los turnos: monitorear de cerca los silos de soya en Puangue debido a la humedad ambiente.",
                fechaHora = LocalDateTime.now().minusMinutes(12),
                esUrgente = true
            )
        )
    }

    fun enviarMensaje(remitenteNombre: String, remitenteRol: RolUsuario, texto: String, esUrgente: Boolean = false) {
        if (texto.isBlank()) return
        mensajes.add(
            MensajeChat(
                id = UUID.randomUUID().toString(),
                remitenteNombre = remitenteNombre,
                remitenteRol = remitenteRol,
                mensaje = texto.trim(),
                fechaHora = LocalDateTime.now(),
                esUrgente = esUrgente
            )
        )
    }
}
