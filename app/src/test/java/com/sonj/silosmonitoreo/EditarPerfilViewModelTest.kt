package com.sonj.silosmonitoreo

import android.content.Context
import com.sonj.silosmonitoreo.data.api.ApiClient
import com.sonj.silosmonitoreo.data.api.AuthApi
import com.sonj.silosmonitoreo.data.api.MensajeApiResponse
import com.sonj.silosmonitoreo.data.api.UsuarioApiResponse
import com.sonj.silosmonitoreo.data.auth.AuthRepository
import com.sonj.silosmonitoreo.model.RolUsuario
import com.sonj.silosmonitoreo.model.Usuario
import com.sonj.silosmonitoreo.ui.viewmodel.EditarPerfilViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class EditarPerfilViewModelTest {

    private val api = mockk<AuthApi>()
    private val context = mockk<Context>(relaxed = true)
    private lateinit var vm: EditarPerfilViewModel

    private val usuario = Usuario(
        id = "u1",
        nombre = "Ana Perez",
        email = "ana@silos.com",
        contrasena = "",
        fechaNacimiento = LocalDate.of(1990, 5, 20),
        rol = RolUsuario.SUPERVISOR
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        AuthRepository.cerrarSesion()   // sin usuario en memoria: no se toca SQLite
        AuthRepository.authApi = api
        vm = EditarPerfilViewModel()
        vm.inicializar(usuario)
    }

    @After
    fun tearDown() {
        AuthRepository.authApi = ApiClient.authApi
        Dispatchers.resetMain()
    }

    @Test
    fun inicializar_carga_los_datos_del_usuario() {
        val e = vm.uiState.value
        assertEquals("Ana Perez", e.nombre)
        assertEquals("ana@silos.com", e.email)
        assertEquals("20", e.dia)
        assertEquals("5", e.mes)
        assertEquals("1990", e.anio)
    }

    @Test
    fun nombre_corto_muestra_error_y_no_llama_a_la_api() {
        vm.onNombreCambiado("Al")
        vm.guardarPerfil(context)

        assertNotNull(vm.uiState.value.errorNombre)
        assertNotNull(vm.uiState.value.mensajePerfilError)
        coVerify(exactly = 0) { api.actualizarPerfil(any()) }
    }

    @Test
    fun menor_de_edad_muestra_error_de_fecha() {
        vm.onAnioCambiado(LocalDate.now().minusYears(15).year.toString())
        vm.guardarPerfil(context)

        assertNotNull(vm.uiState.value.errorFecha)
        coVerify(exactly = 0) { api.actualizarPerfil(any()) }
    }

    @Test
    fun guardar_perfil_ok_envia_los_datos_y_muestra_exito() {
        coEvery { api.actualizarPerfil(any()) } returns Response.success(
            UsuarioApiResponse("u1", "Ana Maria Perez", "ana@silos.com", "1990-05-20", "SUPERVISOR")
        )
        vm.onNombreCambiado("Ana Maria Perez")

        vm.guardarPerfil(context)

        assertEquals("Perfil actualizado correctamente.", vm.uiState.value.mensajePerfilOk)
        assertNull(vm.uiState.value.mensajePerfilError)
        coVerify {
            api.actualizarPerfil(match { it.nombre == "Ana Maria Perez" && it.fechaNacimiento == "1990-05-20" })
        }
    }

    @Test
    fun guardar_perfil_con_error_del_servidor_muestra_el_mensaje() {
        coEvery { api.actualizarPerfil(any()) } returns
            errorHttp(400, """{"message":"Debes ser mayor de 18 años."}""")

        vm.guardarPerfil(context)

        assertEquals("Debes ser mayor de 18 años.", vm.uiState.value.mensajePerfilError)
        assertNull(vm.uiState.value.mensajePerfilOk)
    }

    @Test
    fun cambiar_contrasena_igual_a_la_actual_no_llama_a_la_api() {
        vm.onContrasenaActualCambiada("clave123")
        vm.onContrasenaNuevaCambiada("clave123")
        vm.onConfirmacionCambiada("clave123")

        vm.cambiarContrasena()

        assertNotNull(vm.uiState.value.errorNueva)
        coVerify(exactly = 0) { api.cambiarContrasena(any()) }
    }

    @Test
    fun cambiar_contrasena_ok_limpia_los_campos() {
        coEvery { api.cambiarContrasena(any()) } returns
            Response.success(MensajeApiResponse(true, "Contraseña actualizada correctamente."))
        vm.onContrasenaActualCambiada("clave123")
        vm.onContrasenaNuevaCambiada("nueva456")
        vm.onConfirmacionCambiada("nueva456")

        vm.cambiarContrasena()

        val e = vm.uiState.value
        assertEquals("Contraseña actualizada correctamente.", e.mensajeClaveOk)
        assertEquals("", e.contrasenaActual)
        assertEquals("", e.contrasenaNueva)
        assertEquals("", e.confirmacion)
    }

    @Test
    fun cambiar_contrasena_con_clave_actual_incorrecta_muestra_el_error_del_servidor() {
        coEvery { api.cambiarContrasena(any()) } returns
            errorHttp(400, """{"message":"La contraseña actual es incorrecta."}""")
        vm.onContrasenaActualCambiada("mala")
        vm.onContrasenaNuevaCambiada("nueva456")
        vm.onConfirmacionCambiada("nueva456")

        vm.cambiarContrasena()

        assertEquals("La contraseña actual es incorrecta.", vm.uiState.value.mensajeClaveError)
    }
}
