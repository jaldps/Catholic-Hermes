# FIX-1 · Correcciones previas a la publicación (Codex)

Encargo de Jose (6-dic): con la auditoría A terminada, Codex corrige lo confirmado que **no requiere decisión de producto**. Lo que sí la requiere queda para Jose y no se toca aquí.

Dos ramas desde `origin/CatholicGPT`, cada una con su REPORT. El coordinador las revisa con el crítico Opus antes de integrarlas. Sin suite larga: solo validadores, tests dirigidos y capturas del arnés. Sin teléfono.

## Rama 1 · `ext/fix-a-content` · Contenido de oración (tus hallazgos de [AUDIT-A-REPORT.md](https://github.com/jaldps/Catholic-Hermes/blob/ext/audit-a-codex/docs/tasks/AUDIT-A-REPORT.md))

Reglas de siempre:
- texto literal de la fuente y traducción fiel, declarada como tal;
- nunca componer oraciones;
- cada cambio con su fuente en el REPORT.

**Prioridad: Aguinaldos (se reza del 16 al 24 de diciembre).**

1. **A-14 · Novena de Aguinaldos (`novenas/222.json`).**
   - Edición completa cotejada, con la consideración de cada día y sus oraciones comunes, en el orden tradicional (Fray Fernando de Jesús Larrea, versión de la madre María Ignacia; dominio público).
   - EN y PT: traducción fiel declarada.
   - Si para algún idioma no se puede completar con garantías, la app debe mostrar la novena **solo en los idiomas disponibles**, con un aviso claro, nunca días vacíos. Esto queda como red de seguridad: **regla de Jose (6-dic), ninguna novena se queda en un solo idioma.**
   - El Niño de Atocha (`215.json`) lo traduce Hermes (`NOVENA-TRANSLATIONS-HERMES.md`). No lo toques.
   - En `PrayersAndNovenasScreen.kt`: no construir tarjetas de día con el cuerpo vacío.
2. **A-12 · San Andrés (`235.json`), PT:** quitar la novena navideña equivocada de los días 1–9 y completar los días 10–26 con traducción fiel del texto ES/EN. Muestra la pauta de 15 repeticiones desde el 30-XI.
3. **A-04 · Ángel de la guarda (`guardian_angel`):**
   - quitar el fragmento de Avemaría después del Amén;
   - PT con la oración correcta (Santo Anjo / *Angele Dei*), según la fuente.
4. **A-05 · Regina Caeli:** quitar el versículo duplicado después del Amén, en los tres idiomas.
5. **A-06 · Credo Niceno:**
   - EN con el texto del Misal actual («I believe», «consubstantial»);
   - PT «nascido».
6. **A-08 · Salve:** identificar como adición cada colecta posterior, o dejar solo la que tenga fuente.
7. **A-09 · 24 Glorias de santa Teresita:** que cada cuenta sea el Gloria Patri según la fuente, y la súplica donde la fuente la pone.
8. **A-11 · Divina Misericordia:** completar las condiciones de la indulgencia del Domingo de la Misericordia con el acto propio, según el decreto de 2002.
9. **A-13 · Divino Niño (`272.json`):** la cita es 1 Jn 4,9 en los tres idiomas, con nota de errata corregida respecto a la fuente.
10. **A-07, A-16, A-17, A-18:**
    - Credo: aclarar que no son requisitos;
    - delimitar el suplemento de la Coronilla en `002.json`;
    - que el aviso del examen nocturno abra el Examen de Noche y no Confesión;
    - EN/PT de la referencia de Jeremías;
    - PT-BR en los avisos («Domingo de Ramos», sin «aproxima-te»).
11. **Hashes y recuentos:** regenerar los hashes de los cuerpos de novena cambiados y pasar los tests `Novena*`, `PrayerDetails*` y `EditorialReliabilityTest`, más los validadores.

**No tocar:**
- A-01 a A-03 (lecturas y traslados de precepto), A-10, A-15: los decide Jose o quedan para después;
- `confession/*`, que audita Chaty.

## Rama 2 · `ext/fix-ui-blockers` · Bloqueantes de interfaz (críticos visuales del 6-dic)

1. **Explorar en vertical no muestra Santos ni Confesión.** En `MoreScreen.kt:308` solo se pintan `nav_plans` y `nav_scripture_study` de lo que queda sin grupo.
   - Ninguna entrada debe perderse.
   - Santos va en «Descubre». Confesión va donde la lleve Mi camino; si ya está allí, no se duplica en Explorar, pero el destino tiene que estar al menos en un sitio accesible.
   - Añade un test que recorra todas las entradas que recibe `MoreScreen` y compruebe que cada una tiene un nodo visible por desplazamiento, en vertical y en horizontal.
2. **Versiones de la Biblia sin banner** (`VersionsView`): usa `AppDetailHeader`, como el resto de pantallas hijas.
3. **PT «coroinha(s)»**, que en Brasil significa monaguillo: sustituir por «terço(s)» en las 14 apariciones. Ejemplos: «Outros terços», «Sobre este terço», «Terço da Misericórdia». En Coronilla de la Divina Misericordia, ES/EN/PT deben decir el nombre completo en la tarjeta de Orar.
4. **Primeros pasos** (`BeginnerJourneyScreen.kt:218`): fuentes localizadas. ES «Jn 1,35-39», «CEC», «CIC»; PT «Jo 1,35-39», «CIC», «Código de Direito Canônico». Una sola forma de cita por idioma. «Guía editorial» pasa a «Fuentes».
5. **Confesión:**
   - «Terminar y borrar» solo aparece si hay algo que borrar, y el estado vacío de «Mi lista» se ve completo;
   - la pestaña «Sacramento» no se corta al 130 % en 360 dp: reparte el ancho o permite dos líneas, sin cambiar el nombre;
   - `FLAG_SECURE` mientras Confesión está abierta y mientras está abierto el registro de tentaciones, como en `BackupSheet.kt`;
   - captura real del diálogo de borrado; la actual es igual a la lista.
6. **Recordatorios:** con los avisos del sistema desactivados, no decir «activos». Por ejemplo: «2 programados · actívalos para que suenen».
7. **Promesa de privacidad de las tentaciones** (`HabitsAndVirtuesScreen.kt`): añadir «salvo que exportes una copia de seguridad», o el equivalente, porque `sinLogs` y `temptations` van en la copia.

Capturas antes y después de cada punto, en ES día, ES noche y PT, más ES al 130 % en 360×780. Tests: los de navegación de AGENTS.md y los de las pantallas tocadas.

**No tocar**, porque los decide Jose:
- nombres cortos del dock y de los títulos al 130 % y «Rota» en PT;
- el saludo de Inicio;
- los emojis de los widgets;
- «Ritual de la noche»;
- el orden de Inicio.
