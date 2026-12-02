package com.sonj.silosmonitoreo

import com.sonj.silosmonitoreo.data.SilosRepository
import com.sonj.silosmonitoreo.data.api.MovimientosApi
import com.sonj.silosmonitoreo.data.api.Resultado
import com.sonj.silosmonitoreo.data.api.SilosApi
import com.sonj.silosmonitoreo.model.TipoMovimiento
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/** Pruebas del filtro por tipo (servidor) y del borrado de movimientos. */
class MovimientosAccionesTest {

    private val silosApi = mockk<SilosApi>()
    private val movimientosApi = mockk<MovimientosApi>()

    @Before
    fun setUp() {
        SilosRepository.silosApi = silosApi
        SilosRepository.movimientosApi = movimientosApi
        SilosRepository.limpiar()
        coEvery { silosApi.granjas() } returns Response.success(listOf(granjaDePrueba(siloDePrueba())))
    }

    @Test
    fun consultarMovimientos_envia_silo_y_tipo_al_servidor() = runTest {
        coEvery { movimientosApi.listar("s1", "ENTRADA") } returns Response.success(listOf(movimientoDePrueba()))

        val r = SilosRepository.consultarMovimientos("s1", TipoMovimiento.ENTRADA)

        assertTrue(r is Resultado.Ok)
        val lista = (r as Resultado.Ok).data
        assertEquals(1, lista.size)
        assertEquals("Silo A1", lista[0].siloNombre)
        assertEquals("Granja Uno", lista[0].granjaNombre)
        coVerify { movimientosApi.listar("s1", "ENTRADA") }
    }

    @Test
    fun consultarMovimientos_sin_filtros_no_envia_tipo() = runTest {
        coEvery { movimientosApi.listar(null, null) } returns Response.success(listOf(movimientoDePrueba()))

        val r = SilosRepository.consultarMovimientos()

        assertTrue(r is Resultado.Ok)
        coVerify { movimientosApi.listar(null, null) }
    }

    @Test
    fun consultarMovimientos_no_modifica_la_lista_global() = runTest {
        coEvery { movimientosApi.listar(null, "SALIDA") } returns Response.success(listOf(movimientoDePrueba(tipo = "SALIDA")))

        SilosRepository.consultarMovimientos(tipo = TipoMovimiento.SALIDA)

        assertEquals(0, SilosRepository.movimientos.size)
    }

    @Test
    fun consultarMovimientos_sin_conexion_devuelve_error() = runTest {
        coEvery { movimientosApi.listar(any(), any()) } throws IOException("sin red")

        val r = SilosRepository.consultarMovimientos()

        assertTrue(r is Resultado.Error)
        assertTrue((r as Resultado.Error).mensaje.contains("conectar"))
    }

    @Test
    fun eliminarMovimiento_ok_lo_quita_de_la_lista() = runTest {
        coEvery { movimientosApi.listar(any(), any()) } returns Response.success(listOf(movimientoDePrueba()))
        SilosRepository.cargarGranjas()
        SilosRepository.cargarMovimientos()
        assertEquals(1, SilosRepository.movimientos.size)
        coEvery { movimientosApi.eliminar("m1") } returns Response.success(Unit)

        val r = SilosRepository.eliminarMovimiento("m1")

        assertTrue(r is Resultado.Ok)
        assertEquals(0, SilosRepository.movimientos.size)
        coVerify { movimientosApi.eliminar("m1") }
    }

    @Test
    fun eliminarMovimiento_sin_permiso_devuelve_error_y_conserva_la_lista() = runTest {
        coEvery { movimientosApi.listar(any(), any()) } returns Response.success(listOf(movimientoDePrueba()))
        SilosRepository.cargarGranjas()
        SilosRepository.cargarMovimientos()
        coEvery { movimientosApi.eliminar("m1") } returns errorHttp<Unit>(403)

        val r = SilosRepository.eliminarMovimiento("m1")

        assertTrue(r is Resultado.Error)
        assertTrue((r as Resultado.Error).mensaje.contains("permisos"))
        assertEquals(1, SilosRepository.movimientos.size)
    }
}
