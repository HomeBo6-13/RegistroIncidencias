package com.example.registroincidencias

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.registroincidencias.ui.RegistroIncidenciasApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No se solicita ningún permiso aquí: todas las peticiones son Just-in-Time.
        // Log de diagnóstico: visible en Debug, eliminado por R8 en Release.
        Log.d("RegistroIncidencias", "onCreate: aplicación iniciada")
        setContent { RegistroIncidenciasApp() }
    }
}
