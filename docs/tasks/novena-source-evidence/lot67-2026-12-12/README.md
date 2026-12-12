# Lote 67 — Rosario segmentado de María Desatanudos (12-XII-2026)

Base 78cb0565071e15cea8c2839f2095f8ca5a562a64, rama ext/novena-restoration-r2. Sin cambios de activos, matriz, fixture, procedencia, permisos ni certificación. Se conserva la corrección del dock de lote 66.

## Implementación y evidencia
024 ES/EN/PT: 27 cuerpos de 17 párrafos, prayer = meditation. p4 tres primeras decenas, p5 propia distinta en nueve días, p6 últimas dos. Guardas por ID, idioma y SHA-256 de todo el cuerpo normalizado; dos registros voluntarios de decenas 1–3 y 4–5 con writtenParagraphs vacío (no hay fórmulas de Rosario escritas en las rúbricas). No se modifica el acto de contrición, ninguna fórmula, orden, atribución, nota ni intención. Las acciones de navegación solo desplazan el lector, no rezan, no completan otra sección, no abren ni modifican una sesión de Rosario guiado. Se conserva la narración literal. El registro se restaura por identidad ID/idioma/día/cuerpo/bloques, con límites y deshacer. Los controles no obligan a rezar dentro de la app. El modo guiado completo es distinto.

GenerateLot67.ps1 reconstruye los 27 cuerpos y su evidencia con huella del activo 720fc57cd180a73b08acb2f1b148c77eff4523fbb64f60c2b4cb4039461023c5.
- Kotlin: 9e7ee21efd7ed241116cfa1996ce299c1c72beed88687615ff94b80889ff33dd.
- body-evidence.csv: 16cdb5e6f2d2fa07ebbe0db2ce768d9e1bbf7482894ce3dca161a2019af2962e.
- reviewed-spans.json: 42a2bcae07d37e71d2e9ae61f74be0970720b3ed92d73875200114b6e701a602.

## Pruebas dirigidas
90997 exit 0: assembleDebug y 7/7 métodos en cuatro clases, tres marcadores; 24142 exit 0: 98/98 en 23 clases adicionales, sin repetir assembleDebug. Total 105/105 distintos, 27 XML originales, 25 PNG y sus manifiestos. Todos bajo Global\CatholicHermesGradle, sin suite general. Las pruebas incluyen independencia, navegación, restauración, fallo cerrado, protección previa al audio, 320dp a 130%/180%, G2, índice, lector, destinos retenidos, Rosario y sesión, narración, respaldo, progreso e intenciones. Las regresiones de familias históricas comprueban G1; no se presenta como recorrido UI físico de G1. Sin fallo Gradle en ambos intentos.

Arte: en 016 PT se reproduce la tarjeta vacía con archivo local deliberadamente inexistente y se verifica que el recurso mariano empaquetado decodifica. XML: LOT67_ART initial_colors=1 settled_colors=160. Las dos capturas se inspeccionaron: inicial plana, posterior con arte correctamente visible. Demuestra carga asíncrona de la alternativa local en este escenario, no disponibilidad de la URL remota, ni causa universal en producción, ni hardware. No se modifica el componente de imagen; solo etiqueta semántica de prueba. Capturas 024 ES de oración propia y PT del segundo registro inspeccionadas.

## Cribado y fuentes
ScanResidualFormulas.ps1 y ReviewResidualContext.ps1: 146 pares, 1515 cuerpos contrastados; 191 jornadas candidatas y decisiones por cada huella de ancla. De los 163 históricos: 3 acreditados de 024, 2 especiales reservados, 12 otras reservas/suspensión, 2 enlaces 016, 20 pares con indicios contextualizados, 1 candidato escrito 003 ES, 123 solo cribado léxico. El cribado no acredita ausencia de otras oportunidades. No extrapolar 212/215/238/265. Véase documentary-followup.md para 122, 033, 195 y 161. Sin restituciones ni nuevos permisos.

## Reproducción
Desde raíz, PowerShell 5.1, UTF-8:
```powershell
$p='docs/tasks/novena-source-evidence/lot67-2026-12-12/VerifyLot67.ps1'
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path $p).Path,[Text.Encoding]::UTF8)))
```
Encadena VerifyLot66.ps1, reconstruye evidencia e inventarios, verifica XML y capturas. Sesión 89070 exit 0 (antes de añadir la comprobación ReviewResidualContext, que se ejecutó por separado en 62301 exit 0). No repetir compilaciones históricas. Para pruebas nuevas, RunTargetedTests.ps1 con nombre de intento distinto, clases explícitas y mutex.

## Cobertura conciliada
590/590 ordinarios (5310 jornadas), 18/20 especiales (1302 acreditadas, 550 reservadas), 608/610 rituales (6612), 158 fuera (incluidos 2 enlaces 016). Universo 768, 256 activos no excluidos, 264 fixture, 792 matriz y cola 18+14 intacta. 54 notas de lote 66 y 18 jornadas de navegación 016 no se suman a cobertura ritual.
- duration-coverage.csv: d486ac68b71f5e93fdec57981b7c03602a63ec644a6cd9a6606c2868d0f96e03
- outside-counter-inventory.csv: 9a268dd187b46bdbd56dc49f0396fb7a1ee86de1cc5c4c51c4b5ee5d50ec075c

Las seis fases permanecen abiertas; ver [entrega consolidada](review-handoff.md). No se ha realizado crítica independiente, validación física, integración ni publicación.
