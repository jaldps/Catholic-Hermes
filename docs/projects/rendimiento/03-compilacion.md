# F3 · Optimización de la compilación sin romper actualizaciones

[Plan](README.md) · [Validación](04-validacion.md)

**Encargo del responsable Android de compilación.** Preparar candidatos locales reproducibles. Separar el efecto del modo de compilación del de la caché de voces y de los perfiles. Esta fase no autoriza desplegar ni cambiar el proceso de publicación activo.

## Punto de partida

- [El flujo de distribución](../../../.github/workflows/release-hermes-apk.yml) invoca assembleDebug con [hermes-preview.gradle](../../../tools/hermes-preview.gradle). Aplica el sufijo .hermespreview y configura firma y versión para debug. El nombre de la tarea por sí solo no cuantifica el impacto en rendimiento.
- [app/build.gradle.kts](../../../app/build.gradle.kts) tiene minificación desactivada en release y una firma propia para esa variante. Cambiar simplemente a assembleRelease no garantiza continuidad del paquete instalado.
- [AppUpdater](../../../app/src/main/java/com/example/data/update/AppUpdater.kt) comprueba el sufijo del paquete. Identidad instalada de referencia `com.aistudio.sanctafides.qvmrpx.hermespreview`. Certificado SHA-256 esperado por el flujo `b634b6b8a98206f9f5a7251b892103e5ddc504ef38a7cc84a0330e4e612c83d9`. Confirmar contra la versión realmente instalada antes de una eventual transición.
- El flujo puede publicar al cambiar el script de versión o el propio workflow en CatholicGPT. Mantener ambos intactos. Sin ejecuciones manuales de release, cambios de versión, uso de secretos o certificados de producción. Evitar registrar rutas privadas, tokens o claves. No tocar el applicationId ni las configuraciones de firma existentes.

## Experimentos separados

| Candidato | Único cambio frente al anterior | Qué comparar |
|---|---|---|
| A | Código aceptado F1 + F2 con el modo actual | Referencia de esta fase, métricas F4 |
| B | Variante local no depurable, medible por herramientas de perfilado y sin minificación | Arranque, navegación, tiempos de voz y memoria |
| C | R8 optimizando código, con recursos intactos | Tamaño DEX, arranque, reflexión, serialización y JNI |
| D | Baseline Profile sobre el candidato correcto | Primeros recorridos antes y después de compilar el perfil |
| E | Startup Profile y, en otro ensayo separado, reducción de recursos si procede | Arranque frío, tamaño y paridad de recursos |

1. Usar emulador o dispositivo de pruebas aislado con firma desechable para comparar. Misma identidad de prueba entre variantes cuando sea posible. Si el ID de laboratorio es diferente, documentar qué rutas cambian y no atribuirle validación del actualizador. No desinstalar la app personal para resolver una incompatibilidad de firma.
2. Revisar compatibilidad con la versión real de AGP, Kotlin, Compose, Gradle y SDK. No actualizar el conjunto de herramientas por conveniencia. Registrar comandos, reglas, dependencias y SHA exactos. Una variante experimental nunca será la predeterminada para distribución.
3. Introducir reglas R8 mínimas y justificadas. Revisar Moshi y adaptadores generados o reflexivos, Room y migraciones, JSON de catálogos, nombres persistidos por enum, DataStore, copias, clases de manifiesto, widgets, receptores y notificaciones. Probar puente de Oratorio, recursos por nombre, ONNX/Sherpa, binario fonético, arranque del proceso :piper y todas las ABI distribuidas. Revisar advertencias y conservar mapping de forma privada. Evitar reglas globales que silencien advertencias o conserven toda la aplicación.
4. Crear recorridos de perfil con datos ficticios y red prescindible. Startup solo hasta Inicio utilizable. Baseline incluye abrir Rosario y cambiar cuenta, reproducir audio local con instalación de prueba documentada, abrir Biblia y capítulo, mostrar concordancias y abrir Novenas. No mezclar descargas o navegación web en la medida. Comprobar empaquetado y aplicación efectiva del perfil con las herramientas Android disponibles. Los perfiles de ART no eliminan el coste nativo de inferencia.
5. Comparar con igual estado de compilación de ART, caché de datos y condiciones térmicas. Aislar el efecto de cada experimento. Si no hay soporte en el dispositivo o un ensayo empeora, documentarlo y conservar el último candidato estable.

## Inspección de cada APK local

Con las herramientas de Android SDK disponibles en PATH y APK apuntando al artefacto de laboratorio, ejecutar lo siguiente.

```sh
apksigner verify --verbose --print-certs "$APK"
aapt2 dump badging "$APK" | head -1
apkanalyzer manifest debuggable "$APK"
unzip -t "$APK" | tail -1
unzip -Z1 "$APK" | grep -E '^(lib/|assets/dexopt/|assets/piper/|assets/oratory/sound/)'
sha256sum "$APK"
```

Documentar qué herramienta faltó si una comprobación no es posible. Una firma desechable debe diferir de la pública. Revisar también versión, minSdk, targetSdk, permisos, componentes exportados y rutas de actualización. No confundir certificado con hash del APK.

## Condiciones para recomendar una transición futura

- Reproducir actualización en un perfil de laboratorio con datos ficticios, dos compilaciones de prueba compatibles y comprobación de favoritos, Diario, progreso, oraciones, voces descargadas, selección V/R, widgets, permisos y ajustes. Verificar copia y restauración en un perfil de prueba separado. No habilitar downgrade ni borrar datos.
- La validación definitiva de continuidad con la APK pública requiere un candidato posterior autorizado, con el certificado real, mismo paquete y código superior, revisión del actualizador y actualización sobre instalación anterior sin pérdida de datos. Queda pendiente si no existe ese candidato. Solo el responsable autorizado de publicación puede gestionarlo.
- Entregar matriz A–E, beneficio de cada paso, riesgos no cubiertos y procedimiento de reversión en código. Si se publicara en el futuro, una corrección tendría que respetar firma y código creciente. No proponer volver a un APK antiguo sobre datos actuales.
- Proponer en el informe los cambios futuros de CI, sin activarlos. Mantener el modo vigente si la ganancia no queda demostrada o si falla una comprobación de integridad.
