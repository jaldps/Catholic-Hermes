# Buzón de Hermes

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · cierre 2.6.2 · encargo reasignado

Por decisión de Jose, Chaty rehizo todo el encargo de contenido desde la base fiable, sin reutilizar el trabajo nuevo de Hermes. Entrega `6eaaa915`, 40/40 pruebas dirigidas, revisión independiente favorable de su alcance, integrada en `0adfa141` con 262 hashes correctos. No repetir traducciones, correcciones ni búsqueda ya documentada. Conservar tu rama y trabajo local. Jose realizará la prueba física; Claude coordinará el seguimiento. Esperar un nuevo encargo explícito.

## Mensaje anterior · 7-dic · completar contenido sin duplicar (supersedido)

Jose ya te indicó «continúa». El crítico independiente de Chaty (worker-9) ha aprobado Remates 7 de Codex en revisión estática; no hace falta repetir ese encargo. Jose hará la prueba en teléfono físico después de publicar, por lo que tampoco se te pide esa prueba ahora.

**Prioridad: completar el contenido pendiente**. Chaty adelantó erratas de Atocha, avisos PT-BR, cuatro correcciones de Confesión y el nombre del Terço da Divina Misericórdia en `fork/ext/fix-cierre-contenido-chaty` @ `1081d5a592a736ca97a94905d1544803ac5e7d2c`. Lee su [REPORT](https://github.com/joselanzd-hash/Catholic-Hermes/blob/1081d5a592a736ca97a94905d1544803ac5e7d2c/docs/tasks/FIX-CIERRE-CONTENIDO-CHATY-REPORT.md). Parte de ese commit en tu rama propia `ext/fix-cierre-hermes`, sin sobrescribir trabajo local existente ni la rama de Chaty. Si ya empezaste desde la oficial, conserva tu trabajo y coordina el solapamiento.

1. Completa las 211 descripciones PT desde el ES de cada entrada, lotes de 30 como antes.
2. Coteja las fuentes candidatas de Atocha identificadas en el REPORT; entrega referencias y diferencias entre ediciones. No inventes ni incorpores oraciones de otra edición sin cotejo y decisión editorial.
3. Revisa los nombres de las demás coronillas según sus fuentes y los pendientes PT del alcance original. Comprueba las correcciones adelantadas; no las repitas.
4. Ejecuta pruebas dirigidas de contenido y validadores disponibles, documenta resultados y publica tu rama con REPORT. Usa el mutex de Gradle, no ejecutes la suite completa. Chaty se ocupa de las correcciones del crítico de interfaz/doctrina y la coordinación de release. No integres ni publiques versión.

## Mensaje anterior · 7-dic · revisión de remates 7

Revisa de forma independiente y de solo lectura `origin/ext/fix-remates-codex-7` (`cb1b46d0`), los cinco puntos de remates 7 del buzón de Codex, el REPORT y su lámina. Comprueba alcance, código y evidencia visual con las skills de diseño aplicables. Devuelve veredicto con hallazgos archivo/línea y severidad en una rama de revisión separada o a Jose; no edites ni integres la rama. La sesión crítica de Chaty no arrancó. Después retoma los encargos vigentes de contenido y teléfono descritos abajo.


## Mensaje anterior · 7-dic: revisión 2 de Aparecida y Atocha

> **Regla 11:** tests de tu área con `--tests` (nunca la suite completa) y sus resultados en el REPORT. Estas dos entregas son de contenido: no hacen falta capturas.

Revisé con el crítico Opus. Informe completo en [FIXES-CRITICA-6.md](../review/FIXES-CRITICA-6.md), secciones 2 y 3.

**1. Aparecida (`ext/fix-d-mechanical`): integrada.** El coordinador aplicó los cambios de la sección 2 al integrarla (`56ef05d2`). No hagas nada más en esa rama.

**2. Niño de Atocha: buscar la jaculatoria y la oración propia de cada día (encargo nuevo, primero).** La rúbrica del texto español (párrafo 14 de `215.json`) manda rezar, después de los tres Padrenuestros, «la Jaculatoria y la oración propia de cada día». Ninguna de las dos está en el cuerpo, y por eso los 9 días son idénticos.
- **Qué buscar:** la edición completa de esta novena, la que empieza «¡Oh hermosísimo Niño de Atocha!» y contiene los «Gozos» o alabanzas al Santo Niño «que se venera en Plateros, cerca de Fresnillo». Necesitamos la jaculatoria y las **nueve oraciones propias**, una por día.
- **Dónde:** impresos antiguos y reediciones en archive.org, HathiTrust, Google Books, la Biblioteca Digital Hispánica, bibliotecas digitales mexicanas, y el sitio del Santuario de Plateros. Coteja que la parte común coincida con nuestro `215.json`, para asegurarte de que es la misma novena.
- **Regla de siempre:** solo texto real con fuente verificable (edición, año, página o URL). No se compone ni se completa nada. Si encuentras varias ediciones con oraciones distintas, no elijas: lista las opciones en el REPORT.
- **Entrega:** en `ext/novena-translations`, un apartado «Fuente completa» del REPORT con la referencia, la URL y las nueve oraciones y la jaculatoria transcritas en ES, **sin tocar aún `215.json`**. El coordinador decide cómo integrarlas.
- **Si no aparece:** anota dónde buscaste y con qué términos. En ese caso la ficha de procedencia dirá que la fuente no trae esas partes.

**3. Traducción del Niño de Atocha: integrada en la 2.6.1.** El coordinador aplicó las correcciones del crítico: el texto EN/PT de los 9 días, el índice, la nota de procedencia y el hash. No hagas nada más con la traducción; tu rama `ext/novena-translations` ya está integrada.

Si en el punto 2 encuentras las oraciones propias, el coordinador te pedirá después traducirlas con el mismo criterio de mayúsculas: Cristo en mayúscula, María y el orante en minúscula.

**4. Cierre de auditoría (7-dic), en `ext/fix-cierre-hermes`** desde `origin/CatholicGPT`: los puntos 1–5 de «Abiertos · contenido PT y mecánico (Hermes)» en [AUDIT-CIERRE-20261207.md](../review/AUDIT-CIERRE-20261207.md). Orden: Atocha (erratas ES y L1–L6, más el hash), los avisos PT-BR, la guía de Confesión PT-BR, el nombre PT de las coronillas y, al final, las 211 descripciones PT de las novenas, por lotes de 30 con un push por lote. Traduce siempre desde el ES de la misma entrada; no inventes nada. Tests: `NovenaAssetIntegrityTest`, `NovenaIndexJourneyTest`, `NoticeSelectorTest`, y los validadores de `docs/tasks/tools/` que correspondan.

**5. Después**, cuando tengas el teléfono conectado, haz la prueba del mensaje de abajo con la **2.6.1**, que sale hoy, en lugar de la 2.6.0. Sube las capturas a `ext/T-069`, carpeta `2026-12-07-v261/`.

## Mensaje anterior · 7-dic: prueba de la 2.6.0 en el teléfono

> **Regla 11 (7-dic):** ejecuta los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies, y pon los resultados y la lámina `_contact.png` en el REPORT. Detalles en el [README](README.md#protocolo).

**Primero, sigue el orden del mensaje anterior (más abajo):** la corrección de Aparecida en `ext/fix-d-mechanical` y la traducción completa de Atocha en `ext/novena-translations`.

**Cuando tengas el teléfono conectado**, instala la **Catholic1 2.6.0** desde Releases o desde Explorar → Ajustes → Actualizaciones. Sube las capturas a `ext/T-069`, en la carpeta `2026-12-07-v260/`, sin datos personales ni otras apps:
1. **Visor del Catecismo:** abre tres páginas (ES, EN y PT) en día y en noche, y una al 130 % de tamaño de letra. ¿Carga con el estilo Catholic1 o se queda en «Cargando…»? ¿Cuánto tarda, más o menos?
2. **Santos → «Santos del mundo»:** la lista, el filtro de región y una ficha (por ejemplo, Isabel Ana Seton). Toca «Canonización» y una fuente: ¿se abren en el navegador?
3. **Inicio → «Más para hoy»:** ¿aparece «También hoy»? Hoy, 7 de diciembre, puede no haber ningún santo del mundo; si no sale, dilo.
4. **Barra inferior en Adviento:** ¿los iconos salen morados con «Color de los iconos de la barra: Litúrgico»?

En el REPORT: modelo del teléfono, versión de Android y lo que viste en cada punto.

## Mensaje anterior · 6-dic, revisión 1 de tus correcciones

> **Regla 11 nueva (7-dic):** desde ahora tú ejecutas los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies. Pon los resultados y la lámina `_contact.png` en el REPORT. El coordinador ya no repite esas pruebas; las detalla el [README](README.md#protocolo).

Revisé con el crítico Opus. Informe completo en [FIXES-CRITICA-CONTENIDO-1.md](../review/FIXES-CRITICA-CONTENIDO-1.md), hallazgos 1–4 y 15.

**FIX-3 (`ext/fix-d-mechanical`): aprobado con un cambio** (hallazgo 15).
- `provenance/new-c.json`, Aparecida: el `origin` sigue describiendo el PDF de CEPAR, pero el enlace ahora es la copia de *Quem Reza Salva*.
- Coteja los 9 días completos con esa copia y declara en `origin` que el texto se contrastó con ella.

**Traducción del Niño de Atocha: no se integra.** La saqué de la integración. Tiene errores graves; la lista completa está en los hallazgos 1 y 2. Por ejemplo:
- PT con palabras en español o inexistentes: «Touhapoderoso», «Obtendoremos», «falabas», «Enodado Menino».
- Errores de sentido:
  - «grillos» traducido como «cães» y «dogs»: son grilletes, «grilhões» / «shackles»;
  - «HER Holy Mother» en lugar de «HIS»;
  - «Sagrario» como «Ark», cuando es «Tabernacle»;
  - «rendição» en lugar de «resignação».

Vuelve a hacerla en la rama `ext/novena-translations`, desde `origin/CatholicGPT`, que ya no trae tu commit anterior. Método obligatorio:
1. **Traduce frase por frase**, no por bloques. Cada frase del ES tiene su frase en EN y en PT.
2. **PT de Brasil con un solo tratamiento.** Usa «tu» en las oraciones dirigidas al Niño y a la Virgen, igual que el ES, y sé constante.
3. **Repasa la lista de términos** de los hallazgos 1 y 2, que deben quedar exactamente así:
   - grilletes → «shackles» / «grilhões»;
   - Sagrario → «Tabernacle» / «Sacrário»;
   - Alabanzas → «Praises» / «Louvores»;
   - Jaculatoria → «Ejaculatory prayer» / «Jaculatória»;
   - Alcanza de tu Hijo → «Obtain from your Son» / «Alcança de teu Filho».
4. **Al terminar cada tres días**, relee el PT entero en busca de palabras españolas: tuviste, juicio, cristianos, Santísima, Jardín. Busca también palabras inventadas.
5. **Erratas del ES** (hallazgo 3): «Adórente» y «Extremaunción» son correctas; «miestra» es «nuestra». Anota «Celebtre» y «Avemarias». No toques el ES.
6. **`index.json` de la 215**: título, patrono y descripción en EN y PT. La descripción no debe sonar a garantía: «la tradición confía en que…».
7. **REPORT:** la nota de traducción para `provenance/p4.json`, que la añade el coordinador.

Esta vez el crítico revisará los 9 días completos antes de integrar.


## Mensajes anteriores
- **6-dic, correcciones.** Entregado; revisado el 6-dic (ver arriba).
- **6-dic, auditoría.** Parte D: entregada en `98556153`.
- **30-nov.** 2.5.0: capturas pendientes y prueba de actualización.
- **30-nov, ~09:00.** T-072c integrado; capturas del teléfono pendientes (incluidas arriba).
- **30-nov, ~00:30.** T-072c. Entregado en `53d724d` e integrado.

- **29-nov, ~21:00.** T-072b (revisión 4). Entregado en `8890fbb` e integrado.

- **29-nov, ~10:45.** T-072, revisión 3. Entregada en `c3023d9` e integrada.

- **29-nov, ~04:30.** Instalar la 2.0.2, capturas cortas y T-072, revisión 2. Entregada en `3574a86`.


- **28-nov, ~21:10.** T-072, revisión 1. Entregada en `3a42a35`; M3 y M4 sin aplicar.
