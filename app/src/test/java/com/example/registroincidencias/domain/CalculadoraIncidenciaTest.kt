package com.example.registroincidencias.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias aisladas de la logica de negocio (S3).
 * Se ejecutan con ./gradlew testDebugUnitTest, sin dispositivo ni emulador.
 */
class CalculadoraIncidenciaTest {

    private val delta = 1e-9

    @Test
    fun subtotal_multiplicaCantidadPorPrecioUnitario() {
        val resultado = CalculadoraIncidencia.subtotal(cantidad = 3, precioUnitario = 12.5)
        assertEquals(37.5, resultado, delta)
    }

    @Test
    fun aplicarDescuento_restaElPorcentajeDelSubtotal() {
        val resultado = CalculadoraIncidencia.aplicarDescuento(subtotal = 200.0, porcentaje = 10.0)
        assertEquals(180.0, resultado, delta)
    }

    @Test
    fun total_aplicaDescuentoYDespuesElImpuesto() {
        // 2 x 100 = 200; -10% = 180; +16% = 208.80
        val resultado = CalculadoraIncidencia.total(
            cantidad = 2,
            precioUnitario = 100.0,
            descuentoPorcentaje = 10.0
        )
        assertEquals(208.8, resultado, delta)
    }

    @Test
    fun validarFolio_aceptaFormatoIncGuionCuatroDigitos() {
        assertTrue(CalculadoraIncidencia.esFolioValido("INC-0042"))
        assertFalse(CalculadoraIncidencia.esFolioValido("0042"))
        assertFalse(CalculadoraIncidencia.esFolioValido("INC-abc"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun subtotal_rechazaCantidadNegativa() {
        CalculadoraIncidencia.subtotal(cantidad = -1, precioUnitario = 10.0)
    }
}
