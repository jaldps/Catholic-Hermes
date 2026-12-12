# Lote 58 — Rúbricas residuales y fórmulas escritas

Base: `689cd95ed4ce5fd46815aa9abe24ddba91eaf342`; rama exclusiva `ext/novena-restoration-r2`.

## Alcance material

| Archivo | Idiomas | Regla local |
|---|---|---|
| 005 | ES/EN/PT | Una AM en p9 (índice cero); Gloria responsorial escrito intacto |
| 208 | ES/PT | Gloria, PN y AM en p6,9,11; once invocaciones Viva Cristo Rey y cierre conservados |
| 189 | ES | Cuatro ciclos FHG escritos, en p8–10,12–14,16–18,20–22 |
| 231 | ES/EN/PT | Tres AM escritas en párrafos múltiples; controles en sus finales, no una cuenta por línea |

Nueve pares y 81 jornadas: cinco expansiones explícitas nuevas y cuatro controles nuevos sobre fórmulas ya escritas. `GenerateResidualRituals.ps1` reproduce código y evidencia sin escribir por defecto. `-Write` es histórico, restringido a la base y a destinos inexistentes. Guardas por ID/idioma y SHA del cuerpo normalizado completo; rechazo cerrado, sin extrapolar la rúbrica EN de 208. Audio textual preservado en los cuatro pares escritos, sin duplicaciones; no modifica activos, fixture, procedencia, matriz, cola, fechas, intenciones ni progreso. No se adopta texto externo ni se modifica el estado documental de Rita EN/PT.

## Validación y reproducción

- Generación 27547 exit 0; primer intento 44515 falló por anidación del array de ConvertFrom-Json en PS5.1, corregida sin cambiar los textos.
- 27537: `assembleDebug` completado, compilación de tests fallida por tipo de `String.zip`; exit 1, sin XML. Extracto de diagnóstico y registro conservados. Corrección exclusiva a `toList().zip` en test.
- 34332: 38 métodos en once clases, 37 aprobados, un fallo en expectativa histórica de narración literal de Natividad D4/D9; nueve marcadores emitidos por el test nuevo, 81 jornadas aprobadas. XML y hashes originales preservados. Se exige ahora la única AM en p9, el resto exacto, nota excluida de audio y compartir intacto; no se reducen los controles históricos.
- 69615: repetición dirigida de NovenaPhase3Lot14Test, 2/2, exit 0, 3m17s; se observó excepción secundaria AWT de KSP sin impedir el resultado exitoso. No es una única ejecución de 38 métodos sin fallos: son 38 métodos finales aprobados, once clases, doce XML originales acumulados. No se cambió producción después del assemble inicial. Los avisos de deprecación/nullabilidad no se corrigen aquí.
- `RunTargetedTests.ps1` guarda XML nuevos bajo mutex `Global\CatholicHermesGradle`. Ejecutar desde raíz con identificador de corrida nuevo; no sustituir originales. `VerifyLot58.ps1` compara inventario y XML (incluido fallo previo); `-Apply` crea inventario ausente, no sustituye uno existente. Ejecución 24193 exit 0: 256 activos no excluidos, 264 entradas fixture, 792 matriz, cola 18+14, ocho flags protegidos, siete modificaciones ajenas, 520/522 ordinarias y 12/12 especiales sin duplicidad. Las reservas 238 EN/PT siguen vigentes.

SHA-256:

- Código generado: `ec6caffdde5b353e97e081046c8c612cabf1a70c4ca179819fdcd702cbaa825a`
- Cuerpos: `aeac59e896b000cad0176657388b208492a2f25892ec9c49a43c4c34b104ea85`
- Inventario ordinario: `9e5c43630d0dacf385c8ebd70f7ec512a6b7e640068bad2a7e4a7706964f4090`
- Inventario especial lote 57: `d2f140a0bc00287cd6fa4f94b1143c2b9d8dfdca7fbfecede24c66b791c3e1d8`
- Matriz vigente lote 56: `4532921c64a1906567507d1685eba4cdba92e381fe31114d78f43c410deb96bf`
- Cola vigente lote 56: `2805a86be24aabcf1ae754129fc1ec36899eb2c98c80aa2e78b9c6b3c890bff0`

## Límites

Sin cambio visual, hardware, audio físico, crítica independiente, autorización individual inspeccionada, integración ni publicación. Las seis fases continúan abiertas. El cribado residual de 234 pares restantes fuera de ambos inventarios y de los nueve candidatos de este lote no representa 234 defectos ni un denominador de cobertura. Examinar variantes restantes por su finalidad y edición; no modificar reservas por analogía.
