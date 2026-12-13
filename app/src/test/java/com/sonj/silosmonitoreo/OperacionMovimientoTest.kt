package com.sonj.silosmonitoreo

import com.sonj.silosmonitoreo.model.OperacionEntrada
import com.sonj.silosmonitoreo.model.OperacionMovimiento
import com.sonj.silosmonitoreo.model.OperacionSalida
import com.sonj.silosmonitoreo.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** Prueba de la jerarquía OperacionMovimiento: herencia y polimorfismo. */
class OperacionMovimientoTest {

    @Test
    fun la_fabrica_devuelve_la_subclase_correcta() {
        assertSame(OperacionEntrada, OperacionMovimiento.de(TipoMovimiento.ENTRADA))
        assertSame(OperacionSalida, OperacionMovimiento.de(TipoMovimiento.SALIDA))
    }

    @Test
    fun las_subclases_son_del_tipo_base() {
        val operaciones: List<OperacionMovimiento> = listOf(OperacionEntrada, OperacionSalida)
        assertTrue(operaciones.all { it is OperacionMovimiento })
    }

    @Test
    fun mismo_metodo_resultados_distintos_segun_la_subclase() {
        // Polimorfismo: se llama igual a stockResultante() y cada subclase aplica su signo
        val operaciones = listOf<OperacionMovimiento>(OperacionEntrada, OperacionSalida)
        val resultados = operaciones.map { it.stockResultante(stockActualTn = 50, cantidadTn = 10) }
        assertEquals(listOf(60, 40), resultados)
    }

    @Test
    fun entrada_falla_si_no_cabe() {
        assertNotNull(OperacionEntrada.errorDeStock(stockActualTn = 95, capacidadTn = 100, cantidadTn = 10))
        assertNull(OperacionEntrada.errorDeStock(stockActualTn = 90, capacidadTn = 100, cantidadTn = 10))
    }

    @Test
    fun salida_falla_si_no_hay_stock() {
        assertNotNull(OperacionSalida.errorDeStock(stockActualTn = 5, capacidadTn = 100, cantidadTn = 10))
        assertNull(OperacionSalida.errorDeStock(stockActualTn = 10, capacidadTn = 100, cantidadTn = 10))
    }

    @Test
    fun la_inversa_de_entrada_es_salida_y_viceversa() {
        assertEquals(TipoMovimiento.SALIDA, OperacionEntrada.inversa().tipo)
        assertEquals(TipoMovimiento.ENTRADA, OperacionSalida.inversa().tipo)
    }

    @Test
    fun aplicar_una_operacion_y_su_inversa_deja_el_stock_igual() {
        val op = OperacionEntrada
        val despues = op.stockResultante(40, 15)
        assertEquals(40, op.inversa().stockResultante(despues, 15))
    }

    @Test
    fun el_resumen_usa_el_verbo_de_cada_subclase() {
        assertEquals("Carga de 20 Tn en Silo A1", OperacionEntrada.resumen(20, "Silo A1"))
        assertEquals("Descarga de 20 Tn en Silo A1", OperacionSalida.resumen(20, "Silo A1"))
    }
}
