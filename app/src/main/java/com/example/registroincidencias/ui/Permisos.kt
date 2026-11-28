package com.example.registroincidencias.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat

/** Estado de un permiso sensible, calculado siempre desde el sistema. */
enum class EstadoPermiso { CONCEDIDO, DENEGADO, PENDIENTE }

fun estadoCamara(context: Context): EstadoPermiso =
    if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    ) EstadoPermiso.CONCEDIDO else EstadoPermiso.PENDIENTE

fun estadoUbicacion(context: Context): EstadoPermiso =
    if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    ) EstadoPermiso.CONCEDIDO else EstadoPermiso.PENDIENTE

/** Abre la pantalla de ajustes de la app para recuperar un permiso rechazado (S7). */
fun abrirAjustes(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:${context.packageName}")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

/**
 * Llama directamente al sensor de hardware. Se envuelve en try/catch porque el
 * paquete Release ofuscado debe seguir funcionando igual que Debug (S9).
 */
fun leerUltimaUbicacion(context: Context): Location? {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    return try {
        manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
    } catch (_: SecurityException) {
        null
    }
}
