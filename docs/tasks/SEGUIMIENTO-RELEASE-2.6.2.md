# Seguimiento de publicación 2.6.2 · 7-dic-2026

Jose pide revisar los encargos de Codex y Hermes y publicar 2.6.2 cuando todo esté bien. Comprobación de coordinación, no veredicto del crítico independiente.

## Codex · remates 7

Revisado de solo lectura `origin/ext/fix-remates-codex-7` @ `cb1b46d0`, diff contra la base común y [REPORT y lámina del autor](https://github.com/jaldps/Catholic-Hermes/blob/cb1b46d0/docs/tasks/FIX-REMATES-CODEX-7-REPORT.md).

| Encargo | Comprobación |
|---|---|
| Inicio al 200% | HomeScreen: anillo centrado, columna, Spacer 18dp, acción de bloque conservada. Cuatro vistas ES/PT día/noche a 360×1120dp muestran el texto entero. |
| Filas con palabras partidas | HomeScreen y WeeklyMercy retiran iconos decorativos solo al 200%. Capturas al 100% conservan iconos. |
| Fecha de las capturas | CatholicDataRepository usa dateProvider para el Rosario; rememberToday y rememberLifecycleClock respetan fecha del arnés; MonthCalendar recibe today para mes y etiquetas. Lámina del 6-dic: misterios gloriosos, calendario de diciembre con 6 destacado, dock violeta, pregunta de Doctrina. |
| Título genérico de santo | DevotionsAndHistoryData: «Del Martirologio Romano» y equivalentes EN/PT, separado de la fecha y sin repetir «Santo del día». Lámina ES/PT de día. |
| REPORT de remates 6 | Aclara que se redujo el Spacer, no el margen lateral. |

Lámina de 14 vistas inspeccionada. El autor declara 56/56 pruebas dirigidas y assembleDebug correcto. No se repitió Gradle ni se verificaron sus XML locales: esta es una comprobación preliminar favorable, no aprobación. El crítico independiente de Hermes sigue pendiente. El intento anterior de abrir una sesión crítica separada no reportó a tiempo; no se simula un veredicto. No se detectó un bloqueante en el alcance estático revisado.

Antes de integrar, comprobar solapamientos con el cierre de interfaz en HomeScreen.kt, HabitsAndVirtuesScreen.kt y FullAppScreenshotTest.kt. No se realizó merge ni se modificaron ramas de autor.

## Hermes

Fetch de ambos remotos y consulta de refs de cierre y revisión:

- No hay rama remota `ext/fix-cierre-hermes` publicada, ni nuevo veredicto visible de remates 7. No se infiere el estado de trabajo local de Hermes.
- `fork/ext/novena-translations` @ `6336a40a` es ancestro de CatholicGPT; traducción anterior integrada. No hay entrega nueva de fuente completa de la novena.
- En CatholicGPT, el índice contiene 262 entradas, 211 con descripción PT que empieza «Santo padroeiro». Confirmados 001.json y 010.json (Chiara y Guadalupe).
- En 215.json persisten las erratas auditadas, entre ellas conñado, dul ces, tod los, Celebtre, necesdades y miestra, y las cadenas PT/EN objeto de L1–L4. La comprobación fue de cadenas, no una nueva revisión integral de traducción.
- Quedan los puntos de avisos, Confesión y coronillas PT-BR del buzón vigente. No se duplicó el encargo ni se inventaron textos.
- `fork/ext/T-069` @ `8723faca` conserva entrega del 29-nov. No contiene carpeta 2026-12-07-v261 ni evidencia nueva de teléfono.

## Puerta de publicación

| Entrega | Estado |
|---|---|
| Remates 7 Codex | Comprobación preliminar favorable, crítico independiente pendiente |
| Cierre de contenido Hermes | Sin entrega remota nueva |
| FIX-5f Chaty (`e50dd6f1`) | Revisión independiente Codex pendiente |
| Cierre doctrinal Chaty (`dafbb1ee`) | Revisión independiente Codex pendiente |
| Cierre interfaz Chaty (`1ba8df05`) | Evidencia de estados internos y revisión independiente pendientes |

CatholicGPT @ f68fc9c6 sigue en versión 2.6.1, código 82; no existe tag remoto v2.6.2 en la comprobación. No se cambia la versión ni se publica una release mientras no se cumpla la condición del dueño. Tras las entregas y veredictos, integración por coordinador autorizado (nunca auto-integración de ramas propias), compilación dirigida, release firmada y verificación de SHA-256, certificado y tamaño. La prueba de teléfono sigue sin acreditarse.
