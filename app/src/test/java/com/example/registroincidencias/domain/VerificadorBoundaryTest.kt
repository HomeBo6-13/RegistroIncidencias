package com.example.registroincidencias.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Pruebas de frontera añadidas tras la verificación independiente (S3, S9). */
class VerificadorBoundaryTest {
    private val delta = 1e-9

    @Test fun total_ceroCantidadEsCero() {
        assertEquals(0.0, CalculadoraIncidencia.total(0, 100.0, 0.0), delta)
    }

    @Test fun descuento_cienPorCientoAnulaElSubtotal() {
        assertEquals(0.0, CalculadoraIncidencia.aplicarDescuento(200.0, 100.0), delta)
    }

    @Test fun descuento_ceroConservaElSubtotal() {
        assertEquals(200.0, CalculadoraIncidencia.aplicarDescuento(200.0, 0.0), delta)
    }

    @Test fun impuesto_seAplicaDespuesDelDescuento() {
        assertEquals(208.8, CalculadoraIncidencia.total(2, 100.0, 10.0), delta)
    }

    @Test fun folio_aceptaEspaciosPeroRechazaLongitudYOtrasFormas() {
        assertTrue(CalculadoraIncidencia.esFolioValido("  INC-0001  "))
        assertFalse(CalculadoraIncidencia.esFolioValido("INC-00001"))
        assertFalse(CalculadoraIncidencia.esFolioValido("inc-0001"))
        assertFalse(CalculadoraIncidencia.esFolioValido(""))
    }

    @Test fun subtotal_cantidadNegativaMensajeExacto() {
        try {
            CalculadoraIncidencia.subtotal(-1, 10.0)
            fail("expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertEquals("La cantidad no puede ser negativa", e.message)
        }
    }

    @Test fun subtotal_precioNegativoMensajeExacto() {
        try {
            CalculadoraIncidencia.subtotal(1, -10.0)
            fail("expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertEquals("El precio unitario no puede ser negativo", e.message)
        }
    }

    @Test fun descuento_fueraDeRangoMensajeExacto() {
        for (valor in listOf(-0.01, 100.01)) {
            try {
                CalculadoraIncidencia.aplicarDescuento(100.0, valor)
                fail("expected IllegalArgumentException for $valor")
            } catch (e: IllegalArgumentException) {
                assertEquals("El descuento debe estar entre 0 y 100", e.message)
            }
        }
    }

    @Test fun incidencia_serializaJsonConCamposObligatorios() {
        val json = Json { encodeDefaults = true }.encodeToString(
            Incidencia("INC-0001", "prueba", 2, 100.0, 10.0, 208.8)
        )
        assertTrue(json.contains("\"folio\":\"INC-0001\""))
        assertTrue(json.contains("\"total\":208.8"))
        assertTrue(json.contains("\"fotoCamara\":false"))
    }
}
