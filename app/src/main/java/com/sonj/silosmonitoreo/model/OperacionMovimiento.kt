package com.sonj.silosmonitoreo.model

/**
 * Jerarquía de operaciones sobre un silo (POO: herencia y polimorfismo).
 *
 * La clase base define QUÉ se puede pedir a cualquier operación (signo, validación de stock,
 * texto descriptivo, operación inversa). Cada subclase decide CÓMO lo hace:
 *  - [OperacionEntrada] suma toneladas y falla si supera la capacidad.
 *  - [OperacionSalida] resta toneladas y falla si no hay stock suficiente.
 *
 * Quien usa la jerarquía (por ejemplo SilosRepository) llama siempre a los mismos métodos
 * sin preguntar de qué tipo es: eso es el polimorfismo.
 */
abstract class OperacionMovimiento(val tipo: TipoMovimiento) {

    /** +1 si aumenta el stock, -1 si lo disminuye. */
    abstract val signo: Int

    /** Verbo para armar mensajes ("Carga", "Descarga"). */
    abstract val verbo: String

    /** Devuelve el mensaje de error si la operación no es posible, o null si se puede hacer. */
    abstract fun errorDeStock(stockActualTn: Int, capacidadTn: Int, cantidadTn: Int): String?

    /** Operación que deshace a esta (se usa para compensar si falla el historial). */
    abstract fun inversa(): OperacionMovimiento

    /** Stock que quedaría en el silo después de aplicar la operación. */
    fun stockResultante(stockActualTn: Int, cantidadTn: Int): Int =
        stockActualTn + signo * cantidadTn

    /** Texto corto para historial o mensajes de confirmación. */
    open fun resumen(cantidadTn: Int, siloNombre: String): String =
        "$verbo de $cantidadTn Tn en $siloNombre"

    companion object {
        /** Fábrica: elige la subclase según el tipo guardado en el modelo o en el servidor. */
        fun de(tipo: TipoMovimiento): OperacionMovimiento = when (tipo) {
            TipoMovimiento.ENTRADA -> OperacionEntrada
            TipoMovimiento.SALIDA -> OperacionSalida
        }
    }
}

/** Carga de grano: suma stock y no puede superar la capacidad del silo. */
object OperacionEntrada : OperacionMovimiento(TipoMovimiento.ENTRADA) {
    override val signo = 1
    override val verbo = "Carga"

    override fun errorDeStock(stockActualTn: Int, capacidadTn: Int, cantidadTn: Int): String? {
        val libre = capacidadTn - stockActualTn
        return if (cantidadTn > libre) {
            "No cabe: el silo solo tiene $libre Tn libres."
        } else null
    }

    override fun inversa(): OperacionMovimiento = OperacionSalida
}

/** Descarga de grano: resta stock y no puede dejar el silo en negativo. */
object OperacionSalida : OperacionMovimiento(TipoMovimiento.SALIDA) {
    override val signo = -1
    override val verbo = "Descarga"

    override fun errorDeStock(stockActualTn: Int, capacidadTn: Int, cantidadTn: Int): String? =
        if (cantidadTn > stockActualTn) {
            "Stock insuficiente: el silo solo tiene $stockActualTn Tn."
        } else null

    override fun inversa(): OperacionMovimiento = OperacionEntrada
}
