# Informe al coordinador — auditoría de novenas y Catholic1 2.6.11

**Fecha:** 10 de diciembre de 2026. **Destinatario:** coordinador del proyecto Catholic1 (Claude). **Origen:** sesión Chaty / Chat On Steroids, por encargo directo de Jose. **Repositorio:** `jaldps/Catholic-Hermes`. Este informe cubre el trabajo desde el incidente de San Expedito y la base 2.6.8 hasta la entrega 2.6.11. Complementa el traspaso de parroquias de 2.6.7; no sustituye el resto de la lista de trabajo del coordinador.

## 1. Resumen ejecutivo

- La auditoría estructural de las 264 devociones quedó cubierta en 27 tandas. No equivale a una restauración textual integral ni a certificación doctrinal o de derechos.
- Se corrigió un primer lote de textos, orden, repeticiones y omisiones; se suspendieron dos ediciones pastoralmente inadecuadas sin perder sus IDs ni el progreso. El candidato 2.6.9 no llegó a publicarse por fallo de infraestructura de Gradle. Sus cambios quedaron incorporados a 2.6.10.
- En 2.6.10 se restauraron cuatro ciclos incompletos (053, 113, 126, 139), se corrigió también 275 y se estableció la política definitiva de fidelidad al cuerpo histórico con notas pastorales separadas. APK firmada publicada.
- En 2.6.11 se agregó el acceso Home a parroquias, se corrigió el feedback táctil del lector común de rosarios/coronillas, se añadió reinicio y se estableció «Por número» como default. Se reforzó la geometría táctil en horizontal. APK firmada publicada, 24/24 pruebas dirigidas y revisión independiente favorable.
- La base oficial para continuar es el **commit de release `84d974f24836da8df0ee7924b3579f043bfcc94c`, etiqueta `v2.6.11`, código 92**, en `CatholicGPT`. No hace falta reintegrar los lotes ya publicados. Este informe documental no requiere una nueva APK.

## 2. Auditoría de fidelidad: alcance, método y evidencia

La investigación empezó tras detectar que la edición española de San Expedito (072) repetía el bloque común y perdía los particulares de los días. La base 2.6.8 (`d4d433b8800fdb36c051c25871f05495d867969f`) había restituido la estructura e incorporado 277 (triduo) y 278 (novena de letanías). Su fidelidad exacta sigue abierta; no se debe confundir esa primera recuperación con una colación literal. EN/PT de 072 son otras variantes; 277/278 se mantienen solo en ES.

- Examen de 264 entradas únicas, 3224 jornadas, 9672 campos prayer posibles (ES/EN/PT), 9648 no vacíos en la base y 24 vacíos deliberados de 277/278.
- 253 entradas de nueve jornadas; 196 tenían un único cuerpo ES repetido. Es una señal de riesgo, no 196 defectos demostrados: hay novenas auténticas que repiten un texto.
- 27 tandas (26 de diez y una de cuatro), con hallazgo por ID, idioma, testigo, incertidumbre, propuesta y validación pendiente. Los agentes colaboraron por lotes; se integraron los informes tras comprobarlos.
- Causas posibles: importación de bloques comunes sin particulares, extracción de la primera pestaña, cierres duplicados y uso del campo meditation fuera de orden o no narrado. La causa del importador sigue siendo hipótesis, no demostración general.

Documentos: [NOVENA-AUDIT-HANDOFF.md](NOVENA-AUDIT-HANDOFF.md), [NOVENA-AUDIT-CIERRE.md](NOVENA-AUDIT-CIERRE.md), [NOVENA-AUDIT-TRACKER.csv](NOVENA-AUDIT-TRACKER.csv), informes NOVENA-AUDIT-TANDA-02.md a -27.md, [NOVENA-EDITORIAL-TRACKER.csv](NOVENA-EDITORIAL-TRACKER.csv), NOVENA-EDITORIAL-P1-A/B, -PASTORAL, -DERECHOS-A, -PERMISOS y -PROTOCOLO. El cierre de cobertura es `045d1d9e`; la revisión editorial inicial `ca706bcd`. Los estados históricos de esos informes no reemplazan los cambios posteriores.

## 3. Correcciones incorporadas a 2.6.10

El lote `427316a9303c68d751095d596191ab85bcc380f4` y el commit de versión `c1ffca4b1c4cec116e56e8f6453d3803e31bfa42` contienen las correcciones iniciales:

| IDs | Intervención |
| --- | --- |
| 002 | Credo ES y «veneran» D7 de Divina Misericordia. |
| 078, 097, 098, 173, 208 | Pasajes omitidos recuperados por traducción fiel del texto correspondiente ya conservado en otra lengua del catálogo. |
| 128 | Nueve jornadas ES del impreso Murguía de 1882 (Rafael); EN/PT mantienen otra forma breve. |
| 189 | Santa Rita ES: cuatro invocaciones, cada una con PN/AM/Gloria completos. |
| 212 | Retirada del apéndice inglés intruso del texto PT de Pentecostés. |
| 224, 228, 234 | Ángelus con tres AM; Milicia Angélica con quince AM; siete grupos PN/AM/Gloria de José, respectivamente, desarrollados en ES/EN/PT. |
| 239 | Rosario de 54 días: cinco decenas y oraciones propias intercaladas, ciclo 27+27 y seis formularios conservados; las 50 AM siguen indicadas por rúbricas, no individualizadas. |
| 255, 264, 265, 266, 270, 272, 273, 274, 275 | Reordenación de los bloques previamente conservados para lectura y narración, sin duplicar consideraciones. 264/265 siguen siendo selecciones declaradas. |
| 143, 232 | Suspensión editorial de las ediciones problemáticas de Santa Brígida y maldiciones ancestrales, respectivamente. |

La intervención inicial de 275 se corrigió posteriormente conforme a la instrucción de fidelidad de Jose: el texto histórico se conserva y se explica en nota separada. No volver a la redacción intermedia.

**Suspensiones:** 143 (atribución colectiva contraria a CIC 597–598 y Nostra aetate 4) y 232 (edición de 144 días sobre maldiciones ancestrales; CIC 405/1263 y nota CEE de 2024). Se preservaron IDs, dayNumbers y progreso histórico; cuerpos vacíos y ficha informativa impiden uso activo. No constituye condena general de la veneración de Santa Brígida ni de toda oración por la familia. No reactivar automáticamente. Una alternativa requeriría edición adecuada identificada y decisión editorial.

**Resultado de catálogo tras el lote:** 264 registros y procedencias, 3224 jornadas históricas; 262 devociones activas y 3071 jornadas activas. 9189 campos prayer no vacíos, 459 vacíos por suspensión y 24 vacíos por las dos entradas solo ES. Los 264 hashes verifican integridad de bytes, no fidelidad crítica.

Validación del candidato inicial: 13/13 pruebas dirigidas tras resolver falsos negativos CRLF en siete cuerpos; crítica estática favorable de contenido, UI y rutas. La primera publicación 2.6.9 falló al resolver Foojay en GitHub Actions [48458627509](https://github.com/jaldps/Catholic-Hermes/actions/runs/48458627509). No existe APK 2.6.9 publicada; no reintentar ni presentar como release exitosa. Véanse [NOVENA-CORRECTION-REPORT.md](NOVENA-CORRECTION-REPORT.md) y [NOVENA-CORRECTION-PASTORAL.md](NOVENA-CORRECTION-PASTORAL.md).

## 4. Restauración final y política editorial vinculante (2.6.10)

Jose pidió modernizar la ortografía, identificar el original al final del primer día y añadir aclaraciones pastorales al final de las jornadas pertinentes, **sin editorializar el cuerpo de la novena**. También indicó que el cotejo exhaustivo y los contactos no son condiciones universales para publicar cuando la fuente y la solución católica ya están suficientemente resueltas. Esto no autoriza inventar oraciones, ignorar derechos aplicables ni afirmar verificaciones o aprobaciones inexistentes.

El criterio quedó registrado en [EDITORIAL-RULES-1.8.md](../content/EDITORIAL-RULES-1.8.md), §2, regla del 10-12-2026. Distinguir edición histórica, variante, traducción propia, testigo relacionado y limitaciones. No reescribir el sentido teológico ni suprimir meditaciones por su lenguaje histórico. Los textos ausentes no se reconstruyen de memoria.

| ID | Restauración definitiva |
| --- | --- |
| 053 San Antonio de Padua | Variante portuguesa corroborada por Milícia da Imaculada, nueve particulares, Acordaos, responsorio, letanía y comunes; ES/EN traducciones propias. Se conserva la formulación histórica de D3 y la combinación de bienaventuranzas en D9, aclarada separadamente. No se acredita recuperación literal de la anterior edición ES. |
| 113 San Martín de Porres | Formulario de nueve virtudes conservado EN/PT, nueva traducción ES; testigo relacionado Catholic Truth Society, Manila 1963, no idéntico. Tres AM de la variante local, no diez del impreso. Se restaura el lenguaje histórico y se contextualiza fuera del cuerpo. No atribuir a Pérez Hermida. |
| 126 San Peregrino | Antonio Urbano de Cárdenas y Gonzales, Sevilla 1752: prólogo, modo y práctica sacramental, nueve meditaciones con pausas, particulares y comunes, tres AM completas, antífona y colecta. Ortografía modernizada; traducciones propias EN/PT. Mantener «divino Peregrino», «Adorámoste» y lenguaje ascético con aclaraciones D1/7/8/9. La Corona Dolorosa queda referenciada por la rúbrica, no íntegramente reproducida. Se excluyen páginas administrativas. No volver al candidato que omitía meditaciones. |
| 139 Santa Ana | Traducción ES del ciclo de Newark 1919, nueve oraciones particulares, prácticas, jaculatorias y comunes; EN/PT conservan sus variantes previas. Formulaciones históricas restauradas, notas separadas ES D1–9, fuente D1. |
| 275 San Benito de Palermo | Contraste racial histórico conservado con nota D1 sobre igual dignidad y rechazo del prejuicio; tres PN completos en cada jornada/idioma, lecturas en orden. |

Fuentes y decisiones exactas: [NOVENA-RESTORATION-4-REPORT.md](NOVENA-RESTORATION-4-REPORT.md), [NOVENA-RESTORATION-PEREGRINO-FULL.md](NOVENA-RESTORATION-PEREGRINO-FULL.md). Los informes de candidatos anteriores pueden describir reformulaciones ya revertidas. Los cuatro ciclos principales contienen nueve cuerpos distintos en cada idioma (108 combinaciones día/idioma); ello no implica que todas las novenas deban tener nueve textos distintos.

### Implementación y pruebas
- `PrayerModels.kt`: `NovenaDay.editorialNote` (LocalizedText vacío por defecto) y `editorialSourceUrl` (opcional).
- `NovenaCatalog.kt`: coste de caché incluye notas y URL; retrocompatible con cuerpos antiguos.
- `PrayersAndNovenasScreen.kt` / `NovenaDayView`: nota después de la oración, antes de completar; enlace protegido; etiquetas estables `novena_day_editorial_note` y `novena_day_editorial_source`. Compartir incluye nota/fuente separadas; TTS recibe exclusivamente prayerText; sin fallback de idioma de las notas.
- Se preservan IDs, números de día y esquema de progreso. Manifest de hashes actualizado solo donde corresponde; las 264 huellas fueron verificadas.
- Revisión independiente de las restauraciones y de la UI de notas: detectó discrepancias en provenance, enlace de 275 y fórmulas abreviadas; se corrigieron antes de la entrega. La fuente relacionada se distingue del original y no se proclama aprobación eclesiástica.
- Gradle final: 19/19 pruebas dirigidas, cero fallos/errores, BUILD SUCCESSFUL (3m56s). APK local comprobada con los cinco cuerpos finales. Workflow oficial [48464627796](https://github.com/jaldps/Catholic-Hermes/actions/runs/48464627796) exitoso.
- Cotejo OCR y visual parcial de 1752 y 1919: no edición crítica completa. No se inspeccionaron permisos individuales ni se certificó aprobación eclesiástica moderna; tampoco hubo prueba real de voz o instalación.

## 5. Home y lector compartido de rosarios/coronillas (2.6.11)

### Solicitud del dueño y resultado
1. **Home:** «Parroquias cerca de ti» bajo «Liturgia del día» en «Hoy en la Iglesia». Reutiliza el callback onNavigateToChurches de MainApp hacia PARISHES, sin crear otro buscador ni solicitar ubicación al entrar. Las búsquedas por ciudad y cercanía conservan sus permisos y lógica de privacidad.
2. **Feedback táctil:** el lector común antes observaba solo step.bead; las oraciones distintas sobre la cruz, última medalla o cuenta compartida no disparaban el efecto. Ahora observa también el índice de oración. Pulsos cortos para pasos sobre la misma cuenta y guías sin cuentas; patrón largo/numerado al entrar en una cuenta grande diferente. El toque explícito en la cuenta activa responde sin reiniciar su oración. Fallback de 24 ms cuando el efecto nativo KEYBOARD_TAP no está disponible, respetando la configuración háptica del sistema. Los ticks genéricos del reel/mapa/transport siguen deshabilitados para evitar dobles vibraciones.
3. **Reinicio:** botón RestartAlt de 48 dp, accesible, deshabilitado en paso cero. Usa GoTo(0) del reducer existente, detiene narración activa y vuelve arriba; conserva la devoción y misterio seleccionados, demás progresos y preferencias. No introduce confirmación. Decisión de implementación: el reinicio vuelve al modo silencioso.
4. **Default «Por número»:** RosaryLargeBeadFeedback.Default = COUNTED, tanto en lectura persistente como en estado inicial Compose. Null/desconocido → COUNTED; LONG y COUNTED guardados se respetan. No se migran ni pisan preferencias explícitas.
5. **Accesibilidad adicional tras crítica:** se reservan 272 dp mínimos del panel de oración en horizontal (cinco objetivos de 48 dp, huecos y padding). El parámetro minimumMainWidth de AppSupportingPaneLayout mantiene default 220 para otros usos. Solo RosaryScreen pide 272. No se cambia identidad Catholic1 ni se elimina el carácter primario de «Siguiente».

### Archivos del commit 84d974f2

Producción (5):
- app/src/main/java/com/example/data/prefs/UserPreferencesStore.kt
- app/src/main/java/com/example/ui/components/RosaryBeadHaptics.kt
- app/src/main/java/com/example/ui/design/AppComponents.kt
- app/src/main/java/com/example/ui/screens/HomeScreen.kt
- app/src/main/java/com/example/ui/screens/RosaryScreen.kt

Pruebas (5), bajo app/src/test/java/com/example/:
- ChapletFlowTest.kt
- HomePrayerMomentNavigationTest.kt
- RosaryBeadHapticsTest.kt
- RosaryInsetsMainAppTest.kt
- RosaryInteractionTest.kt

Versión: tools/hermes-preview.gradle, 91/2.6.10 → 92/2.6.11. Total 11 archivos, 146 inserciones, 34 eliminaciones. No cambios en las oraciones, modelo de guía, firma, applicationId ni base de datos. Commit integrado mediante push atómico fast-forward a `CatholicGPT` y `ext/novena-editorial-review`.

### Evidencia definitiva

| Clase | Pruebas | Fallos/errores |
| --- | ---: | ---: |
| ChapletFlowTest (reinicio de coronilla seleccionada) | 1 | 0 |
| HomePrayerMomentNavigationTest (ida a finder y vuelta) | 1 | 0 |
| RosaryBeadHapticsTest (default y waveforms, pasos compartidos) | 6 | 0 |
| RosaryInsetsMainAppTest (insets y cinco objetivos con 600×360 dp, recorte izq./navbar der.) | 2 | 0 |
| RosaryInteractionTest (persistencia/reinicio y 320 dp/200 %; seis valores históricos DesignLanguage) | 12 | 0 |
| RosaryReaderCaptureTest (horizontal y lectura estrecha con letra grande) | 2 | 0 |
| **Total final** | **24** | **0** |

Sesión 15728: assembleDebug + pruebas dirigidas, BUILD SUCCESSFUL in 10m25s, 49 tareas (10 ejecutadas, 39 al día), XML 10-12-2026 11:54:50 hora del host. Ejecuciones previas 55013 (20/20) y 73744 (2/2 capturas adicionales) son antecedentes, no se suman a las 24 finales. No se lanzó suite completa.

Crítico independiente worker-3, solo lectura: revisó AGENTS, especificación Catholic1 y skills Android/accesibilidad/layout/motion. GO funcional para Home, reducer, preferencias y feedback; observó riesgo de panel demasiado estrecho. Se inspeccionaron las capturas 04-misericordia-horizontal.png y 05-lectura-letra-grande.png, con cinco controles completos, texto legible, Next dorado y sin solapamiento. Se añadió reserva explícita de ancho y prueba de insets extremos y se obtuvo GO estático final. Las capturas locales están en app/build/screenshots/rosary-2.6.11/; no se versionan binarios de captura. Matiz no bloqueante: si otro caller utiliza minimumMainWidth con endActions, habría que descontar esas acciones al reservar ancho; no afecta al lector actual (endActions=null). Separación de 4 dp es la del componente previo; 8 dp es recomendación futura, no requisito aprobado. Las transiciones muy rápidas pueden coalescer efectos o interrumpir vibraciones largas; no se promete comportamiento perfecto en hardware.

No se comprobó motor físico, TalkBack, narración audible al reiniciar ni instalación de actualización en dispositivo. ADB devolvió lista vacía. Las pruebas de lógica no son prueba de intensidad o percepción del motor. Las capturas son fixtures Compose/Robolectric, no capturas de teléfono de Jose.

## 6. Releases, identidad y reproducibilidad

Repositorio oficial: https://github.com/jaldps/Catholic-Hermes . Ramas de código en el cierre de implementación: CatholicGPT y ext/novena-editorial-review @ 84d974f2. Las etiquetas apuntan a sus commits respectivos; no sobrescribirlas. Los dos assets fueron comprobados de nuevo por API GitHub al redactar este informe.

| Versión | Estado | Commit de release | Código | Run |
| --- | --- | --- | --- | --- |
| 2.6.8 | Base anterior de auditoría | d4d433b8 | 89 | 48433045872 |
| 2.6.9 | Falló la publicación; cambios incorporados en 2.6.10 | c1ffca4b | 90 | 48458627509 |
| 2.6.10 | Publicada, prerelease | 8edbe7fc63b6c130046659d3212c499bebfa7139 | 91 | 48464627796 |
| 2.6.11 | Publicada, prerelease; actual | 84d974f24836da8df0ee7924b3579f043bfcc94c | 92 | 48578601117 |

**2.6.10:** [release](https://github.com/jaldps/Catholic-Hermes/releases/tag/v2.6.10) · [APK](https://github.com/jaldps/Catholic-Hermes/releases/download/v2.6.10/Catholic1-2.6.10.apk). Publicada 2026-12-10 03:34:58 UTC. 156383296 bytes. SHA-256 `732788e4eab186461024d1a9f071fe109e60448405de810aeffa5688e62d6c19`.

**2.6.11:** [release](https://github.com/jaldps/Catholic-Hermes/releases/tag/v2.6.11) · [APK](https://github.com/jaldps/Catholic-Hermes/releases/download/v2.6.11/Catholic1-2.6.11.apk). Publicada 2026-12-10 15:23:43 UTC. 156386552 bytes. SHA-256 `6982f8b4d3a3072aa89f9c82855487cabe9af630cdfe0bdcb9be5001b1274fee`. [Workflow](https://github.com/jaldps/Catholic-Hermes/actions/runs/48578601117), job 149265779536, concluido success, verificación de firma/paquete y publicación success. Tag y headSha coinciden. El digest del asset coincide con las notas de publicación; no se descargó de nuevo para una segunda verificación independiente de bytes.

Package de actualización: `com.aistudio.sanctafides.qvmrpx.hermespreview`. Certificado SHA-256 esperado y comprobado por workflow: `b634b6b8a98206f9f5a7251b892103e5ddc504ef38a7cc84a0330e4e612c83d9`. No se modificó la clave, applicationId de producción ni signing. La APK local debug ordinaria no sustituye al asset firmado de Releases.

Workflow existente: .github/workflows/release-hermes-apk.yml (push a CatholicGPT que modifique tools/hermes-preview.gradle o workflow, o dispatch manual); Java 21, SDK 36.1, Gradle 9.3.1. En 2.6.10 y 2.6.11 quedaron anotaciones de deprecación Node.js 20 de gradle/actions/setup-gradle@v4 y de KSP ApplicationManager.getApplication() null, no bloqueantes; no alterar infraestructura por ellas sin diagnóstico. Las dos releases finalizaron con éxito.

## 7. Pendientes para el coordinador (no nuevos encargos aprobados)

### Prioridad práctica
- Pedir a Jose, si corresponde en el ciclo habitual de evaluación, comprobación física de 2.6.11: instalación sobre versión anterior, acceso a parroquias y permisos, crucifijo/medalla final/avances en la misma cuenta, guías sin cuentas, grupos de pulsos, reinicio con narración, preferencias guardadas y progreso de otras devociones. No repetir compilaciones ya verdes sin motivo.
- Revisar las siguientes omisiones de contenido confirmadas o fuertes candidatos a restauración, sin inventar textos ni asumir equivalencia entre variantes: 096 Don Bosco, 122 Pedro Calungsod, 127 Pier Giorgio Frassati, 132 San Sebastián PT, 210 Sagrado Corazón PT, 215 Niño de Atocha. Recuperar edición y particulares completos; conservar IDs.
- Otras omisiones/terminaciones: 077, 111, 158, 161, 168, 174, 176, 178, 185, 202, 204; 062 y EN 047/054. Citas/atribuciones: 103, 201, 217. Revisar el testigo original de 072/277/278. Variantes históricas: 023, 035, 043, 104.
- Rúbricas, calendario y contadores: 235, 237, 226, 220, 238, 269, 267; 239 conserva la limitación explícita de decenas por rúbrica. Narración de meditaciones de 262/263. Diferenciar fallo probado de mera diferencia de edición.
- Mantener suspensiones 143/232 hasta decisión fundada; registrar fuentes y derechos de futuras alternativas. Los rastreos y cotejos pendientes no son un veto universal a publicar otros cambios correctos.
- No reabrir la restauración ya entregada 053/113/126/139/275 ni los cambios de rosario/Home sin una incidencia concreta. No reintegrar el mapa/browser descartado de parroquias de 2.6.5/2.6.6. Leer [PARISH-GLOBAL-DIRECTORY-HANDOFF.md](PARISH-GLOBAL-DIRECTORY-HANDOFF.md) y [COORDINACION-CHATY.md](COORDINACION-CHATY.md); los demás encargos históricos siguen su propio estado.

### Reglas operativas
- AGENTS.md y docs/design/CATHOLIC1.md prevalecen: identidad única navy/dorado/marfil, superficies opacas, día/noche/sistema, títulos/lectura según tipografías existentes, sin diseños paralelos. Preservar IDs, test tags y progreso.
- Workspace Windows existente: /catholic-hermes-work/repo. No crear worktrees ni lanzar Gradle en paralelo. Mutex Global\CatholicHermesGradle, flags --no-daemon --max-workers=1 --no-configuration-cache --console=plain. Solo pruebas dirigidas; revisión independiente y capturas según AGENTS.
- Siete assets (262,263,267,268,269,271,276) pueden aparecer modificados por CRLF/LF aunque no haya diff semántico; se verificaron históricamente sus bytes normalizados y se excluyeron explícitamente de commits. No hacer git add -A, reset indiscriminado ni revalidar hashes incorrectos. Al redactar este informe git diff --name-only no devolvió cambios; comprobar estado actual antes de editar.
- No ejecutar scripts históricos no idempotentes de audit-staging/; los cuerpos definitivos ya están integrados. No alterar secrets, firma, applicationId o releases históricos. Versionar APK solo en Releases, no en Git. Confirmar run success, tag, asset, tamaño, digest y firma antes de anunciar publicación.
- Las decisiones de alcance implementadas por Chaty (reinicio sin diálogo y con silencio, pulso por oración, preservar elección LONG explícita, reserva de 272 dp, no permiso automático) se documentan arriba; no equivalen a nuevos requisitos de Jose.

## 8. Veredicto de traspaso

**Cerrado y publicado:** auditoría estructural como cobertura, correcciones iniciales integradas, restauración final 2.6.10 y cuatro mejoras solicitadas de 2.6.11 con ajuste de accesibilidad. **Abierto:** fidelidad de los casos restantes del tracker, comprobaciones físicas, derechos no comprobados individualmente y mantenimiento no bloqueante. El coordinador puede continuar desde CatholicGPT/v2.6.11 sin reconstruir ni repetir estas entregas. La última versión firmada verificada es 2.6.11.
