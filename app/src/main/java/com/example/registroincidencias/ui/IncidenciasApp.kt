package com.example.registroincidencias.ui

import android.Manifest
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.registroincidencias.domain.CalculadoraIncidencia
import com.example.registroincidencias.domain.Incidencia
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Azul = Color(0xFF0F3D5E)
private val Verde = Color(0xFF00897B)
private val Rojo = Color(0xFFDC2626)

/**
 * Pantalla unica de registro de incidencias.
 *
 * S5: los permisos de camara y GPS se piden SOLO dentro del onClick de su boton.
 * S6: la galeria usa PickVisualMedia (Photo Picker), sin READ_EXTERNAL_STORAGE.
 * S7: un permiso rechazado deshabilita unicamente esa funcion y ofrece ajustes.
 * S4: BoxWithConstraints cambia a dos columnas en pantallas >= 600dp (tableta).
 */
@Composable
fun RegistroIncidenciasApp() {
    val context = LocalContext.current

    var folio by remember { mutableStateOf("INC-0001") }
    var descripcion by remember { mutableStateOf("") }
    var cantidadText by remember { mutableStateOf("1") }
    var precioText by remember { mutableStateOf("100.00") }
    var descuentoText by remember { mutableStateOf("0") }
    var estado by remember { mutableStateOf("Complete los datos y registre la incidencia.") }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var fotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var latitud by remember { mutableStateOf<Double?>(null) }
    var longitud by remember { mutableStateOf<Double?>(null) }
    var ultimoJson by remember { mutableStateOf("") }
    // Estado de permisos guardado en Compose: el sistema no fuerza una recomposicion
    // cuando el usuario vuelve del dialogo, asi que se actualiza en los callbacks.
    var camaraConcedida by remember {
        mutableStateOf(estadoCamara(context) == EstadoPermiso.CONCEDIDO)
    }
    var gpsConcedido by remember {
        mutableStateOf(estadoUbicacion(context) == EstadoPermiso.CONCEDIDO)
    }
    var camaraSolicitada by remember { mutableStateOf(false) }
    var gpsSolicitado by remember { mutableStateOf(false) }
    var camaraDenegada by remember { mutableStateOf(false) }
    var gpsDenegado by remember { mutableStateOf(false) }

    val launcherFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoBitmap = bitmap
            fotoUri = null
            estado = "Foto capturada con la cámara."
        } else {
            estado = "Captura cancelada; no se modificó ningún dato."
        }
    }

    // La cámara se solicita en el momento exacto en que se pulsa "Capturar".
    val launcherCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        camaraConcedida = concedido
        camaraDenegada = !concedido
        estado = if (concedido) {
            "Cámara concedida. Se abre la captura."
        } else {
            "Cámara denegada: solo se deshabilita la captura; el resto sigue activo."
        }
        if (concedido) launcherFoto.launch(null)
    }

    // Photo Picker nativo: acceso puntual a una imagen, sin permiso de almacenamiento.
    val launcherGaleria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            fotoUri = uri
            fotoBitmap = null
            estado = "Imagen seleccionada desde el Photo Picker."
        } else {
            estado = "Seleccion cancelada; la galeria permanece intacta."
        }
    }

    val launcherGps = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        gpsConcedido = concedido
        gpsDenegado = !concedido
        if (concedido) {
            val ubicacion = leerUltimaUbicacion(context)
            latitud = ubicacion?.latitude
            longitud = ubicacion?.longitude
            estado = if (ubicacion != null) {
                "Ubicacion obtenida: ${ubicacion.latitude}, ${ubicacion.longitude}"
            } else {
                "Ubicacion concedida, pero el dispositivo aun no reporta posicion."
            }
        } else {
            estado = "GPS denegado: solo se deshabilita la ubicacion; el resto sigue activo."
        }
    }

    // Un rechazo deshabilita solo su función; el otro permiso sigue intacto (S7).
    val camara = when {
        camaraDenegada -> EstadoPermiso.DENEGADO
        camaraConcedida -> EstadoPermiso.CONCEDIDO
        else -> EstadoPermiso.PENDIENTE
    }
    val gps = when {
        gpsDenegado -> EstadoPermiso.DENEGADO
        gpsConcedido -> EstadoPermiso.CONCEDIDO
        else -> EstadoPermiso.PENDIENTE
    }

    fun registrar() {
        val cantidad = cantidadText.toIntOrNull() ?: 0
        val precio = precioText.toDoubleOrNull() ?: 0.0
        val descuento = descuentoText.toDoubleOrNull() ?: 0.0
        if (!CalculadoraIncidencia.esFolioValido(folio)) {
            estado = "Folio invalido. Use el formato INC-0000."
            return
        }
        val incidencia = Incidencia(
            folio = folio.trim(),
            descripcion = descripcion.trim(),
            cantidad = cantidad,
            precioUnitario = precio,
            descuentoPorcentaje = descuento,
            total = CalculadoraIncidencia.total(cantidad, precio, descuento),
            latitud = latitud,
            longitud = longitud,
            fotoUri = fotoUri?.toString(),
            fotoCamara = fotoBitmap != null
        )
        ultimoJson = Json.encodeToString(incidencia)
        Log.d("RegistroIncidencias", "registrar: folio=${incidencia.folio} total=${incidencia.total}")
        estado = "Incidencia registrada. Total: %.2f".format(incidencia.total)
    }

    MaterialTheme {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            val esTableta = maxWidth >= 600.dp
            val campos: @Composable () -> Unit = {
                Text(
                    "Registro de incidencias",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Azul,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Práctica 1 · Unidad 3 · Pruebas y permisos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF475569)
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = folio,
                    onValueChange = { folio = it },
                    label = { Text("Folio (INC-0000)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción de la incidencia") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = cantidadText,
                        onValueChange = { cantidadText = it },
                        label = { Text("Cantidad") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = precioText,
                        onValueChange = { precioText = it },
                        label = { Text("Precio unitario") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = descuentoText,
                    onValueChange = { descuentoText = it },
                    label = { Text("Descuento (%)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Total estimado: %.2f".format(
                        CalculadoraIncidencia.total(
                            cantidadText.toIntOrNull() ?: 0,
                            precioText.toDoubleOrNull() ?: 0.0,
                            descuentoText.toDoubleOrNull() ?: 0.0
                        )
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = Verde
                )
            }

            val acciones: @Composable () -> Unit = {
                TarjetaPermiso(
                    titulo = "Cámara",
                    estado = camara,
                    habilitado = camara != EstadoPermiso.DENEGADO,
                    textoBoton = "Capturar foto",
                    onAccion = {
                        if (camara == EstadoPermiso.CONCEDIDO) {
                            launcherFoto.launch(null)
                        } else {
                            camaraSolicitada = true
                            launcherCamara.launch(Manifest.permission.CAMERA)
                        }
                    },
                    onAjustes = { abrirAjustes(context) }
                )
                TarjetaPermiso(
                    titulo = "Galería (Photo Picker)",
                    estado = EstadoPermiso.CONCEDIDO,
                    habilitado = true,
                    textoBoton = "Elegir imagen",
                    onAccion = {
                        launcherGaleria.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onAjustes = {}
                )
                TarjetaPermiso(
                    titulo = "Ubicación (GPS)",
                    estado = gps,
                    habilitado = gps != EstadoPermiso.DENEGADO,
                    textoBoton = "Obtener ubicación",
                    onAccion = {
                        if (gps == EstadoPermiso.CONCEDIDO) {
                            val ubicacion = leerUltimaUbicacion(context)
                            latitud = ubicacion?.latitude
                            longitud = ubicacion?.longitude
                            estado = if (ubicacion != null) {
                                "Ubicación: ${ubicacion.latitude}, ${ubicacion.longitude}"
                            } else {
                                "El dispositivo aún no reporta posición."
                            }
                        } else {
                            gpsSolicitado = true
                            launcherGps.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                    },
                    onAjustes = { abrirAjustes(context) }
                )

                fotoBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Foto capturada con la cámara",
                        modifier = Modifier.size(120.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                fotoUri?.let { uri ->
                    Text("Imagen elegida: $uri", style = MaterialTheme.typography.bodySmall)
                }
                if (latitud != null && longitud != null) {
                    Text("GPS: $latitud, $longitud", style = MaterialTheme.typography.bodySmall)
                }

                OutlinedButton(
                    onClick = {
                        camaraConcedida = estadoCamara(context) == EstadoPermiso.CONCEDIDO
                        gpsConcedido = estadoUbicacion(context) == EstadoPermiso.CONCEDIDO
                        camaraDenegada = camaraSolicitada && !camaraConcedida
                        gpsDenegado = gpsSolicitado && !gpsConcedido
                        estado = "Estado de permisos verificado de nuevo."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Verificar permisos tras ajustes")
                }
                Button(
                    onClick = { registrar() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Azul)
                ) {
                    Text("Registrar incidencia")
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        estado,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (ultimoJson.isNotBlank()) {
                    Text(
                        "JSON serializado (validación R8):",
                        style = MaterialTheme.typography.labelLarge,
                        color = Azul
                    )
                    Text(ultimoJson, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (esTableta) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) { campos() }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) { acciones() }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    campos()
                    acciones()
                }
            }
        }
    }
}

@Composable
private fun TarjetaPermiso(
    titulo: String,
    estado: EstadoPermiso,
    habilitado: Boolean,
    textoBoton: String,
    onAccion: () -> Unit,
    onAjustes: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(titulo, fontWeight = FontWeight.SemiBold, color = Azul)
            val etiqueta = when (estado) {
                EstadoPermiso.CONCEDIDO -> "Permiso concedido"
                EstadoPermiso.DENEGADO -> "Permiso rechazado"
                EstadoPermiso.PENDIENTE -> "Permiso no solicitado todavía"
            }
            val color = when (estado) {
                EstadoPermiso.CONCEDIDO -> Verde
                EstadoPermiso.DENEGADO -> Rojo
                EstadoPermiso.PENDIENTE -> Color(0xFF475569)
            }
            Text(etiqueta, color = color, style = MaterialTheme.typography.bodySmall)
            Button(onClick = onAccion, enabled = habilitado, modifier = Modifier.fillMaxWidth()) {
                Text(textoBoton)
            }
            if (estado == EstadoPermiso.DENEGADO) {
                OutlinedButton(onClick = onAjustes, modifier = Modifier.fillMaxWidth()) {
                    Text("Ir a ajustes del sistema")
                }
            }
        }
    }
}
