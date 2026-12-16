# Cotejo ampliado de pendientes ordinarios con Intercede

11-12-2026, rama ext/novena-restoration-r2. Extiende el lote de 30 IDs de `intercede-ordinary-worker9`, sin repetir sus páginas ni aplicar candidatos. Selección congelada en `manifest.csv` y `matrix-selection.csv`. Se excluyen esos 30 IDs, 012, 262/263/267/268/269/271/276 y 055/074/015/195/210/213/202/033/215/005. Se incluyen únicamente filas de matriz `pendiente_cotejo_fuente`, prioridad `ordinaria`; cuando un ID tiene otros idiomas ya atendidos, estos quedan fuera del cotejo. Ningún cambio en el repo.

## Cobertura y resultado

Los 139 IDs elegibles (408 filas ID/idioma) quedaron registrados. Primero se procesaron los 70 IDs con enlace explícito a Intercede; después, todos los 69 restantes de fuentes diferentes: 52 con slug idéntico al título EN, 14 con alias inequívoco de sitemap sometido al mismo control estricto de título y tres sin ancla inequívoca. No se fuerza identificación por semejanza de nombres. Se respetan las secuencias especiales de 10, 26, 30, 46, 54 y 275 jornadas; no se proyectan artificialmente nueve días sobre ellas.

| Bloque | Procedencia | IDs | Filas ID/idioma | Jornadas registradas | Exactas | Otras diferencias | No resueltas |
|---|---|---:|---:|---:|---:|---:|---:|
| 1 | Intercede explícito | 40 | 119 | 1071 | 947 | 124 | 0 |
| 2 | Intercede explícito | 30 | 88 | 1038 | 998 | 40 | 0 |
| 3 | Sitemap secundario | 40 | 119 | 1071 | 1017 | 36 | 18 |
| 4 | Sitemap secundario | 29 | 82 | 2508 | 2326 | 117 | 65 |
| Total | | 139 | 408 | 5688 | 5288 | 317 | 83 |

400 páginas verificadas por URL canónica, idioma HTML, alternativos recíprocos al EN, título igual por tokens a la matriz y secuencia de días. 5605 cuerpos fuente comparados: 5288 exactos (normalización estricta de espacios/NFC), 189 con un tramo de tokens ausente frente al testigo digital actual, 90 con subsecuencia no contigua (240), 29 diferencias mixtas de redacción y nueve con igualdad de todos los tokens pese a diferencias tipográficas. 120 IDs coinciden íntegramente en todas sus filas elegibles; 19 requieren revisión. Esto no equivale a 120 IDs con todas sus traducciones, autoría, derechos o edición histórica íntegra certificados. El grupo `posible_faltante_local_revisar` no implica automáticamente pérdida de texto: 240 es una diferencia de estructura de súplicas; los 189 casos de hueco contiguo necesitan comprobar legitimidad de variante/edición y causa histórica.

La lista individual de 19 IDs, idiomas, jornadas, límites y decisiones está en `REVIEW.md`. Los datos completos se conservan en `manual-groups.csv` (agrupado por huellas) y `all-days.csv` (cada día). No se descargaron de nuevo páginas para la revisión narrativa: se emplearon las estadísticas de comparación, los cuerpos locales y los informes previos. Las ocho filas sin verificación (83 jornadas) corresponden a 024 EN/PT (títulos nuevos no idénticos), 235 PT (9 días en testigo vs 26 locales), 222 ES/EN/PT y 277/278 ES (sin ancla inequívoca). Quedan abiertas, no se califican como faltantes.

### Paridad local y concurrencia

5623 pares `prayer/meditation` son iguales literalmente. Los 65 restantes son exactamente los 65 pares con meditación local vacía: 222 ES/EN/PT D1–9 (27), 235 PT D1–26 (26), 277 ES D1–3 (3) y 278 ES D1–9 (9). Ninguno corresponde a un cuerpo fuente comparado. No se presume error de aplicación ni se rellena esa columna; se conserva la evidencia de ambos hashes. El campo `parity_errors` del resumen cuenta desigualdades literales, no un juicio sobre la intención editorial de los campos.

Verificación offline PASS: 139 marcadores por ID, hashes de CSV por marcador, secuencias completas, referencias, todos los 139 SHA-256 base intactos, 408 hashes de fila completa seleccionada de matriz iguales, recálculo de hashes locales de oración/meditación y comprobación de igualdad de hash en los 5288 exactos. La matriz global cambió por trabajo concurrente de `58d54b7b4370a4c88be8baf503ccc938da3932073e12b85580405086e2c0ac56` a `acd7432239770df896fa4ab1b2a5107b79f8dee42aab8075d22ac2e5b0ab91ba`; ninguna de las 408 filas seleccionadas cambió. SHA-256 del sitemap decodificado UTF-8: `f2e74a2e09665415679726d098ec732b588578d32642b75c20a054669c9a5614`. Se comprobó que ni las anclas ni las URL de páginas registradas se solapan con las 90 URL del lote anterior. No se observaron URL duplicadas en la evidencia del nuevo lote.

## Reproducción incremental

Directorio `audit-staging/intercede-expanded-worker9`. Mantener el manifiesto conservado para repetir el mismo universo; las URL y el estado de la matriz pueden variar en fechas posteriores. Para reanudar los bloques con marcadores ya presentes o generar la evidencia en una copia del directorio que conserve manifiesto/selección/URL de sitemap:

```powershell
foreach ($block in 1..4) {
    & ([scriptblock]::Create((Get-Content -LiteralPath './Audit-Block.ps1' -Raw -Encoding UTF8))) -Block $block
}
& ([scriptblock]::Create((Get-Content -LiteralPath './Finalize-Expanded.ps1' -Raw -Encoding UTF8)))
```

Cada ID persiste `<id>.pages.csv`, `<id>.days.csv` y, una vez escritos, `<id>.done.json` con hashes de ambos CSV. Al reanudar se omiten IDs completos sin descargar otra vez; el finalizador comprueba sus marcadores y recompone resúmenes. Dentro de un ID, la caché en memoria evita descargar dos veces el ancla y los alternativos. Se ejecutaron los cuatro bloques en sesiones separadas y concluyeron con salida 0. El finalizador posterior también salió 0. Los alias de sitemap se incorporaron al manifiesto de trabajo a partir del listado ya guardado, sin repetir descarga; el generador `Prepare-Manifest.ps1` contiene la misma tabla para nuevas capturas. El comando de consulta auxiliar de paridad falló una vez por sintaxis PowerShell; se corrigió y verificó que las 65 meditaciones tienen hash de vacío. No hubo error de los cuatro bloques.

Para una captura nueva, `Prepare-Manifest.ps1` consulta el sitemap y la matriz actual, generando nuevas huellas y selección; no ejecutarlo sobre esta evidencia histórica si se desea conservar la selección exacta. Para nuevas capturas utilizar otro directorio de staging y mantener el lote anterior de 30 como exclusión.

| Archivo | Contenido |
|---|---|
| `manifest.csv`, `matrix-selection.csv`, `manifest-run.json`, `sitemap-urls.txt` | Inventario, fuentes y huellas de selección (sin cuerpos) |
| `block-1`…`block-4` | Evidencia incremental por ID, marcadores de integridad y resúmenes |
| `all-pages.csv` | 408 filas: URL, título, idioma, días, estado y hashes |
| `all-days.csv` | 5688 filas: hashes de activo, oración, meditación, fuente; resultado y cantidades de tokens |
| `all-summary.csv` | Resumen por ID/idioma, conteo de cuerpos distintos y jornadas manuales |
| `manual-groups.csv`, `REVIEW.md` | Grupos por huellas, clasificación y notas individuales |
| `validation.csv`, `totals.json` | Evidencia de validación local y resultados globales |
| `Prepare-Manifest.ps1`, `Compare-Helpers.ps1`, `Audit-Block.ps1`, `Finalize-Expanded.ps1` | Procedimiento reproducible |

## Criterio y límites

Primario: decodificar entidades HTML, extraer párrafos devocionales sin CTA/bloque social, normalizar Unicode NFC y espacios, conservar acentos, puntuación y mayúsculas. Secundario: secuencia de tokens, prefijo/sufijo, subsecuencia y reconocimiento exacto de expansión de fórmulas locales; no se usa similitud temática para aprobar identidad. El título se compara por tokens y la familia debe cumplir las condiciones de URL e idioma. La extracción se detiene para estructuras de contenido no interpretadas. En este lote no hubo errores de extracción de páginas ya verificadas. La identidad textual con Intercede actual no acredita autoría, permiso de distribución, edición histórica íntegra, ausencia de adaptaciones previas o aprobación eclesiástica. Mantener auditoría de las demás fuentes, especialmente cuando difieren familias completas y breves. No se guardan cuerpos modernos, no se elaboran candidatos, no se aplica nada al repo, no Gradle ni push.
