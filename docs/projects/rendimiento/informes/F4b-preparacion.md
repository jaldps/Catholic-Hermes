# Informe de F4b-preparación · Guion de teléfono, scripts de lectura y matriz de evidencia

## Identidad

- **Responsable, rama y fecha.** Agente F4b, rama `ext/perf-validacion`, 18 de diciembre de 2026.
- **SHA de referencia.** Rama creada desde `caa8a820` (`ext/perf-integracion`: F4a, fases 1 y 2
  integradas). Referencia de comparación: 2.6.15 `c7983e84`, instrumentada en `939334db` (F4a).
- **SHA del código ensayado.** No hay código de app en este encargo: el código de la app es el de
  `caa8a820`. Este encargo solo añade documentación y scripts independientes.
- **Hipótesis y alcance.** Preparar todo lo necesario para que el dictamen F4b se pueda emitir en
  cuanto haya teléfono, escucha y la entrega de F3: un guion exacto para el propietario, scripts
  `adb` que solo leen y la matriz de evidencia por encargo con veredicto preliminar. No se emite
  dictamen final: falta la evidencia que lo decide (ver «Qué falta»).
- **Archivos.** Todos nuevos, bajo `docs/projects/rendimiento/`:

| Archivo | Contenido |
|---|---|
| `validacion/guion-telefono.md` | Reglas de seguridad, preparación, A/B, metas (bruto y adicional), V01–V10, U01–U03, O01, B01, protocolo de escucha |
| `validacion/matriz.md` | Evidencia por encargo (F4a, F1A–F1D, F2A–F2D, F3 marcador, integración), separada en automatización, crítica, escucha, dispositivo y actualización, con veredicto preliminar |
| `validacion/scripts/comun.sh` | Guardas: exige `PKG`, rechaza la app personal, pide confirmación para ids que pueden ser personales, comprueba que el paquete esté instalado (no instala) |
| `validacion/scripts/arranque-frio.sh` | N arranques en frío con `am start -W` (sin `-S`), TSV y P50/P95 de los COLD |
| `validacion/scripts/fotogramas.sh` | `dumpsys gfxinfo` reset/recoger y framestats en CSV, proporción fuera de plazo a 60/120 Hz y P95 |
| `validacion/scripts/memoria.sh` | `dumpsys meminfo` de la app y de `:piper` (PSS, RSS, nativa, Dalvik, gráficos), con repeticiones |
| `validacion/scripts/traza.sh` y `perfetto-c1.pbtx` | Traza Perfetto sin texto (sin logcat, heapprofd, java_hprof ni lista de paquetes) |
| `informes/F4b-preparacion.md` | Este informe |

- **No tocados.** `ESTADO.md`, código de app, compilación, flujos, `ci/pruebas.txt`, archivos de F3.
- **Condiciones.** Sin teléfono ni Android SDK en esta máquina. Scripts comprobados con `bash -n` y
  con un `adb` simulado (ver «Evidencia»); no se ha ejecutado ninguno contra un teléfono real.

## Lo comprobado por lectura de código (para el guion)

- **Interruptores.** Todos son `@Volatile var` en memoria con el valor por defecto escrito en el
  código (`LiturgicalTtsManager`, `PiperNarrator`, `NarrationAudioCache`, `NarrationReaderSwitches`,
  `AppWidgets`, `ReminderScheduler`, `CrossReferenceTuning`, `SearchTuning`, `UiPerf`) y constantes en
  `assets/oratory/audio.js` (`RELEASE_AFTER`, `KEEP_PREVIOUS`, leídas al crear el mezclador). No hay
  pantalla de desarrollador, receptor, extra de intent, preferencia ni `BuildConfig` que los cambie.
  **Consecuencia:** el A/B para medir se hace con compilaciones de laboratorio de los cortes de la
  integración (guion §2.2). El depurador sobre una compilación depurable sirve solo para comprobar
  conducta, no para tiempos.
- **Campanilla.** Solo `speakDialogue` toca la campanilla y espera 350 ms; `speakSingle` (Biblia,
  Misa, novenas, muestras) no: en esos casos el tiempo adicional es igual al bruto.
- **Firma del APK de CI.** `perf-check.yml` genera una clave desechable en cada ejecución y usa el
  identificador de producción sin sufijo: dos APK de CI no se instalan uno encima de otro y ninguno
  es un paquete de laboratorio. F3 debe dar la misma firma de laboratorio a A y B o dos ids de
  laboratorio.
- **Voces.** ES: Sharvard (locutores 0/1), Ald y Laura (es_MX); EN: LJ Speech, Cori, Norman, John;
  PT: Miro, Cadu, Dii, Tugão.

## Evidencia

### Verificado por CI

| Ejecución | SHA | Resultado |
|---|---|---|
| Perf check de este encargo | commit de este informe | ver respuesta al coordinador (solo documentación: debe seguir verde como la base) |
| 50393269718 | `caa8a820` (integración, base de la rama) | **verde** |

Las ejecuciones de cada encargo citadas en `validacion/matriz.md` se comprobaron una a una con la
API de GitHub (rama, SHA y conclusión); todas son `success` salvo las dos de F2C (50327342288,
50329472708), que fallan solo por el `RetainedNavigationTest` previo a 2.6.15.

### Scripts (local, sin teléfono)

| Comprobación | Resultado |
|---|---|
| `bash -n` de los cinco `.sh` | sin errores |
| Guardas con `adb` simulado que registra cada llamada: `PKG` personal, personal con sufijo, producción sin confirmar, vacío y con caracteres no válidos, en los cuatro scripts | los 20 casos salen con error **antes de llamar a adb** (0 llamadas registradas) |
| Producción con `C1_CONFIRMO_LAB` igual al paquete; paquete de laboratorio instalado | aceptados; solo `get-state`, `devices` y `pm list packages` |
| Análisis de `dumpsys meminfo` y framestats con salidas de ejemplo | columnas y percentiles correctos |
| `shellcheck` | no disponible en esta máquina |

### Medidas físicas

| Caso y condición | N | Antes P50 / P95 | Después P50 / P95 | Máximo y unidad | Errores | Evidencia |
|---|---:|---|---|---|---|---|
| Primer uso (V01) | — | pendiente | pendiente | — | — | Sin teléfono ni paquete de laboratorio (F3) |
| Motor frío (V01) | — | pendiente | pendiente | — | — | ídem |
| Motor activo (V01) | — | pendiente | pendiente | — | — | ídem |
| Acierto en caché (V02) | — | pendiente | pendiente | — | — | ídem |
| Pausa entre voces (V02, V06) | — | pendiente | pendiente | — | — | ídem; además, referencia externa sincronizada |
| Recorrido de UI o memoria (U01–U03, O01) | — | pendiente | pendiente | — | — | ídem |

## Escucha y comportamiento

| Idioma, caso y salida | Voz V/R y velocidad | Claridad y pronunciación A/B | Ritmo y naturalidad A/B | Defecto, posición y reproducción | Veredicto |
|---|---|---|---|---|---|
| ES | pendiente | pendiente | pendiente | pendiente | pendiente: sin oyente ni teléfono |
| EN | pendiente | pendiente | pendiente | pendiente | pendiente |
| PT | pendiente | pendiente | pendiente | pendiente | pendiente |

- **Privacidad y datos.** Los scripts no instalan, no desinstalan, no borran datos, no fuerzan la
  detención (usan `am kill` sobre el laboratorio para el arranque en frío), no vuelcan heap ni copian
  archivos de la app; `traza.sh` solo trae la traza que él mismo creó y la borra del teléfono. Las
  dos órdenes manuales del guion que escriben (truncar un WAV en V09 y listar la caché en V10) se
  limitan a la caché del laboratorio, van detrás de la guarda `lab &&` y son opcionales.
- **Riesgo encontrado en herramientas existentes.** `tools/perf/captura.sh` (F4a) usa por defecto la
  app personal. Es correcto para trazar la base sin instalar nada, pero su orden `piper-frio`
  termina un proceso: el guion siempre lo invoca con `lab && PKG=$PKG …`. No se ha modificado (es de
  F4a); el coordinador puede decidir si conviene añadirle la misma guarda.

## Veredicto preliminar (detalle en `validacion/matriz.md`)

| Bloque | Automatización | Veredicto preliminar | Razón principal |
|---|---|---|---|
| F1A | aceptable | pendiente de evidencia | latencia y memoria del enlace persistente sin medir |
| F1B | aceptable | pendiente de evidencia | la misma toma repetida diez veces: decide la escucha |
| F1C | aceptable | pendiente de evidencia | beneficio y ausencia de regresión audible solo en teléfono |
| F1D | aceptable | pendiente de evidencia | crítica y capturas pendientes; teléfono y escucha |
| F2A | aceptable | pendiente de evidencia | crítica pendiente; U01 en teléfono |
| F2B | pendiente de evidencia | pendiente de evidencia | intermitente sin causa (1 de 11); crítica; U02 |
| F2C | aceptable con nota | pendiente de evidencia | crítica con capturas; U03; hallazgo de caché de imágenes |
| F2D | aceptable | pendiente de evidencia | empalmes y memoria WebView en Android; espera al reencender |
| F3 | — | marcador | sin entrega |

Ningún bloque queda en «requiere cambios»: no hay regresión demostrada. Ninguno es «aceptable» en
conjunto: sin teléfono y escucha no se puede afirmar que la calidad se conserva.

## Qué falta para el dictamen final

1. **F3**: identificador y firma de laboratorio, compilaciones de R (`f40dc4a6`) y C8 (`caa8a820`) y,
   para aislar, de los cortes C1–C7; matriz A–E e inspección de APK; B01.
2. **Crítica independiente de la fase 2** (F2A, F2B, F2C) y de F1D, con capturas para F1D y F2C.
3. **Teléfono** según el guion: V01, V02, V06 y U01 con N = 20 donde corresponde; V03–V05, V07–V10,
   U02, U03, O01 y B01 donde aplique; memoria de app, `:piper` y renderizador.
4. **Escucha** A/B en ES, EN y PT con la hoja (decena, coronilla, capítulo con nombres propios,
   empalmes del oratorio), atendiendo a la repetición de la misma toma (F1B).
5. **F2B**: repetir sobre la base el recorrido intermitente con N comparable.
6. **Actualización** entre dos compilaciones de laboratorio compatibles; la identidad real (firma
   pública y paquete Hermes Preview) queda fuera hasta un ensayo autorizado.

## Riesgos abiertos

- El guion depende de que F3 entregue compilaciones de laboratorio de varios cortes; si solo entrega
  la de `caa8a820`, el A/B se reduce a R frente a C8 sin poder aislar bloques.
- Framestats guarda solo los últimos ~120 fotogramas; para recorridos largos manda el resumen de
  `gfxinfo` y la traza.
- La medida IntendedVsync → FrameCompleted de `fotogramas.sh` es una aproximación de la duración del
  fotograma (incluye cola); se publica junto al resumen del sistema.

## Cómo desactivar o revertir

No hay conducta de app que desactivar. Revertir los commits de esta rama elimina solo documentos y
scripts.

## Recomendación

Usar `validacion/guion-telefono.md` en cuanto F3 entregue el paquete de laboratorio, rellenar las
columnas pendientes de `validacion/matriz.md` y emitir entonces el dictamen por bloque con el revisor
independiente. Dictamen independiente: pendiente.
