package com.example.registroincidencias.domain

import kotlinx.serialization.Serializable

/**
 * Modelo de datos serializable (S9). Las reglas de ProGuard conservan esta
 * clase y sus serializadores para que R8 no rompa el JSON en el paquete Release.
 */
@Serializable
data class Incidencia(
    val folio: String,
    val descripcion: String,
    val cantidad: Int,
    val precioUnitario: Double,
    val descuentoPorcentaje: Double,
    val total: Double,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val fotoUri: String? = null,
    val fotoCamara: Boolean = false
)
