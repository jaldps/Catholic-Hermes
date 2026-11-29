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

---

# Revisión 2 (crítico, 29-nov · `ext/T-075b` @ `1c3fc24`)

**APROBADO CON CAMBIOS menores. INTEGRADO en `CatholicGPT`** (2.2.1). M1–M7 están resueltos y M8 casi.

El cambio aditivo `AppGroupedRow(clickLabel, supportingText)` es compatible hacia atrás y el coordinador lo acepta. **Mejora pedida:** el tag va en la fila pulsable siempre que haya `onClick`, o se documenta en el KDoc.

**Pendientes L** (para una ronda corta de Codex o del coordinador, sin urgencia):
- **Noticias (L1):**
  - el aviso va 4 dp más adentro que la tarjeta;
  - con noticias guardadas no se puede reintentar;
  - la detección no debe depender del texto de la excepción;
  - un feed vacío no debe decir «Comprueba tu conexión».
- **Hábitos en horizontal:**
  - «Ofrecimien/to» se corta a mitad de palabra;
  - «Hábitos de hoy» sale dos veces.
- **Diario vacío:** los pozos deben alinearse con el título (sobran 20 dp de margen).
- **Parroquias en PT al 130 %:** «Cidade ou endereço».
- **Hoja de días de precepto:** una sola parada de TalkBack por día, y la captura de Día.
