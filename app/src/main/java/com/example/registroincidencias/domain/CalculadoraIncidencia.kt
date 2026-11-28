package com.example.registroincidencias.domain

/**
 * Logica de negocio pura: no depende de Android, por eso se prueba con JUnit
 * sin emulador (S3). Se usa desde la pantalla para calcular el total de una
 * incidencia de inventario.
 */
object CalculadoraIncidencia {

    /** Impuesto aplicado despues del descuento, en fraccion de 1. */
    const val IMPUESTO = 0.16

    private val FOLIO_PATTERN = Regex("^INC-\\d{4}$")

    fun subtotal(cantidad: Int, precioUnitario: Double): Double {
        require(cantidad >= 0) { "La cantidad no puede ser negativa" }
        require(precioUnitario >= 0.0) { "El precio unitario no puede ser negativo" }
        return cantidad * precioUnitario
    }

    fun aplicarDescuento(subtotal: Double, porcentaje: Double): Double {
        require(porcentaje in 0.0..100.0) { "El descuento debe estar entre 0 y 100" }
        return subtotal * (1.0 - porcentaje / 100.0)
    }

    fun total(cantidad: Int, precioUnitario: Double, descuentoPorcentaje: Double): Double {
        val base = aplicarDescuento(subtotal(cantidad, precioUnitario), descuentoPorcentaje)
        return base * (1.0 + IMPUESTO)
    }

    fun esFolioValido(folio: String): Boolean = FOLIO_PATTERN.matches(folio.trim())
}
