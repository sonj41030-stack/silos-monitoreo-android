package com.sonj.silosmonitoreo

import com.sonj.silosmonitoreo.data.auth.ValidadorCuenta
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RecuperarYPerfilValidadoresTest {

    @Test
    fun codigo_debe_tener_seis_digitos() {
        assertNotNull(ValidadorCuenta.errorCodigo(""))
        assertNotNull(ValidadorCuenta.errorCodigo("12345"))
        assertNotNull(ValidadorCuenta.errorCodigo("1234567"))
        assertNotNull(ValidadorCuenta.errorCodigo("12a456"))
        assertNull(ValidadorCuenta.errorCodigo("123456"))
        assertNull(ValidadorCuenta.errorCodigo(" 004512 "))
    }

    @Test
    fun confirmacion_debe_coincidir() {
        assertNotNull(ValidadorCuenta.errorConfirmacion("clave123", ""))
        assertNotNull(ValidadorCuenta.errorConfirmacion("clave123", "clave124"))
        assertNull(ValidadorCuenta.errorConfirmacion("clave123", "clave123"))
    }

    @Test
    fun contrasena_actual_obligatoria() {
        assertNotNull(ValidadorCuenta.errorContrasenaActual(""))
        assertNotNull(ValidadorCuenta.errorContrasenaActual("   "))
        assertNull(ValidadorCuenta.errorContrasenaActual("admin123"))
    }

    @Test
    fun contrasena_nueva_minimo_seis_y_distinta_a_la_actual() {
        assertNotNull(ValidadorCuenta.errorContrasenaNueva("abc", "admin123"))
        assertNotNull(ValidadorCuenta.errorContrasenaNueva("admin123", "admin123"))
        assertNull(ValidadorCuenta.errorContrasenaNueva("nueva456", "admin123"))
    }

    @Test
    fun nombre_no_puede_superar_120_caracteres() {
        assertNotNull(ValidadorCuenta.errorNombre("a".repeat(121)))
        assertNull(ValidadorCuenta.errorNombre("a".repeat(120)))
    }
}
