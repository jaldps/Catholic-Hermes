# Reglas R8 del candidato C de F3 (solo laboratorio: tools/perf-lab/perf-lab.gradle -PperfLab=C).
# Se suman a proguard-android-optimize.txt, a app/proguard-rules.pro (vacío) y a las reglas que
# traen las propias bibliotecas (Room, Moshi, OkHttp, corrutinas, DataStore, Compose, webkit).
# Ninguna regla global: cada bloque nombra lo que la app usa por nombre o por reflexión.
#
# Cubierto sin regla propia (comprobado en el código y verificado en CI en el DEX de C):
# - Componentes del manifiesto (MainActivity, OratoryActivity, NarrationService, PiperTtsService
#   en el proceso :piper, receptores de avisos y actualización, los seis widgets y su actividad
#   de configuración, FileProvider): aapt2 genera sus reglas de conservación.
# - Enums guardados por nombre (DataStore, copia): R8 conserva Enum.name() y valueOf/values
#   (proguard-android-optimize.txt).
# - Puente de Mi oratorio: no hay @JavascriptInterface; usa evaluateJavascript y
#   WebViewAssetLoader (androidx.webkit trae sus reglas).
# - Fonemizador Piper: es un ejecutable (libcatholic_phonemize.so) lanzado por proceso, sin JNI;
#   depende del empaquetado heredado de jniLibs, que R8 no toca.
# - Recursos: el candidato C no reduce recursos (shrinkResources=false); no hay getIdentifier.
# - DataStore: claves por texto, sin reflexión.

# Trazas legibles con el mapping privado (el mapping no se sube como artefacto público).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Moshi con KotlinJsonAdapterFactory lee por reflexión los metadatos de Kotlin, las firmas
# genéricas (List<RawSaint>) y las anotaciones de las clases de r8-moshi.pro.
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault
-keep class kotlin.Metadata { *; }

# Sherpa-ONNX (motor Piper, con ONNX Runtime enlazado dentro de su .so): el código nativo lee los
# campos de OfflineTtsConfig y afines y llama a métodos por nombre vía JNI (GetFieldID/GetMethodID).
# El AAR de GitHub no trae reglas de consumidor; se conserva solo su paquete.
-keep class com.k2fsa.sherpa.onnx.** { *; }

# Room busca la implementación generada por el nombre de la clase de la base (<Base>_Impl).
# Room 2.7 ya lo cubre con sus reglas; se explicita para no depender de su versión.
-keep class com.example.data.local.SanctaFidesDatabase
-keep class com.example.data.local.SanctaFidesDatabase_Impl { <init>(); }
