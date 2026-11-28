# Registro de Incidencias — Práctica 1, Unidad 3

App Android nativa (Kotlin + Jetpack Compose) creada para la práctica
`Practica_1_Unidad_3_Pruebas_Permisos.html`. Cubre pruebas unitarias,
compatibilidad en dos tamaños de pantalla, permisos Just-in-Time y el
contraste Debug vs Release con firma y ofuscación R8.

## Requisitos

- Android Studio con Android SDK Platform 35 y build-tools 36.
- JDK 17 o superior (verificado con OpenJDK 25).
- No se necesita Gradle global: se usa el wrapper incluido (`gradlew.bat`).

## Estructura

```
app/src/main/java/com/example/registroincidencias/
├── MainActivity.kt                    # No pide permisos al abrir (S5)
├── domain/CalculadoraIncidencia.kt    # Lógica pura, sin Android (S3)
├── domain/Incidencia.kt               # Modelo @Serializable (S9)
└── ui/IncidenciasApp.kt               # UI adaptable y flujos de permisos (S4-S7)
app/src/test/.../CalculadoraIncidenciaTest.kt   # 5 pruebas JUnit (S3)
app/proguard-rules.pro                 # Reglas R8 para modelo y logs (S8-S9)
reporte/Reporte_Tecnico_Practica_1.html         # Reporte imprimible
```

## Comandos

```powershell
.\gradlew.bat testDebugUnitTest              # 5 pruebas unitarias
.\gradlew.bat assembleDebug                  # APK Debug
.\gradlew.bat assembleRelease                # APK Release firmado y ofuscado
```

Los APK quedan en `app/build/outputs/apk/debug/` y `app/build/outputs/apk/release/`.

## Permisos (cómo está resuelto)

| Función | Permiso | Cuándo se pide |
|---|---|---|
| Cámara | `CAMERA` | Dentro del click de "Capturar foto"; nunca en `onCreate` |
| Galería | ninguno | Photo Picker (`PickVisualMedia`), sin `READ_EXTERNAL_STORAGE` |
| GPS | `ACCESS_FINE_LOCATION` | Dentro del click de "Obtener ubicación" |

Si el usuario elige "No permitir", la app NO se cierra: marca solo esa tarjeta
como rechazada, deshabilita ese botón y muestra "Ir a ajustes del sistema".
Las demás funciones siguen operativas.

## Firma Release

`keystore.properties` y `incidencias-release.jks` son locales y están en
`.gitignore`. El keystore incluido es **de demostración**: reemplazalo por tu
llave oficial antes de publicar. Para generar la tuya:

```powershell
keytool -genkeypair -v -keystore incidencias-release.jks -alias incidencias `
  -keyalg RSA -keysize 2048 -validity 10000
# Luego actualizá keystore.properties con alias y contraseñas.
```

Verificación realizada con `apksigner verify --print-certs`: esquema v2,
1 firmante, RSA 2048.

## Evidencias pendientes de tu dispositivo

Este entorno no tiene ningún dispositivo conectado (`adb devices` vacío), así
que estas capturas deben tomarse en tu teléfono/emulador y pegarse en
`reporte/Reporte_Tecnico_Practica_1.html`:

1. Ejecución de las 5 pruebas unitarias (pestaña Test de Android Studio).
2. Pantalla en teléfono compacto (~5") y en tableta/pantalla grande.
3. Flujo de permisos: concesión y rechazo controlado de cámara y GPS.
4. Instalación y funcionamiento del APK Release en dispositivo físico.
