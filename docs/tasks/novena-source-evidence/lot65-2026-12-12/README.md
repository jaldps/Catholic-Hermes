# Lote 65 · guardas de cuerpo y conciliación por duración efectiva

Base a0e7c1ff228f79aadf19820ccfff5f92f8014acf. Solo rama ext/novena-restoration-r2.

## Intervenciones y evidencia

015 ES: las nueve jornadas tienen 16 párrafos normalizados, rúbrica en p5 y tres Avemarías completas e idénticas en p6–8 (índices desde cero); guardas de cuerpo completo por ID/idioma, conservación de writtenParagraphs y narración sin expansión. La primera generación exigía erróneamente 23 párrafos; se corrigió a partir del cuerpo real. 015 PT continúa reservada. 016 EN/PT: nueve cuerpos de 31 párrafos por idioma, bloque Rosario p12–30, ancla p12. Enlace contextual, nunca segunda recitación, ni contador nuevo ni finalización automática. Guardas para todos los párrafos, ID e idioma; 016 ES sin enlace inferido. No se modificó ningún activo.

Sesión 92192: assembleDebug y 14 clases dirigidas bajo Global\CatholicHermesGradle; BUILD SUCCESSFUL 17m36s, exit 0, 65/65 métodos, 14 XML originales, tres marcadores. Primer intento del runner falló al construir el predicado PowerShell, antes de Gradle; corregido sin rebajar expectativas. Pruebas de mutación de todos los párrafos, fórmulas escritas, identidad, estado acotado e incompatible, narración exacta, navegación Rosario y regresiones de G2/índice/contadores/integridad/procedencia/progreso/respaldo/intenciones. Las pruebas de navegación y restauración general complementan las dos pruebas nuevas; no se afirma nueva prueba física o de audio audible. Las siete capturas de las regresiones del mismo intervalo de ejecución fueron recuperadas antes de la siguiente compilación, con huellas, bytes y fecha; son Robolectric, no dispositivo.

Sesión 1836: verificación acumulada exit 0. El primer conciliador falló por encapsular el array JSON en PowerShell 5.1; se corrigió sin omitir comprobaciones. Los CSV históricos conservan sus hashes:

- lot64/runtime-coverage.csv: 68d9ba099dd7ca691b09be4f0f795c58f4d4997c43a68171652106b613d13c11 (586 verificadas, 2 reservas históricamente clasificadas como ordinarias).
- lot59/special-duration-coverage.csv: d5eecb4d62dac911cd4f8d71b5360697e0bd92a9e7ab98f6d644ef0b46bc142e (18 verificadas, 1302 jornadas).
- duration-coverage.csv: 31d2e8db029ed6d80059ad6facf7bc501d06c6fe8b29f49815d8628995fd610d.
- contextual-links.csv: 306d722320b45b673a770d9f61a2c270b6b8d22099a27fb0566ace98abc220c5.
- outside-counter-inventory.csv: 69f22476781bcb06617c6d74f624547266a19033181ebfa91bfd8c509ad0e213.

Partición sin duplicidades: 587/587 ordinarias (5283 jornadas), 18/20 especiales (1302 verificadas, 550 reservadas: 238 EN/PT 275 jornadas cada una), 161 fuera del inventario ritual, de las cuales dos tienen enlace contextual comprobado. Total 605/607 inventariadas, 6585 jornadas rituales; 768 pares no excluidos. 238 ES no se acredita. Los especiales verificados son 220 (275), 226 (46), 235 (26), 239 (54), 240 (30), 277 (3), en tres idiomas. No se añade cobertura ritual por el enlace. No es cobertura de excelencia ni certificación integral.

## Reproducción

En la raíz del repositorio, PowerShell 5.1:

```powershell
$d='docs/tasks/novena-source-evidence/lot65-2026-12-12'
$u=[Text.Encoding]::UTF8
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path "$d/VerifyLot65.ps1").Path,$u))) -Runs @('first')
```

Para ejecutar de nuevo por revisión independiente, usar RunTargetedTests.ps1 con nombre de ejecución nuevo, no sobrescribir first; requiere mutex Global\CatholicHermesGradle. El verificador reconstruye las guardas y los inventarios, encadena las pruebas históricas, comprueba XML y marcadores, verifica los 256 activos no excluidos, fixture 264, matriz 792 y cola 18+14. No usar -Apply para alterar evidencia existente. Sin modificación de 012/262/263/267/268/269/271/276; flags H, siete modificaciones ajenas preservadas. Sin cambio de metadatos, derechos o certificación, ni integración oficial ni publicación. Las seis fases siguen abiertas.
