# Reglas R8/ProGuard para el esquema Release (S8, S9).
# Conserva los modelos de datos y sus serializadores: la ofuscacion no debe
# romper la serializacion JSON de Incidencia al reconstruir el objeto.
-keep class com.example.registroincidencias.domain.** { *; }
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.KSerializer {
    *** serialize(...);
    *** deserialize(...);
}

# Las clases de la API de hardware (camara, galeria, ubicacion) se invocan por
# nombre desde el sistema Android; conservar sus firmas evita fallos en el
# paquete ofuscado instalado en el dispositivo fisico.
-keep class androidx.activity.result.** { *; }
-keep class android.location.** { *; }

# Atributos necesarios para preservar informacion de depuracion controlada.
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# R8 elimina las llamadas a Log.d en Release (AGP 9 ya no lo hace por defecto).
# En Debug no hay minificado, por eso los mensajes siguen visibles en logcat.
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
}
