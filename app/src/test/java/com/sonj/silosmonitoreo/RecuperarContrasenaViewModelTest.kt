package com.sonj.silosmonitoreo

import com.sonj.silosmonitoreo.data.api.AuthApi
import com.sonj.silosmonitoreo.data.api.ApiClient
import com.sonj.silosmonitoreo.data.api.MensajeApiResponse
import com.sonj.silosmonitoreo.data.api.RecuperarResponse
import com.sonj.silosmonitoreo.data.auth.AuthRepository
import com.sonj.silosmonitoreo.ui.viewmodel.PasoRecuperacion
import com.sonj.silosmonitoreo.ui.viewmodel.RecuperarContrasenaViewModel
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarContrasenaViewModelTest {

    private val api = mockk<AuthApi>()
    private lateinit var vm: RecuperarContrasenaViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        AuthRepository.authApi = api
        vm = RecuperarContrasenaViewModel()
    }

    @After
    fun tearDown() {
        AuthRepository.authApi = ApiClient.authApi
        Dispatchers.resetMain()
    }

    private fun pasarAlPaso2() {
        coEvery { api.recuperar(any()) } returns
            Response.success(RecuperarResponse(true, "Código generado.", "123456"))
        vm.onEmailCambiado("ana@silos.com")
        vm.solicitarCodigo()
    }

    @Test
    fun correo_invalido_muestra_error_y_no_llama_a_la_api() {
        vm.onEmailCambiado("sin_arroba")
        vm.solicitarCodigo()

        assertNotNull(vm.uiState.value.errorEmail)
        assertEquals(PasoRecuperacion.SOLICITAR_CODIGO, vm.uiState.value.paso)
        coVerify(exactly = 0) { api.recuperar(any()) }
    }

    @Test
    fun solicitar_codigo_ok_avanza_al_paso_2_y_guarda_el_codigo_demo() {
        pasarAlPaso2()

        assertEquals(PasoRecuperacion.NUEVA_CONTRASENA, vm.uiState.value.paso)
        assertEquals("123456", vm.uiState.value.codigoDemo)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test
    fun solicitar_codigo_con_error_de_red_muestra_mensaje() {
        coEvery { api.recuperar(any()) } throws java.io.IOException("sin red")
        vm.onEmailCambiado("ana@silos.com")
        vm.solicitarCodigo()

        assertEquals(PasoRecuperacion.SOLICITAR_CODIGO, vm.uiState.value.paso)
        assertNotNull(vm.uiState.value.mensajeError)
    }

    @Test
    fun codigo_solo_acepta_digitos_y_maximo_seis() {
        vm.onCodigoCambiado("12ab34567")
        assertEquals("123456", vm.uiState.value.codigo)
    }

    @Test
    fun usar_codigo_demo_rellena_el_campo() {
        pasarAlPaso2()
        vm.usarCodigoDemo()
        assertEquals("123456", vm.uiState.value.codigo)
    }

    @Test
    fun restablecer_con_contrasenas_distintas_no_llama_a_la_api() {
        pasarAlPaso2()
        vm.onCodigoCambiado("123456")
        vm.onContrasenaCambiada("nueva456")
        vm.onConfirmacionCambiada("otra999")
        vm.restablecer()

        assertNotNull(vm.uiState.value.errorConfirmacion)
        assertNotNull(vm.uiState.value.mensajeError)
        coVerify(exactly = 0) { api.restablecer(any()) }
    }

    @Test
    fun restablecer_ok_termina_en_paso_listo_y_limpia_las_claves() {
        pasarAlPaso2()
        coEvery { api.restablecer(any()) } returns
            Response.success(MensajeApiResponse(true, "Contraseña restablecida."))
        vm.onCodigoCambiado("123456")
        vm.onContrasenaCambiada("nueva456")
        vm.onConfirmacionCambiada("nueva456")

        vm.restablecer()

        assertEquals(PasoRecuperacion.LISTO, vm.uiState.value.paso)
        assertEquals("", vm.uiState.value.nuevaContrasena)
        assertNull(vm.uiState.value.mensajeError)
        coVerify { api.restablecer(match { it.email == "ana@silos.com" && it.codigo == "123456" }) }
    }

    @Test
    fun restablecer_con_codigo_vencido_muestra_el_mensaje_del_servidor() {
        pasarAlPaso2()
        coEvery { api.restablecer(any()) } returns
            errorHttp(400, """{"message":"El código de recuperación es inválido o ya expiró."}""")
        vm.onCodigoCambiado("000000")
        vm.onContrasenaCambiada("nueva456")
        vm.onConfirmacionCambiada("nueva456")

        vm.restablecer()

        assertEquals(PasoRecuperacion.NUEVA_CONTRASENA, vm.uiState.value.paso)
        assertEquals("El código de recuperación es inválido o ya expiró.", vm.uiState.value.mensajeError)
    }

    @Test
    fun pedir_codigo_nuevo_vuelve_al_paso_1() {
        pasarAlPaso2()
        vm.volverAPedirCodigo()

        assertEquals(PasoRecuperacion.SOLICITAR_CODIGO, vm.uiState.value.paso)
        assertNull(vm.uiState.value.codigoDemo)
    }
}
