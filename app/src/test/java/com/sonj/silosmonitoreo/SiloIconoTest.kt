package com.sonj.silosmonitoreo

import com.sonj.silosmonitoreo.model.Silo
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SiloIconoTest {
    private fun icono(grano: String) = Silo("1", "Silo", 50, tipoGrano = grano).iconoGrano

    @Test
    fun cadaGranoConocidoTieneIconoPropio() {
        val generico = icono("Otro")
        listOf("Maiz", "Soya", "Soja", "Trigo", "Girasol", "Cebada", "Sorgo", "Maiz blanco")
            .forEach { assertNotEquals(it, generico, icono(it)) }
    }
}
