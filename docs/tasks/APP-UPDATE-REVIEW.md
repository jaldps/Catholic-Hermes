# Actualizaciones desde la app (coordinador, 30-nov)

Petición del dueño: buscar actualizaciones, actualizar dentro de la app cuando sea posible (desde GitHub) y, si no, descargar la APK para instalarla a mano.

## Qué hace
- **Explorar › Ajustes › Actualizaciones** (solo en el paquete `.hermespreview`; producción no ve la opción ni pide el permiso).
- Consulta las Releases públicas de `jaldps/Catholic-Hermes` al abrir la hoja y, con «Buscar automáticamente» (activado de serie, pendiente de confirmar por el dueño), una vez al día al abrir la app.
- **Actualizar:** descarga la APK, comprueba el tamaño exacto y el SHA-256 de la Release, el paquete, que la versión sea mayor y (Android 9+) la misma firma; luego `PackageInstaller`, que siempre pide confirmación. Se conservan los datos.
- **Reserva:** «Descargar la APK» abre la descarga en el navegador, siempre disponible.
- Código: `data/update/{AppRelease,AppUpdater,UpdateInstallReceiver}.kt`, `ui/update/AppUpdateSheet.kt`; permiso `REQUEST_INSTALL_PACKAGES` solo en `app/src/debug/AndroidManifest.xml`.

## Verificación
- Compila (`assembleDebug`); la APK 2.5.0 declara el permiso y el receptor y lleva el certificado `b634…c83d9`.
- `AppReleaseParserTest` 5/5; `AppUpdateSheetShotTest` 2/2 (capturas de día y de noche: disponible, descargando, permiso, instalando, confirmar, descarga no coincide, firma distinta).
- **Crítico independiente (Opus), tres rondas:** CAMBIOS (2 H, 7 M) → APROBADO CON CAMBIOS (3 M de cancelación) → **APROBADO**. Los dos L finales (aviso «cancelada» que se perdía, parpadeo al cancelar) se corrigieron al integrar.
- **No probado en un teléfono.** La primera versión con la opción (2.5.0) se instala a mano; las siguientes, desde la app.

## Pendiente
- Probar en el teléfono del dueño por `adb`: cancelar en el aviso de Android, app en segundo plano durante «Preparando la instalación…», volver de conceder el permiso.
- Mejoras menores: enlace a «Copia de seguridad» en el aviso de firma distinta; inyectar el permiso desde `hermes-preview.gradle` en vez de `src/debug`.
