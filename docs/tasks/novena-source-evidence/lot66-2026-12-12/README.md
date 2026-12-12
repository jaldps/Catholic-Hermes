# Lote 66 — protección pastoral, lector y reservas (12-XII-2026)

Base: lote 65, 1bf5010e9a0da1faefe93386143572770a9c2eb0. Trabajo interno del responsable de esta rama, no crítica independiente.

## Intervención

- 182 Santa María Goretti y 198 Santo Domingo Savio: nueve jornadas por tres lenguas por cada ID, 54 notas editoriales previas. Los textos de oración, meditaciones, intenciones y demás campos son idénticos por reconstrucción inversa. La nota general preexistente de 182 se conserva. La fuente de contexto no se convierte en autoría de la oración. No se altera la condición de derechos ni de certificación. Las notas explicitan dignidad de la víctima, responsabilidad del agresor, límites de la obediencia y del sufrimiento, cuidado de la vida, ayuda, justicia y esperanza; no se condena la defensa propia, no se propone soportar abuso o renunciar a tratamiento.
- `pastoral-loci.csv`: 54 correspondencias exactas día/idioma, índices y huella del cuerpo; `context.json` y `body-evidence.csv`: texto de nota, fuentes doctrinales, huellas de todos los campos preservados. 182 p2 común y p8 particular; 198 p4, p8 y p13. CEC citado por cada intervención; las referencias no implican aprobación eclesiástica de la novena.
- Defecto reproducido a 320×640 dp: a 130 %, botón escrito del Carmen invadía la barra inferior (límite inferior y=1280 px, barra y=1144–1240); a 180 %, enlace Rosario PT también (y=1080–1280). Se reserva altura real al lector mediante columna ponderada y barra hermana, con insets propios. No se cambia AppReadingBar compartida, tema Catholic1 ni sus alias. Desplazamiento normal y pulsaciones táctiles, no desplazamiento artificial para salvar la aserción.

## Gradle y evidencia

Mutex Global\CatholicHermesGradle. Intento inicial 41349: assembleDebug correcto; 6/9 métodos, tres fallos (dos de geometría y uno de selector con nota duplicada simultáneamente en lector y diálogo). Se corrigió producción para la geometría, y el selector se limitó al diálogo sin eliminar la expectativa. El error previo de sintaxis del lanzador no ejecutó Gradle. Reintento 25112: BUILD SUCCESSFUL, 21m53s, exit 0, 71/71 métodos en 17 clases, sin fallos, errores u omisiones. Total 22 XML originales en first/retry; seis marcadores finales de protección (54 jornadas/idioma), sin nuevo marcador ritual. Se conservan las capturas de ambos intentos y sus manifiestos de bytes, fechas y SHA-256.

Inspección visual propia de cinco capturas del reintento: Carmen escrito 130 % y enlace Rosario PT 180 % completos al borde de la zona de lectura, sin oclusión por la barra; completar día PT también visible; Goretti ES D2 y Savio EN D9 legibles con desplazamiento. La captura Savio es una vista parcial de una nota larga, no toda la nota simultáneamente. La captura de completar incluye un recuadro inferior sin imagen cargada; no se atribuye causa ni se certifica carga remota de arte. La geometría, restauración, deshacer, cambio de jornada y regreso se comprueban por test. Regresiones de contexto previo, G2/calendario, índice, destinos Rosario, contadores escritos/abreviados, narración, integridad, procedencia, progreso, copias y recordatorios. Callback y simulación Robolectric no son reproducción audible ni prueba física.

## Reservas y seguimiento

El inventario ritual de 65 no cambia: 587/587 ordinarios (5283 jornadas), 18/20 especiales (1302 acreditadas, 550 reservadas), total 605/607 y 6585 jornadas. Dos enlaces 016 EN/PT, 18 jornadas de navegación, dentro de los 161 pares fuera del inventario ritual. El inventario residual incluye esos 161 y las dos reservas de 238. 2871 cuerpos día/idioma con huella íntegra e índices de coincidencias léxicas; no certifica ausencia de otras rúbricas ni constituye una nueva regla. `documentary-reservations.csv` conserva individualmente los 18 huecos y 14 enlaces de la cola histórica, con impedimento y requisito; `documentary-followup.md` añade los testigos de 033, 210 y 096. Sin restitución de textos de terceros. 212 ES mantiene cardinalidad inicial de Gloria sin resolver; candidato gramatical ES/EN previamente condicionado a ratificación, separado, no aplicado. 215 no se activa por decisión rectora: orden, recensión y aprobación de variante pendientes. No se reabren 122 ni 255 por analogía.

## Reproducción

Desde raíz del repo, PowerShell 5.1 (leer explícitamente UTF-8):

```powershell
$p='docs/tasks/novena-source-evidence/lot66-2026-12-12'
$u=[Text.Encoding]::UTF8
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path "$p/VerifyLot66.ps1").Path,$u)))
```

El verificador encadena 65 y anteriores, reconstruye la transición exacta, verifica pasajes, inventarios, XML, marcadores y capturas. No lanza Gradle. Para una nueva ejecución autorizada, consultar parámetros de RunTargetedTests.ps1 y usar un nombre de intento nuevo; no sobrescribir first/retry. No ejecutar una suite general ni correr otra compilación simultánea. Ver [entrega consolidada](review-handoff.md). Los criterios de las seis fases del mandato rector siguen vigentes.
