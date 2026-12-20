# Encargo para la otra instancia de Claude (Opus) · F02 · Las 15 lecciones heredadas de Estudio

Una sola meta. Pega este archivo entero en Claude Code con **Opus**. Trabaja en orden a → b → c → d y **haz push al
terminar cada subentrega**: si se acaba la cuota, lo terminado queda utilizable y el coordinador sigue desde ahí.

## Contexto

Repositorio `jaldps/Catholic-Hermes`. Parte de la rama **`ext/vida-catolica`** y crea `ext/vida-f02`. Lee, en este orden:
`AGENTS.md`, `docs/projects/vida-catolica/README.md`, la ficha **F02** de `docs/projects/vida-catolica/04-formacion.md`
(es tu especificación completa), `docs/projects/vida-catolica/05-verificacion.md` (fuentes, derechos e informe) y
`docs/content/EDITORIAL-RULES-1.8.md`.

## Límites

- No fusiones, no cambies la versión, no toques `dist/`, firma ni workflows. No ejecutes la batería completa de
  pruebas (AGENTS.md). Si no tienes entorno Android, haz push: GitHub Actions («Vida check») compila, corre las clases
  de `docs/projects/vida-catolica/ci/pruebas/*.txt` y genera un APK de prueba. Añade tus clases en
  `docs/projects/vida-catolica/ci/pruebas/f02.txt`.
- Solo tú editas `ScriptureStudyData.kt` y `ScriptureStudyScreen.kt` en esta tanda. No toques `BibleScreen.kt`,
  `MainApp.kt` ni datos de calendario, Misa o Santos (son de otros encargos).
- No cambies IDs de lecciones, el orden heredado, el curso activo, notas, progreso ni la numeración de salmos.
- No compongas oraciones, citas de santos ni traducciones oficiales. Cada afirmación nueva lleva documento y apartado
  verificables (Catecismo con número exacto, documento magisterial con párrafo). Si no puedes verificar, deja la
  referencia comprobable o no amplíes.

## Entregas

- **F02a · Infraestructura:** referencias estructuradas y etiqueta localizada (`studyScriptureLabel`) para las 40
  lecciones de los 8 itinerarios; prueba parametrizada. Ninguna etiqueta en castellano heredada en EN/PT.
- **F02b · Sacramentos:** `sac_1_baptism` … `sac_6_vocation`.
- **F02c · Parábolas:** `par_1_sower` … `par_6_pharisee_tax_collector` (Mt 13,24–30.36–43 en dos fragmentos).
- **F02d · Enseñanza apostólica:** `apo_1_justification`, `apo_2_charity`, `apo_3_spiritual_armor`.

Haz primero **una** lección de referencia completa (b1) y revisa el formato antes de repetirlo.

## Al terminar cada subentrega

Push de `ext/vida-f02` y actualiza `docs/projects/vida-catolica/informes/F02.md` con el esquema de 05-verificacion.md
y la matriz de lecciones (lección, idioma, referencias resueltas, fuente, revisión pendiente). Termina con un resumen
de 5 líneas para Jose: qué subentregas quedaron hechas, SHA y qué falta.
