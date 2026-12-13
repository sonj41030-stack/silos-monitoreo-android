package com.sonj.silosmonitoreo.data.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hash de contraseñas para la base SQLite local (nunca se guardan en texto plano).
 *
 * Formato guardado: `pbkdf2$<iteraciones>$<sal en Base64>$<hash en Base64>`
 * Algoritmo: PBKDF2 con HMAC-SHA256 y una sal aleatoria distinta por contraseña.
 */
object HashContrasena {

    private const val PREFIJO = "pbkdf2"
    private const val SEP = "\$"
    private const val ITERACIONES = 65_536
    private const val LARGO_SAL_BYTES = 16
    private const val LARGO_HASH_BITS = 256

    /** True si el texto ya tiene el formato de hash (y no es una contraseña en claro). */
    fun esHash(valor: String): Boolean = valor.startsWith(PREFIJO + SEP)

    fun hashear(contrasena: String): String {
        val sal = ByteArray(LARGO_SAL_BYTES).also { SecureRandom().nextBytes(it) }
        val hash = derivar(contrasena, sal, ITERACIONES)
        val b64 = Base64.getEncoder()
        return listOf(PREFIJO, ITERACIONES.toString(), b64.encodeToString(sal), b64.encodeToString(hash))
            .joinToString(SEP)
    }

    /** Hashea solo si el valor todavía no es un hash (así no se hashea dos veces). */
    fun asegurar(valor: String): String =
        if (valor.isBlank() || esHash(valor)) valor else hashear(valor)

    /**
     * Compara la contraseña ingresada con lo guardado.
     * Si lo guardado aún es texto plano (base antigua), compara directo para no bloquear al usuario.
     */
    fun verificar(ingresada: String, guardado: String): Boolean {
        if (!esHash(guardado)) return ingresada == guardado
        val partes = guardado.split(SEP)
        if (partes.size != 4) return false
        return try {
            val iteraciones = partes[1].toInt()
            val b64 = Base64.getDecoder()
            val sal = b64.decode(partes[2])
            val esperado = b64.decode(partes[3])
            val calculado = derivar(ingresada, sal, iteraciones)
            MessageDigest.isEqual(esperado, calculado) // comparación de tiempo constante
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    private fun derivar(contrasena: String, sal: ByteArray, iteraciones: Int): ByteArray {
        val spec = PBEKeySpec(contrasena.toCharArray(), sal, iteraciones, LARGO_HASH_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }
}
