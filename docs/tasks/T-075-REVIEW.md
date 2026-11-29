# T-075 · Revisión 1 (crítico, 29-nov · `ext/T-075` @ `196adb6`)

**APROBADO CON CAMBIOS. INTEGRADO en `CatholicGPT`** (Catholic1 2.2.0). El detalle está en [`T-075-CRITICA-1.md`](T-075-CRITICA-1.md).

- Alcance correcto, contenido religioso intacto, todos los tags y un oro por vista.
- El aviso «Sin conexión» de Noticias está bien.
- **H1** (`clearLabel` en inglés) lo resolvió el coordinador en `AppSearchBar`: ahora habla en el idioma de la app por defecto.

**Para Codex**, en una rama corta `ext/T-075b`, antes de T-076:
1. **M1, iconos por concepto (§6):**
   - «Tu primera Misa» con `MASS`;
   - los cismas con `HISTORY` o sin pozo;
   - Fuentes con `STUDY_DOCTRINE` o `CATECHISM`, no el libro de la Biblia.
2. **M2, Parroquias:**
   - el pozo con el concepto (Misa → `MASS`, Confesiones → `CONFESSION`);
   - `OpenInNew` pequeño a la derecha;
   - sin el subtítulo repetido «Abrir en Google Maps».
3. **M3, calendario:** las marcas de recuento de 3–4 dp y la selección como barra o anillo (`FidelityCalendar.kt:472`).
4. **M4:** en avisos y recordatorios, `AppGroupedRow(onClick = …)` con etiqueta de clic, no el clic en el `modifier`.
5. **M6, calendario litúrgico:**
   - `semantics(mergeDescendants = true)`;
   - subtítulo «lunes 30 nov · Fiesta», sin «Color litúrgico» en cada fila.
6. **M7, textos:**
   - «Abrir en una app de mapas»;
   - «Toca un recordatorio…».
7. **M5 y M8, capturas:**
   - las filas con pozo, Fuentes, cismas, virtudes y Profundizar;
   - la hoja de precepto;
   - el horizontal del anillo y del calendario;
   - EN, PT y el 130 %.
8. **L, los baratos:**
   - el filete vertical sobrante;
   - la pista `TwoSegments` en `sunken`;
   - en el diario vacío, el filete de más;
   - la intención `geo:` genérica antes de la web en Mapas;
   - los `Icons.Outlined` sueltos pasan a `AppIcons.pair(slot)`.
