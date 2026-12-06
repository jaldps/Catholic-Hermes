# Plan · Santos del mundo (Latinoamérica y Brasil, Asia, África y Oceanía, más Acutis y Frassati)

Lo aprobó Jose el 6-dic. Hoy la app trae las 215 celebraciones del Calendario Romano General (`saints-q1..q4.json`). A muchos católicos les faltan sus santos: los de su país, los canonizados hace poco y los que la Iglesia les propone como modelo cercano.

## Qué es y qué no es

- **Galería editorial «Santos del mundo».** No son memorias universales. La ficha dice siempre si el santo tiene celebración propia en un país o en una congregación, por ejemplo «Fiesta en Venezuela el 26 de octubre», o si solo figura en el Martirologio Romano.
- **El santo del día sigue siendo el del Calendario Romano General.** Si un santo del mundo cae en el mismo día, aparece debajo como «También hoy», sin sustituir al universal. Esa parte de la interfaz la hace el coordinador.
- **Solo santos canonizados.** Beatos y venerables quedan fuera de esta primera tanda. Si una región queda corta, se anota en el REPORT una lista de beatos candidatos, para que Jose decida.
- **No se repite nadie** que ya esté en el Calendario General: Rosa de Lima, Martín de Porres, Juan Diego, Toribio, Lorenzo Ruiz, Pablo Miki, Andrés Kim, Carlos Lwanga, Bakhita, Pedro Chanel, Cristóbal Magallanes y los demás. El validador lo comprueba.

## Contrato de datos

Archivos:
- `app/src/main/assets/saints/saints-world-americas.json`;
- `app/src/main/assets/saints/saints-world-asia-africa-oceania.json`.

Cada entrada lleva exactamente estas claves, en este orden:

| Clave | Contenido |
|---|---|
| `key` | `w_` + nombre en minúsculas sin acentos (p. ej. `w_jose_gregorio_hernandez`). Estable. |
| `name` | `{es, en, pt}` con el nombre usual en cada idioma. |
| `region` | `americas`, `brazil`, `asia`, `africa`, `oceania` o `europe` (solo Acutis y Frassati). |
| `country` | `{es, en, pt}`: país o países de su vida y su culto. |
| `month`, `day` | Fecha de su memoria en el Martirologio Romano o en el calendario propio del país, según la fuente. |
| `observance` | `{es, en, pt}`: una frase sobre dónde se celebra y con qué rango, o «Martirologio Romano». |
| `canonized` | `{year, pope, source}`, donde `source` es la homilía o el decreto en vatican.va. |
| `bio` | `{es, en, pt}`, 120–200 palabras: vida, época y por qué la Iglesia lo propone. Sin milagros que no sean los de la causa. |
| `patronages` | `{es, en, pt}` con listas del mismo largo, solo verificadas; si no las hay, listas vacías. |
| `quote` | `null` o `{text:{es,en,pt}, source}` con obra y lugar exactos, como en T-012. |
| `sources` | 2–5 fuentes: vatican.va (homilía o decreto de canonización), el Martirologio, la web oficial de la causa, el santuario o la diócesis. Wikipedia nunca como fuente única. |

Validador: `python3 docs/tasks/tools/validate_saints_world.py <archivo> [--partial]`.

## Reparto

### Lote 1 · Américas y Brasil, más Acutis y Frassati · **Chaty**, después de FIX-2

Rama `ext/saints-world-americas` (fork). Entre 30 y 35 santos. Lista de partida, para comprobar y completar si falta alguno muy querido:

- **Recientes:**
  - Carlo Acutis;
  - Pier Giorgio Frassati;
  - José Gregorio Hernández (Venezuela, 2025);
  - María Carmen Rendiles (Venezuela, 2025);
  - María Troncatti (Ecuador, 2025).
- **Por país:**
  - **Argentina:** Mama Antula; José Gabriel del Rosario Brochero.
  - **Chile:** Alberto Hurtado; Teresa de los Andes.
  - **Colombia:** Laura Montoya.
  - **Ecuador:** Mariana de Jesús Paredes; Narcisa de Jesús Martillo; Miguel Febres Cordero.
  - **Perú:** Juan Macías; Francisco Solano.
  - **Guatemala:** Pedro de San José Betancur.
  - **El Salvador:** Óscar Romero.
  - **México:** José Sánchez del Río; Rafael Guízar y Valencia; José María de Yermo y Parres; Juan Diego Cuauhtlatoatzin, si no está ya en el Calendario General.
  - **Paraguay y el Río de la Plata:** Roque González y compañeros.
  - **Brasil:** Dulce de los Pobres; Frei Galvão; Madre Paulina; José de Anchieta; los Mártires de Cunhaú y Uruaçu.
  - **América del Norte:** Kateri Tekakwitha; Isabel Ana Seton; Junípero Serra; Damián de Molokai y Mariana Cope, por Hawái (región `oceania`).

### Lote 2 · Asia, África y Oceanía · **Codex**, después de FIX-4

Rama `ext/saints-world-aao`. Entre 25 y 30 santos. Lista de partida:

- **Asia:**
  - **Filipinas:** Pedro Calungsod.
  - **India:** Alfonsa de la Inmaculada Concepción; Kuriakose Elias Chavara; Mariam Thresia; Devasahayam Pillai; Teresa de Calcuta, si no está ya.
  - **Sri Lanka:** José Vaz.
  - **Líbano:** Charbel Makhlouf, si no está ya; Rafqa.
  - **Armenia y Turquía:** Ignacio Maloyan (2025).
  - Mártires de Japón, Corea y Vietnam: solo los que no estén ya en el Calendario General y tengan una fiesta propia.
- **África:**
  - Daniel Comboni;
  - Justino de Jacobis (Etiopía);
  - Jacques Berthieu (Madagascar);
  - los Mártires coptos de Libia, inscritos en el Martirologio en 2023, presentados exactamente como lo hace el decreto.
  - Si la lista de canonizados se queda corta, se anotan en el REPORT como candidatos los beatos Iwene Tansi, Anuarite, Bakanja y Victoria Rasoamanarivo.
- **Oceanía:**
  - Mary MacKillop (Australia);
  - Pedro To Rot (Papúa Nueva Guinea, 2025).

### Lote 3 · Imágenes · **Hermes**, cuando estén aprobados los lotes 1 y 2

Mismas reglas que T-034 y T-044:
- licencia libre con crédito visible;
- si no hay, la imagen oficial de la causa o el santuario con «Derechos: titular»;
- «Imagen referencial» cuando corresponda.

Archivos: `assets/saints/images/<key>.jpg` (600×720, calidad 68) y `credits.json`.

## Integración (coordinador)

- `SaintsCatalog` carga los dos archivos nuevos en `SaintsFiles`.
- Hace falta un modelo con campos opcionales para `name`, `region`, `country`, `observance` y `canonized`.
- En Santos, un filtro por región, «Santos del mundo».
- En la ficha, la línea de celebración y la de canonización.
- En «Hoy», el bloque «También hoy».
- Tests de catálogo y capturas, revisadas por el crítico Opus antes de integrar.
