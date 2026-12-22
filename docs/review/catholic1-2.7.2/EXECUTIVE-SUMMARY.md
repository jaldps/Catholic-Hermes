# Resumen ejecutivo · Catholic1 2.7.2

**Base auditada:** CatholicGPT `bb112e6e`, versión 2.7.2 (código 101). No había commits posteriores en CatholicGPT al empezar.
**Ramas de esta entrega:** `ext/critico-catholic1-272` (auditoría, pruebas, herramientas e informes) y
`ext/critico-272-oratorio-bt` (candidato del amplificador, a partir del trabajo de Codex). No se tocó CatholicGPT, main,
la versión, las firmas, las claves ni las APK publicadas. No se publicó ninguna APK.

**Revisión hecha por una IA.** Los apartados teológicos y litúrgicos señalan dudas y posibles errores para que los revise una
persona competente. No son una aprobación eclesiástica ni una revisión teológica humana. No se modificó ningún texto
bíblico, oración ni cita del Catecismo.

## Veredicto

La 2.7.2 es una versión sólida en lo esencial: la regresión dirigida pasa 534 de 535 pruebas, el amplificador no deja salir
la voz por el altavoz en ninguno de los escenarios simulados y no se encontró ningún fallo P0. Hay cinco problemas P1 que
conviene corregir antes de la siguiente publicación: dos en las lecturas de Misa, uno teológico, uno de privacidad de la
distribución y uno del amplificador.

## Cifras

| | Total | PASS | FAIL | BLOCKED |
|---|---|---|---|---|
| Pruebas ejecutadas sobre 2.7.2 (CI, ver REGRESSION-TESTS.md) | 712 | 699 | 12 | 1 |

De los 12 fallos, 9 son pruebas de reproducción escritas para demostrar hallazgos estáticos (su fallo confirma el
hallazgo), 2 son del amplificador (VOZA-01, VOZA-03) y 1 es una regresión de la primera vista de Misa
(`SuggestionGospelJumpTest`, reproducida en dos ejecuciones). El bloqueo es un error del arnés de capturas en una identidad
retirada.

Comprobaciones por inspección estática o con fuente externa (sin ejecutar): 343, con 228 PASS, 56 FAIL, 35 PARCIAL,
11 BLOCKED y 13 HARDWARE REQUIRED; el detalle está en cada nota de `notas/`. Lo que necesita teléfono está en HARDWARE-PENDING.md.

Hallazgos: **91** (0 P0 · 5 P1 · 28 P2 · 58 P3), cada uno con su ficha de 15 campos. Algunos LAT (fuentes de latencia)
y VOZA (amplificador) describen el mismo problema desde dos ángulos.

## Riesgos prioritarios (P1)

| ID | Qué pasa | Cómo se sabe |
|---|---|---|
| MISA-01 | Encabezados como «segunda carta» o «Second Book» hacen que la 1.ª lectura se tome como 2.ª o como variante | prueba de reproducción, FAIL |
| MISA-02 | En PT, «Início da … Carta» no se reconoce: se pierde la 1.ª lectura (también «Comienzo de la …» en ES) | prueba de reproducción, FAIL |
| TEO-01 | La pregunta 52 presenta el carácter sacrificial de la Misa como «interpretación teológica» (CEC 1366–1367 lo enseña como doctrina) | inspección; requiere revisión humana |
| PRIV-01 | La APK distribuida es depurable: con el teléfono desbloqueado y la depuración USB activa, `run-as` permite copiar en silencio la base de datos del diario | inspección del flujo de publicación |
| VOZA-01 | Si entra una llamada mientras se usa el amplificador, el micrófono sigue abierto | simulación, FAIL a 1,5 s |

Entre los P2 destacan: la primera vista de Misa tapa el botón dorado con la barra de lectura (VIS-01, medido en el emulador),
márgenes inferiores que no respetan la barra de gestos en varias hojas (UI-01, UI-02), santos mal encontrados en PT
(CAL-03), tres voces del catálogo con licencia no comercial o sin derivados (VOZ-01) y Mi oratorio sin participar en el foco
de audio (VOZA-03).

## Amplificador Bluetooth · recomendación

1. **Integrar el candidato `ext/critico-272-oratorio-bt`** después de una prueba de 10 minutos en un teléfono real. Termina
   el trabajo de Codex (cola adaptativa) y lo extiende: bloques de ~5 ms a la medida del dispositivo, cola corta también con
   cable, paradas inmediatas ante llamadas, cambios de ruta y captura silenciada, `VOICE_PERFORMANCE`, captura marcada como
   privada, espera Bluetooth de 10 s, LE Audio a 32 kHz cuando el equipo lo ofrece y un limitador limpio en lugar de la curva
   que distorsionaba (del 6,76 % al 0,005 % de distorsión armónica con 8× a −30 dBFS). En su lote de CI pasa 34 de 34 pruebas (run 51189416247).
   La única que fallaba era el foco de audio, y el propietario decidió no pedirlo: la voz se mezcla encima de la música y
   los efectos. La prueba del candidato vigila ahora esa decisión.
2. **No prometer que desaparezca el retraso con Bluetooth.** La app solo controla su propia cola. El enlace inalámbrico
   añade su latencia, que con auriculares clásicos (SCO/HFP) puede percibirse como eco. LE Audio es la mejor opción
   inalámbrica; el cable es lo más natural.
3. **Oboe/AAudio solo si hace falta,** para cable/USB en API 28+ y detrás de un interruptor, si tras medir el candidato con
   cable sigue por encima de unos 30 ms. No se construyó el prototipo porque añade NDK y C++ y su beneficio no se puede
   medir sin teléfono.
4. **No usar el micrófono del teléfono con auriculares A2DP**: más retraso y peor privacidad.

Nada de lo anterior está medido en milisegundos reales. Las cifras son de simulación y de emulador, que no concede la ruta
de baja latencia.

## Voces

Muestras escuchables de 17 voces con sus huellas SHA-256 en `voces-muestras/`. Solo el inglés tiene 6 voces expresivas con
licencia sin restricciones (Kokoro, Apache-2.0). En español y portugués de Brasil hay 3 de 6 con licencia libre (Kokoro y
Piper CC0); completar a 6 exige Supertonic 3 (licencia OpenRAIL-M: gratuita, con restricciones de uso y obligación de avisar
de que la voz es sintética) o aceptar menos voces. Detalle en VOICES.md.

## Plan para la siguiente versión

Ocho tareas paralelas (lote A) y diez dependientes (lote B) en IMPLEMENTATION-PLAN.md, cada una con sus archivos reservados y
su prueba de aceptación. Primero: amplificador (A1), encabezados de Misa (A2), primera vista de Misa (A3) y APK no depurable
(A6).
