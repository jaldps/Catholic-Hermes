# Guía para revisión e integración posterior de R2

Estado de trabajo: continuación interna sobre ext/novena-restoration-r2, base de lote 61 0101343998679f48cc6eb316333cd130db5c90c0. Esta guía no es una aprobación independiente ni una orden de publicar.

## Evidencia de partida

- Lote 58: a3f75662260410afb2c19e488c7a41b876b01950.
- Lote 59: fcd5005b8499ba09cec1333b836e6b7f09871647.
- Lote 60: 0101343998679f48cc6eb316333cd130db5c90c0.
- Inventarios acreditados de partida: lote 60 runtime-coverage.csv (549/551), lote 59 special-duration-coverage.csv (18/18, 1302 jornadas); unidades por archivo e idioma, no por número de marcadores ni por entrada histórica.
- Matriz NOVENA-PHASE2-SOURCE-MATRIX.csv: 792 filas, SHA-256 a9ec76f053978912bba62a623d734c01d7f20d6e536c8794ba9e29871921e986. Cola lot56/acciones-32.csv: 18 omisiones y 14 enlaces; seguir también los expedientes documentales posteriores. No_inspeccionado y no_certificado no se convierten en autorizaciones mediante pruebas.

## Revisión por fases (criterios del documento rector)

| Fase | Qué se entrega y qué debe verificarse todavía |
| --- | --- |
| I Restauraciones prioritarias | 096 ES: recensión salesiana, rúbrica ambigua sin inventar cantidad; 122: falta folio D8 reutilizable y comprobación de los particulares; 127: edición y alcance de derechos; 132 PT y 210 PT: particulares pendientes de fuente reutilizable, no suplidos por el contador; 215: expediente de Atocha y decisión de familia/orden sin improvisación. Consultar NOVENA-RESTORATION-R2-REPORT.md y fuentes A/B. |
| II Fuentes y omisiones | Matriz individual, fixture y cola de 32 pares; expedientes 56–61 complementarios. Las omisiones exigen fuente de misma recensión y derecho de reproducción cuando corresponda. Los enlaces a ediciones completas no significan restitución local. Revisar también las ocho entradas excluidas del cotejo interno. |
| III Calidad lingüística | Corrección de 272 (lote 60) con traducciones internas EN/PT, sin sustituir por edición distinta. 200 EN, 053 PT, 113 EN, 164 y 213 ya tratados. Confrontar semántica y terminología por locus, no exigir homogeneidad artificial. Aún no hay certificación integral de las traducciones. |
| IV Doctrina y pastoral | Ver notas previas 272 D4/D5/D8/D9; 143 reactivada por decisión de Jose, no por aprobación de promesas históricas; alternativa Raccolta inactiva. 232 excluida de modo estable, 144 jornadas históricas y progreso preservados. Revisión competente de ambigüedades y notas, sin confundir redacción interna con aprobación eclesial. |
| V Función y protección | Reproducir pruebas dirigidas de los lotes 59–61, controles escritos independientes y narración sin duplicar; probar 220 D275 y 277 D3 en sus duraciones propias. Evaluar G1/G2 y componentes compartidos con el historial de regresiones. Hardware disponible y autorizado: navegación, gestos, contraste/tamaño, TTS audible, interrupción/reanudación, respaldo y notificaciones; los callbacks y Robolectric no acreditan audio físico. |
| VI Cierre y publicación | Revisor independiente debe comparar código, fuentes, decisiones individuales y reservas con el árbol candidato; coordinador decide integración a CatholicGPT. Versionado, firma, publicación, APK final y verificación de descarga quedan fuera de esta rama y del mandato interno. |

## Comandos y límites

En raíz del repositorio, confirmar primero rama, HEAD, referencia remota y staging vacío. No usar checkout/reset/clean ni staging global. No sobrescribir los archivos 012/262/263/267/268/269/271/276 ni alterar flags; los siete últimos pueden presentar modificaciones ajenas. Comparar únicamente los archivos propios y preservar todos los blobs y evidencias originales.

Para ejecutar un nuevo conjunto dirigido, desde PowerShell:

```powershell
$d = 'docs/tasks/novena-source-evidence/lot61-2026-12-12'
$u = [Text.Encoding]::UTF8
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path "$d/RunTargetedTests.ps1"),$u))) -Run review
```

El runner adquiere Global\CatholicHermesGradle, ejecuta assembleDebug y clases específicas, guarda XML recientes, hashes, marcadores y captura antes de liberar el mutex. No iniciar otra ejecución simultánea, ni reutilizar un nombre de ejecución existente. No convertir debug en una firma de release. El verificador del lote encadena la evidencia histórica y no añade cobertura si faltan marcadores o hay fallos:

```powershell
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path "$d/VerifyLot61.ps1"),$u))) -Runs @('first','retry')
```

La revisión independiente debe leer las excepciones, comprobar las fórmulas locales y el rechazo ante mutaciones y examinar las capturas conservadas. Para las pruebas propias se usa nombre review separado; si se desea verificarlas, usar -Runs review únicamente cuando estén completas. Mantener los XML originales de first y de cualquier reintento. Las fuentes consultadas y sus limitaciones están en documentary-followup.md.
