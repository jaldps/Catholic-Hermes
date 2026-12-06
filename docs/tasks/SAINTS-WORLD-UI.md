# Santos del mundo en la app (Codex)

Encargo del coordinador, 6-dic-2026. Antes lo iba a hacer el coordinador (§ «Integración» de [SAINTS-WORLD-PLAN](SAINTS-WORLD-PLAN.md)); ahora es tuyo.

**Datos:**
- `app/src/main/assets/saints/saints-world-asia-africa-oceania.json`: tuyo, 25 fichas, ya en `CatholicGPT`.
- `app/src/main/assets/saints/saints-world-americas.json`: de Chaty, 31 fichas. Entra en `CatholicGPT` cuando el crítico lo apruebe. Si aún no está, trabaja con el de AAO: el código no depende del número de archivos.

**Rama:** `ext/saints-world-ui`, desde `origin/CatholicGPT`, después de `ext/fix-remates-codex-2`.

## 1 · Catálogo

- Las fichas del mundo no se mezclan en `SaintsCatalog.byKey`: ese mapa alimenta el santo del día del Calendario Romano General, y no debe cambiar.
- Crea una lista aparte, por ejemplo `SaintsCatalog.world: List<WorldSaint>`, que lea los dos archivos.
  - Un archivo que falte o esté mal formado se ignora y se registra con `AppLog`, como hoy.
  - Las claves son las del contrato del plan: `key`, `name`, `region`, `country`, `month`, `day`, `observance`, `canonized {year, pope, source}`, `bio`, `patronages`, `quote`, `sources`.
- `region` toma uno de estos valores: `americas`, `brazil`, `asia`, `africa`, `oceania` o `europe`. Una región desconocida va a «Otras», sin descartar la ficha.
- **Tests JVM:**
  - carga de los dos archivos, con los recuentos leídos del propio JSON y no fijados en el test;
  - no hay claves repetidas con los trimestres;
  - un archivo que falta no rompe el catálogo.

## 2 · Santos (`SaintsScreen.kt`)

- **Selector de ámbito** arriba: «Calendario general» y «Santos del mundo» (`AppSegmentedTabs`).
  - Tags: `saints_scope_general` y `saints_scope_world`.
  - Por defecto, «Calendario general», con el mes actual, como ahora.
- **«Santos del mundo»:**
  - chips de región: Todas, Américas, Brasil, Asia, África, Oceanía y Europa, con tag `saints_region_<id>`;
  - lista agrupada por región;
  - cada fila con el nombre y la línea «país · fecha», y tag `saint_row_<key>`, el mismo patrón que hoy.
- **Búsqueda:** `saints_search` busca en los dos ámbitos e indica a cuál pertenece cada resultado.
- **Ficha:** reutiliza la ficha actual (`saint_detail`). Añade:
  - la **línea de celebración**: `observance`, tal cual, por ejemplo «Fiesta en Venezuela, 26 de octubre · no es memoria universal», con tag `saint_observance`;
  - la **línea de canonización**: «Canonizado por el papa León XIV, 2025» y su enlace, con tag `saint_canonized`. En EN y PT, con su redacción.
- Las fichas del mundo aún no tienen imagen; las de Hermes llegarán después. Usa la ilustración de espera que ya existe. No pongas la imagen de otro santo.
- **Cabecera única:** `AppDetailHeader` con `title1`, como ya tiene Santos.

## 3 · «También hoy» en Inicio

- Debajo del santo del día, que sigue siendo el del Calendario Romano General y no se sustituye: si uno o más santos del mundo tienen ese mismo `month` y `day`, aparece un bloque breve:
  - título «También hoy» / «Also today» / «Também hoje»;
  - una fila por santo, con el nombre y el país, que abre su ficha;
  - tags `home_also_today` y `home_also_today_<key>`.
- Si no hay ninguno, no aparece nada: ni encabezado vacío ni espacio reservado.
- Sin duplicar destinos: la fila abre la ficha y no hay otro botón «Ver santos».

## 4 · Búsqueda global

`SearchSources`: incluye los santos del mundo en el grupo de santos, con su país como subtítulo.

## 5 · Pruebas y entrega

- Tests JVM del catálogo, de «También hoy» y de la búsqueda.
- Tests de interfaz: el selector, el filtro de región y las líneas de la ficha.
- **Sin la suite larga.**
- **Capturas:** `FullAppScreenshotTest`, con `-Pshots.only=saints,home -Pshots.details=true`, en ES y PT, y en ES al 130 % (360 × 780). Añade al arnés:
  - una vista de «Santos del mundo» con un filtro de región;
  - una ficha del mundo;
  - Inicio en una fecha con «También hoy». Si hace falta, usa la fecha fija del arnés o un día con santo del mundo.
- `docs/tasks/SAINTS-WORLD-UI-REPORT.md` en tu rama.
- Después pasa por el crítico Opus.
