package com.sonj.silosmonitoreo

import com.sonj.silosmonitoreo.model.RolUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolUsuarioTest {

    @Test
    fun hayCuatroRoles() {
        assertEquals(4, RolUsuario.entries.size)
        assertEquals("Supervisor", RolUsuario.SUPERVISOR.etiqueta)
    }

    @Test
    fun supervisorEsSoloLectura() {
        assertFalse(RolUsuario.SUPERVISOR.puedeRegistrarMovimientos)
        assertFalse(RolUsuario.SUPERVISOR.puedeGestionarSilos)
    }

    @Test
    fun operadorYAdministradorPuedenRegistrarMovimientos() {
        assertTrue(RolUsuario.OPERADOR.puedeRegistrarMovimientos)
        assertTrue(RolUsuario.ADMINISTRADOR.puedeRegistrarMovimientos)
        assertFalse(RolUsuario.JEFATURA.puedeRegistrarMovimientos)
    }

    @Test
    fun soloAdministradorGestionaSilos() {
        assertTrue(RolUsuario.ADMINISTRADOR.puedeGestionarSilos)
        assertFalse(RolUsuario.OPERADOR.puedeGestionarSilos)
        assertFalse(RolUsuario.JEFATURA.puedeGestionarSilos)
    }

    @Test
    fun supervisorSeConvierteDesdeTextoDelServidor() {
        assertEquals(RolUsuario.SUPERVISOR, RolUsuario.valueOf("SUPERVISOR"))
    }
}
