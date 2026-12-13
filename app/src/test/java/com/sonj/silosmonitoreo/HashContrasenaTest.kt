package com.sonj.silosmonitoreo

import com.sonj.silosmonitoreo.data.auth.HashContrasena
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HashContrasenaTest {

    @Test
    fun el_hash_no_contiene_la_contrasena_en_claro() {
        val hash = HashContrasena.hashear("admin123")
        assertFalse(hash.contains("admin123"))
        assertTrue(HashContrasena.esHash(hash))
    }

    @Test
    fun la_misma_contrasena_genera_hashes_distintos_por_la_sal() {
        assertNotEquals(HashContrasena.hashear("clave123"), HashContrasena.hashear("clave123"))
    }

    @Test
    fun verificar_acepta_la_correcta_y_rechaza_la_incorrecta() {
        val hash = HashContrasena.hashear("supervisor123")
        assertTrue(HashContrasena.verificar("supervisor123", hash))
        assertFalse(HashContrasena.verificar("otraClave", hash))
    }

    @Test
    fun verificar_acepta_texto_plano_antiguo() {
        assertTrue(HashContrasena.verificar("123456", "123456"))
        assertFalse(HashContrasena.verificar("654321", "123456"))
    }

    @Test
    fun asegurar_no_hashea_dos_veces_ni_toca_valores_vacios() {
        val hash = HashContrasena.hashear("abc12345")
        assertEquals(hash, HashContrasena.asegurar(hash))
        assertEquals("", HashContrasena.asegurar(""))
        assertTrue(HashContrasena.esHash(HashContrasena.asegurar("abc12345")))
    }

    @Test
    fun un_hash_mal_formado_no_verifica() {
        assertFalse(HashContrasena.verificar("x", "pbkdf2\$abc"))
        assertFalse(HashContrasena.verificar("x", "pbkdf2\$10\$%%%\$%%%"))
    }
}
