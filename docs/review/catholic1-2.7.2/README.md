# Catholic1 2.7.2 · Auditoría crítica independiente

Auditoría funcional, técnica, visual, litúrgica, teológica, de accesibilidad, privacidad y rendimiento de Catholic1 2.7.2,
con prioridad en Vida Católica y en el amplificador de voz de Mi oratorio.

- **Base:** CatholicGPT `bb112e6e` (2.7.2, código 101).
- **Esta rama:** `ext/critico-catholic1-272`. Solo añade pruebas, herramientas de diagnóstico, capturas, evidencia e informes.
- **Candidato del amplificador:** rama `ext/critico-272-oratorio-bt` (cambio de producción propuesto, para revisión del
  Coordinador; sin APK).
- **Revisión hecha por una IA.** No es una aprobación eclesiástica ni una revisión teológica humana.

Empieza por el [resumen ejecutivo](EXECUTIVE-SUMMARY.md).

## Informes

| Documento | Contenido |
|---|---|
| [EXECUTIVE-SUMMARY.md](EXECUTIVE-SUMMARY.md) | Veredicto, cifras, riesgos prioritarios, recomendación del amplificador y plan |
| [FUNCTIONAL-AUDIT.md](FUNCTIONAL-AUDIT.md) | Misa (fuentes Vaticano/API/Mixta, guía), Mi camino, planes, itinerarios, Misericordia, oración con el Evangelio, santos, calendario, Horas |
| [VISUAL-AUDIT.md](VISUAL-AUDIT.md) | Matriz de tamaños, idiomas, temas, texto grande, navegación, recortes, teclado; crítica visual profesional |
| [AUDIO-LATENCY.md](AUDIO-LATENCY.md) | Amplificador: seguridad, privacidad, latencia, alternativas A–E, recomendación, fases, candidato |
| [PRIVACY.md](PRIVACY.md) | Datos personales, copias, permisos, distribución |
| [ACCESSIBILITY.md](ACCESSIBILITY.md) | Lectores de pantalla, contraste, texto grande, objetivos táctiles |
| [THEOLOGICAL-REVIEW.md](THEOLOGICAL-REVIEW.md) | 15 lecciones, preguntas, itinerarios, calendario (159 candidatos C04V, concesión 33) |
| [PERFORMANCE.md](PERFORMANCE.md) | Arranque, memoria, coste de procesado, hallazgos de rendimiento |
| [MISSAL-SOURCES.md](MISSAL-SOURCES.md) | Fuentes alternativas para la Misa del día, con su licencia |
| [VOICES.md](VOICES.md) | 6 voces por idioma con licencia verificada y muestras en [voces-muestras/](voces-muestras/) |
| [REGRESSION-TESTS.md](REGRESSION-TESTS.md) | Todas las pruebas ejecutadas, con resultado y ejecución de CI |
| [HARDWARE-PENDING.md](HARDWARE-PENDING.md) | Lo que exige un teléfono real, con protocolo y criterio de aceptación |
| [IMPLEMENTATION-PLAN.md](IMPLEMENTATION-PLAN.md) | Tareas paralelas para la siguiente versión, con archivos reservados |
| [notas/](notas/) | Fichas completas (15 campos) y tablas de comprobaciones por área |
| [screenshots/](screenshots/) | 93 capturas de la matriz visual (Robolectric) y de la guía de Misa |
| [evidence/ci/](evidence/ci/) | XML, registros, volcados y archivos de cada ejecución de CI (`run-<id>/RUN.md` enlaza a GitHub) |

## Método

Cada comprobación se clasifica como PASS, FAIL, PARTIAL, BLOCKED o HARDWARE REQUIRED, e indica si es **inspección
estática**, **fuente externa**, **simulación**, **prueba ejecutada** o **medición física**. En esta auditoría no hay
mediciones físicas: no se usó ningún teléfono.

El SDK de Android no se podía descargar en el entorno de trabajo, así que todo lo ejecutado corrió en GitHub Actions con
el flujo propio de esta rama, [`.github/workflows/critico-check.yml`](../../../.github/workflows/critico-check.yml):

- pruebas JVM con Robolectric 4.16.1 (listas dirigidas en `tools/review-272/ci/`, sin la suite completa, como pide AGENTS.md);
- capturas de la matriz visual;
- emulador Android 14 x86_64 con KVM: pruebas instrumentadas de audio, arranques, memoria, navegación con uiautomator en
  gestos, 3 botones, tema oscuro, texto al 130 % y 200 % y horizontal, y revocación del permiso de micrófono;
- generación de muestras de voz con sherpa-onnx desde las descargas oficiales, con huellas SHA-256.

Para compilar en CI se genera una clave de depuración desechable en cada ejecución; no es la clave de publicación ni la
de la versión preliminar, y se borra al terminar.

Severidades: **P0** bloquea o pone en riesgo datos o salud; **P1** error importante que el usuario nota o que expone
datos; **P2** defecto claro con solución; **P3** mejora.

## Herramientas añadidas

`tools/review-272/`: preparación de Robolectric, ejecución por lotes, resumen de resultados, guion de emulador y
navegación (`emulator_audit.sh`, `emu_drive.py`), generación de muestras de voz (`voice_samples.py`) y listas de pruebas.
Pruebas nuevas en `app/src/test` (simulación y procesado del amplificador, reproducciones de hallazgos) y en
`app/src/androidTest` (`OratoryVoiceDeviceProbeTest`).
