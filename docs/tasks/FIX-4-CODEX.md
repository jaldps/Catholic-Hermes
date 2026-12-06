# FIX-4 · Decisiones de Jose y contenido nuevo (Codex)

Jose decidió el 6-dic sobre el [informe consolidado](../review/AUDIT-PREPUB-20261206-CONSOLIDADO.md). Este encargo aplica esas decisiones y añade dos contenidos nuevos que aprobó.

Empieza **después de FIX-1**, desde `origin/CatholicGPT` actualizado, en la rama `ext/fix-4-codex`, con su `FIX-4-REPORT.md`. Sin suite larga: compilar, validadores, tests dirigidos y capturas del arnés (ES/EN/PT, Día y Noche, ES al 130 % en 360×780). Sin teléfono. El coordinador lo revisa con el crítico Opus antes de integrarlo.

Reglas de siempre:
- ningún texto de oración compuesto;
- cada texto con su fuente en el REPORT;
- se conservan las tags, ids y etiquetas accesibles.

## 1 · D2 · Un solo nombre por destino, igual en todos los idiomas y tamaños

**Decisión de Jose:** el dock debe ser uniforme en todos los idiomas. Lo aclaró después: cada idioma lleva sus propios nombres, siempre los mismos en todos los tamaños y pantallas.

1. **Un nombre por destino.** Se usa el mismo nombre en el dock, en el título de la pantalla raíz y en las filas que llevan a ella.
   - ES: Inicio · Orar · Leer · Mi camino · Explorar.
   - EN: Home · Pray · Read · My path · Explore.
   - PT: Início · Orar · Ler · Meu caminho · Explorar.
2. **Fuera las abreviaturas.** Se quita `compactTabLabel` y los nombres cortos («Ruta», «Rota», «Más»; `MainApp.kt:174-176` y `:559`).
   - Al 130 % o en 360 dp, la etiqueta puede ir en dos líneas, centrada y sin elipsis.
   - Si aun así no cabe, el tamaño de la etiqueta se limita en el wrapper del dock (`ui/design`), no por pantalla.
3. **«Tentaciones y victorias».** Es el nombre del destino y vale para Inicio, Mi camino y el widget. Quita «Caídas y victorias» y cualquier otra variante.
4. **Comprobación:**
   - un test que recorra los idiomas y tamaños (100 % y 130 %, 360 y 411 dp) y compruebe que la etiqueta del dock es exactamente el nombre del destino;
   - capturas del dock en las 6 combinaciones.

## 2 · D5 · «Ritual de la noche», uno solo

Jose mantiene «Ritual de la noche». El nombre debe ser el mismo en todas partes:
- ES «Ritual de la noche», EN «Night ritual», PT «Ritual da noite»;
- `NightPrayersScreen.kt:240` y `:290` dicen hoy «Ritual Nocturno» / «Ritual Noturno»; `HomePrayerSchedule.kt:70` dice «Ritual de la noche».

Unifícalo, en mayúscula solo la inicial, y busca otras variantes con grep.

## 3 · D6 · Precepto trasladado a lunes (A-03)

Hoy `ObligationDays.on` (`NoticeSelector.kt:113`) no avisa si la solemnidad se traslada, por ejemplo la Inmaculada al lunes 9-XII.

- **Opción nueva en la hoja de días de precepto** (`NoticeSettings.kt`, `obligation_sheet`): «Si la solemnidad se traslada, mi país mantiene el precepto en el día trasladado».
  - Apagada por defecto. Preferencia nueva en `NoticeStore`, que entra en la copia de seguridad como las demás.
  - Tag `obligation_follow_transfer`.
- **Con la opción encendida:** `ObligationDays.on` devuelve la clave también en el día al que el calendario traslada la solemnidad elegida, con las reglas del usuario. No cambia los domingos ni las solemnidades no elegidas.
- **Con la opción apagada y la solemnidad trasladada,** el aviso de la víspera del día original dice una línea más:
  - ES «Este año la celebración se traslada al {día}. Consulta en tu parroquia si se mantiene el precepto»;
  - EN y PT con traducción fiel.
- **Tests:**
  - Inmaculada 2024 (domingo de Adviento → lunes 9), 2025 y 2026, con la opción encendida y apagada;
  - San José en Semana Santa.

## 4 · D7 · Lecturas de la Misa: calendario de origen y otra fuente si falla (A-01, A-02)

1. **Origen visible.** Bajo las lecturas, una línea que diga de qué calendario y de qué fuente vienen:
   - por ejemplo «Calendario romano general · Vatican News»;
   - o «Calendario de tu país (traslados elegidos) · Lecturas del Día».

   Si las palabras del Papa u otro comentario corresponden a otra celebración que la que se muestra, se dice así: «El comentario corresponde a {celebración}». Nunca se mezclan sin aviso.
2. **Respaldo automático.** Si la fuente elegida no responde o trae un día vacío, se pasa sola a la siguiente fuente disponible en ese idioma:
   - el orden lo fija `MassReadingsProvider`;
   - después, la caché del día;
   - por último, el leccionario incluido.

   La línea de origen dice cuál se usó. Un fallo no deja la pantalla vacía ni pierde la fuente que eligió el usuario para el día siguiente.
3. **Tests:**
   - con fuentes falsas, la primera falla y la segunda responde, y la línea de origen lo dice;
   - un día con traslado y comentario de otra celebración muestra el aviso.

## 5 · Avisos de ayuno y abstinencia (contenido nuevo aprobado)

El aviso de precepto ya existe (`HOLY_DAY_OF_OBLIGATION`). Falta el de ayuno y abstinencia.

- **`NoticeType.FAST_ABSTINENCE`**, grupo REMINDERS, 19:00 la víspera. Apagado por defecto. El id es estable.
- **Universal, CIC 1251:**
  - Miércoles de Ceniza y Viernes Santo: ayuno y abstinencia;
  - los viernes del año: abstinencia o la penitencia que fije la conferencia episcopal.
- **No se supone la ley de ningún país,** igual que con los días de precepto. Al encenderlo, una hoja pregunta: «En mi país, los viernes fuera de Cuaresma…»:
  - abstinencia de carne;
  - otra penitencia u obra de caridad;
  - no avisar.

  Los viernes de Cuaresma siempre son de abstinencia.
- **Excepciones:** si el viernes es solemnidad, no hay abstinencia (CIC 1251) y no se avisa.
- **Texto:**
  - ES: «Mañana es día de ayuno y abstinencia» / «Mañana es viernes: abstinencia o la penitencia de tu país».
  - Debajo, una línea con quiénes están obligados, según CIC 1252: el ayuno de los 18 a los 59 años cumplidos; la abstinencia desde los 14.
  - EN y PT-BR fieles.
- **Con «Hoy»:** si hoy es día de ayuno o abstinencia, una línea discreta en «Hoy en la Iglesia», con la misma fuente.
- **Tests:**
  - Ceniza y Viernes Santo de 2026–2028;
  - un viernes que es solemnidad: 25-III en viernes fuera de Semana Santa; el Sagrado Corazón, siempre en viernes;
  - las tres opciones de la hoja.

## 6 · Cómo se reza la Novena y la Coronilla de la Misericordia (contenido nuevo aprobado)

Ya existen la novena (`novena-a-la-divina-misericordia`) y la Coronilla en el Rosario. Falta la guía práctica, que sirve al principiante.

- **Bloque «Cómo se reza»:**
  - en el resumen de la novena;
  - en la hoja de información de la Coronilla.
- **Contenido**, con citas literales del *Diario* de santa Faustina y número en cada paso:
  - novena: del Viernes Santo al sábado antes del Domingo de la Misericordia, con la intención de cada día (Diario 1209–1229);
  - coronilla: estructura y oraciones (Diario 475–476), y la hora de la Misericordia (Diario 1320, 1572);
  - Domingo de la Misericordia: el decreto de la Penitenciaría Apostólica de 2002, con las condiciones de la indulgencia y el acto propio, coherente con lo que FIX-1 A-11 deje en la oración.
- **Promesas:** solo las que el *Diario* pone en boca de Jesús, citadas y presentadas como revelación privada aprobada para el culto. Nunca como garantía.
- **Traducciones:** si una edición del *Diario* no es libre, la traducción es propia, fiel y declarada en el REPORT. Si un texto no se puede verificar, no entra.

## Orden y entrega

1. Primero 1 y 2, que son cortos. Un push.
2. Después 3 y 5, los avisos. Un push.
3. Luego 4 y 6. Un push cada uno.

En el REPORT:
- fuentes;
- capturas de antes y después;
- tests ejecutados.

**No tocar:**
- el saludo «¡Bienvenido!», que se queda (D3);
- los emojis de los widgets, que se quedan (D4);
- el Catecismo, pendiente de D1;
- `confession/*` y lo que corrige Chaty en FIX-2.
