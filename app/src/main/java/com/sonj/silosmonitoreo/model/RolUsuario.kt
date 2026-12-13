package com.sonj.silosmonitoreo.model

enum class RolUsuario(val etiqueta: String) {
    OPERADOR("Operador"),
    ADMINISTRADOR("Administrador"),
    JEFATURA("Jefatura"),
    SUPERVISOR("Supervisor");

    /** Registrar cargas y descargas. Jefatura y Supervisor son de solo lectura. */
    val puedeRegistrarMovimientos: Boolean
        get() = this == OPERADOR || this == ADMINISTRADOR

    /** Crear, editar y eliminar silos. */
    val puedeGestionarSilos: Boolean
        get() = this == ADMINISTRADOR
}
