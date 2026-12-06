# Auditoría previa a la publicación · informe consolidado · 6-dic-2026

Base auditada: Catholic1 2.5.22 (`origin/CatholicGPT` @ `473d169e`), con los remates de widgets de Chaty (`ext/widgets-polish-chaty`). Diseño horizontal fuera de alcance. Sin teléfono: evidencia del repositorio, validadores, scripts y capturas del arnés (ES/EN/PT, Día/Noche, 130 % en 360 dp).

Fuentes:
- Parte A, Codex: oración y liturgia, [`ext/audit-a-codex`](https://github.com/jaldps/Catholic-Hermes/blob/ext/audit-a-codex/docs/tasks/AUDIT-A-REPORT.md), 18 hallazgos (5 A, 10 M, 3 L).
- Parte B, Chaty: estudio y vida interior, `ext/audit-b-chaty` (fork), 64 hallazgos (14 A, 39 M, 11 L) más 2 dudas.
- Parte D, Hermes: comprobaciones mecánicas, `ext/audit-d-hermes` (fork).
- Parte C: tres críticos Opus visuales (Inicio y Orar; Leer y Explorar; Mi camino y transversal) y las comprobaciones automáticas del coordinador.

## Veredicto

**Todavía no está lista para publicar.** La base es sólida:
- calendario litúrgico de 2026 a 2028 correcto;
- 0 citas bíblicas ni del Catecismo fuera de rango;
- 818 de 828 enlaces vivos;
- 0 duplicados reales;
- 0 erratas evidentes en la interfaz;
- todas las imágenes presentes;
- identidad visual coherente: oro con texto navy y una sola acción dorada por vista.

Lo que falta son correcciones concretas, casi todas de arreglo corto, y **una decisión legal: el Catecismo completo**.

## 1 · Decisiones de Jose

| # | Decisión | Opciones | Recomendación |
|---|---|---|---|
| D1 | **Catecismo completo ES/EN/PT** (© Libreria Editrice Vaticana; notas legales de vatican.va §4 y §7, el mismo criterio que con la oración de Pío XII). No consta autorización escrita (B-CAT01). | a) pedir autorización a LEV/DPC y publicar cuando llegue; b) publicar sin él: índice, números y enlace a vatican.va por párrafo; c) mantenerlo asumiendo el riesgo | **b** mientras se pide **a**. Es coherente con tu decisión del §4. |
| D2 | **Nombres que cambian** con la letra grande y el idioma: «Ruta / Más» al 130 %, PT «Rota» en el dock frente a «Meu caminho», «Caídas y victorias» en Inicio | mantener las abreviaturas, o un solo nombre por destino con etiqueta en dos líneas | Un solo nombre. Los tres críticos lo marcan. |
| D3 | **Inicio:** el día litúrgico no se ve al abrir; dos invitaciones a empezar; «¡Bienvenido!» todos los días, en masculino | subir la celebración y el tiempo litúrgico al encabezado; una sola invitación; saludo neutro o según la hora | Sí a las tres. |
| D4 | **Emojis en los widgets** (😔 con 0 prácticas, 🥳, ⛪) | quitar, cambiar por pictogramas propios o mantener | Quitar el 😔; el resto, a tu gusto. |
| D5 | **«Ritual de la noche»** frente a «Oración de la noche» | — | «Oración de la noche». |
| D6 | **Precepto trasladado a lunes** (A-03): hoy no avisa | avisar si el usuario marca que en su país se mantiene la obligación | Una opción en Avisos. |
| D7 | **Lecturas de la Misa:** cuando hay traslados, las palabras del Papa pueden ser de otra celebración (A-01), y faltan lecturas si cae una fuente (A-02) | — | Mostrar de qué calendario vienen; pasar sola a otra fuente. Puede ir después. |

### Respuestas de Jose (6-dic)

| # | Decisión | Dónde se aplica |
|---|---|---|
| D1 | **b**: el texto deja de ir dentro de la app. Se conservan el índice y los números, y cada párrafo se lee en vatican.va con un visor propio de la app. | [FIX-5](../tasks/FIX-5-CATECISMO-VISOR.md) (Chaty) |
| D1 (6-dic, noche) | Las **citas** del Catecismo se mantienen en toda la app, con su referencia por idioma (ES «CEC», EN «CCC», PT «CIC») y el enlace a vatican.va. El visor tendrá el formato de Catholic1 cuando la página lo permita. | [FIX-5c](../tasks/FIX-5C-CATECISMO-ESTILO.md) (Chaty); novena 012, día 8, restaurada por el coordinador |
| D2 | Los nombres del dock van en el idioma de la app: un nombre fijo por destino en cada idioma, igual en todos los tamaños | [FIX-4](../tasks/FIX-4-CODEX.md) §1 |
| D2 (6-dic, noche) | En el dock, «Mi camino» se acorta a «Path» (EN) y «Rota» (PT), porque «My path» y «Meu caminho» ocupan dos líneas. El título de la pantalla sigue siendo «My path» / «Meu caminho». | Dock (`AppDestination.dockTitle`) |
| D3 | Se queda «¡Bienvenido!» | — |
| D4 | Se quedan los emojis de los widgets, para animar a las prácticas | — |
| D5 | Se queda «Ritual de la noche», escrito igual en todas partes | FIX-4 §2 |
| D6 | Avisar del precepto trasladado | FIX-4 §3 |
| D7 | Mostrar de qué calendario vienen las lecturas y pasar a otra fuente si una falla | FIX-4 §4 |

**Contenido nuevo aprobado:**
- avisos de ayuno y abstinencia: FIX-4 §5;
- «Cómo se reza» la Novena y la Coronilla de la Misericordia: FIX-4 §6;
- santos del mundo: [SAINTS-WORLD-PLAN](../tasks/SAINTS-WORLD-PLAN.md);
- primeros viernes y primeros sábados: [FIRST-FRIDAYS-SATURDAYS](../tasks/FIRST-FRIDAYS-SATURDAYS.md).

**Se descarta** «qué se celebra hoy en mi parroquia»: no hay una fuente común para todas las parroquias.

## 2 · Bloquean la publicación

**Interfaz.** Encargada a Codex en [FIX-1](../tasks/FIX-1-CODEX.md), rama 2:
1. Explorar en vertical no muestra **Santos** ni **Confesión** (`MoreScreen.kt:308`). Verificado en el código.
2. Versiones de la Biblia sin banner.
3. PT «coroinha(s)», que en Brasil significa monaguillo; debe ser «terço(s)».
4. Primeros pasos con las fuentes en inglés («John 1:35–39», «CCC»).
5. Confesión:
   - «Sacramento» cortado al 130 %;
   - «Terminar y borrar» activo y tapando la lista vacía;
   - sin `FLAG_SECURE`.

**Contenido de oración.** Encargado a Codex en FIX-1, rama 1:

6. **Novena de Aguinaldos:** sin las consideraciones de cada día en ES y vacía en EN/PT. Se reza desde el 16 de diciembre. Lo mismo pasa con Niño de Atocha y con San Andrés en PT.
7. Ángel de la guarda con un trozo de Avemaría añadido; PT con otra oración.
8. Regina Caeli con un versículo duplicado.
9. Divina Misericordia: le falta el acto propio de la indulgencia.
10. Divino Niño: la cita es 1 Jn 4,9, no del Evangelio.

**Contenido doctrinal.** Lo encargo a Chaty en [FIX-2](../tasks/FIX-2-CHATY.md):

11. Confesión:
    - la respuesta sobre callar un pecado sugiere una absolución parcial (B-CON01);
    - a los niños de 7 a 12 años se les pregunta por ayuno y abstinencia, que no les obligan (B-CON04).
12. Cargos eclesiales con errores canónicos: obispo auxiliar, vicario episcopal, prelado personal (reforma de 2023), viuda consagrada, diácono permanente, delegado apostólico, capellán y ministro extraordinario (B-ORD01–04, 08–10, 17).
13. San Basilio en el concilio de 381, cuando murió en 379 (B-SAN01).
14. Preciosa Sangre presentada como memoria universal vigente; Santísimo Nombre llamado «fiesta» (B-DEV01–02).
15. Lujuria definida como «fuera del matrimonio» en ES (B-VID01).
16. Lección de los Salmos con una respuesta ES que termina en inglés (B-C01).

## 3 · Conviene antes de publicar

- **Catecismo:** en EN, 1.859 de 2.865 párrafos llevan los números de nota pegados («the age."4»); en PT aparecen como «(440)». Si se mantiene el texto (D1), limpiarlo: tarea mecánica para Hermes.
- **Plan bíblico anual:** promete AT, NT y salmo cada día, pero 105 días no tienen NT y 183 no tienen salmo (B-PLAN01). Además, los Salmos 116 y 147 abren solo la mitad (B-PLAN02). Corregir la descripción y el enlace.
- **101 preguntas:** matices en la 15, 24, 59, 70, 76 y 83 (B-Q01–Q08).
- **Guías de tentación:** gula frente a compulsión, «Dios hecho pan», «ansiedad por tener» (B-VID02–04).
- **Confesión:**
  - confesión anual y comunión pascual mezcladas (B-CON06);
  - FAQ sin el matiz de la contrición perfecta (B-CON02–03);
  - perfiles «Solteros» y «Consagrados» con presupuestos (B-CON11–12);
  - pide el estado de vida sin explicar por qué y el aviso de privacidad es largo (crítico 3).
- **Cargos y órdenes:**
  - 76 de 97 órdenes sin campo de aprobación;
  - fuentes de *Praedicate Evangelium* mal citadas;
  - Opus Dei listado como orden;
  - «O.Carm.» escrito como «OC».
- **Recordatorios:**
  - dicen «activos» sin permiso;
  - el Ángelus aparece duplicado;
  - interruptor verde y apagado con contraste insuficiente;
  - horas de 12 h mezcladas con 24 h.
- **Lectores:**
  - el Catecismo no tiene Escuchar;
  - la Misa no tiene barra de lectura;
  - Santos sin imagen de espera;
  - títulos `largeTitle` en pantallas hijas.
- **Coherencia de textos:**
  - «Prácticas» con dos significados;
  - el contador escrito de tres formas;
  - «Según el estilo» (identidades retiradas);
  - PT europeo en Confesión, Catecismo y avisos;
  - «quiz da fé».
- **Privacidad:** la promesa «queda en este dispositivo» de las tentaciones debe mencionar la copia de seguridad.
- **Enlaces:** Vedruna (404) y el PDF de Aparecida, sin conexión.

## 4 · Puede esperar

- Detalles visuales L de los tres críticos: comillas rectas, rayas y guiones, iconos de relleno frente a contorno, `IosShare`, chevrons, huecos de 55 dp, Santos que no abre en el día de hoy, etc.
- Widgets: fondo traslúcido y Roboto frente a Inter.
- Citas auténticas de santos (215 sin `quote`).

## 5 · Propuestas de contenido nuevo (expertos)

| Propuesta | Quién la propone | Prioridad |
|---|---|---|
| Qué se celebra hoy en mi parroquia y de qué calendario vienen las lecturas | Codex | antes de publicar |
| Cómo se reza la Novena y la Coronilla de la Misericordia, y la indulgencia del domingo | Codex | antes de publicar |
| Día litúrgico, Evangelio y santo del día visibles al abrir Inicio | Crítico 1 | antes de publicar (D3) |
| Avisos de precepto y de ayuno o abstinencia en Recordatorios y en «Hoy» | Críticos 1 y 3 | alta |
| Santos recientes y regionales: Carlo Acutis, Frassati, José Gregorio Hernández, Dulce dos Pobres, Pedro Calungsod, Óscar Romero | Chaty | alta |
| Primeros viernes y primeros sábados como seguimiento | Crítico 3 | media |
| Triduo para quien va por primera vez | Codex | media |
| Calendario de novenas de temporada | Codex | media |
| Resaltar, anotar y compartir versículos y números del Catecismo; planes de Adviento y Cuaresma | Crítico 2 | media |
| Medjugorje, con la nota del DDF de 2024 | Chaty | media |

## 6 · Quién arregla qué

| Bloque | Quién | Encargo |
|---|---|---|
| Contenido de oración y bloqueantes de interfaz | Codex | [FIX-1](../tasks/FIX-1-CODEX.md) |
| Contenido doctrinal de la parte B (Confesión, cargos, santos, devociones, preguntas, cursos, guías, planes) | Chaty | [FIX-2](../tasks/FIX-2-CHATY.md) |
| Mecánicos: enlaces, Vedruna, Aparecida, doble espacio; notas del Catecismo si D1 = mantenerlo | Hermes | [FIX-3](../tasks/FIX-3-HERMES.md) |
| Decisiones D1–D7 y, después, Inicio, nombres y textos | Jose, luego Codex o el coordinador | — |
| Revisión de cada rama con el crítico, integración y versión | Coordinador | — |
