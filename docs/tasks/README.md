# Encargos para agentes externos (Hermes, Codex, Polish)

El coordinador (Claude, en la nube) publica aquí encargos autocontenidos en la rama `CatholicGPT`. Los agentes externos los ejecutan en el PC de Jose y entregan su trabajo en una rama propia. El coordinador revisa e integra; **nadie más escribe en `CatholicGPT`**.

## Protocolo

1. **Elegir un encargo.** Busca en `docs/tasks/T-*.md` uno con `Estado: ABIERTO` y `Asignado: <tu nombre>`.
2. **Partir de lo último.** Ejecuta `git fetch origin && git switch -c ext/T-00N origin/CatholicGPT`. Si la rama ya existe, haz `git switch ext/T-00N` y luego `git merge origin/CatholicGPT`.
3. **Trabajar.** Haz solo lo que pide el encargo y toca solo los archivos que nombra. Lee siempre antes `docs/content/EDITORIAL-RULES-1.8.md` y la especificación que cite el encargo.
4. **Validar.** (Entregas parciales: añade `--partial` al validador; acepta un prefijo ordenado de la lista.) Ejecuta el validador del encargo hasta que salga con `0 errors`. Si tienes Android SDK y Java 21, puedes compilar con `./gradlew :app:testDebugUnitTest --tests <clase>`. No es obligatorio: el coordinador compila aquí.
5. **Informar.** Escribe `docs/tasks/T-00N-REPORT.md` con:
   - qué hiciste;
   - el resultado del validador (las últimas líneas);
   - las fuentes que consultaste;
   - los datos que **no** pudiste verificar;
   - las preguntas para el coordinador.
6. **Entregar.** Haz commit con `T-00N: <resumen>` y `git push -u origin ext/T-00N`. Si no tienes permiso de push en `jaldps/Catholic-Hermes`, haz push de la misma rama a tu fork: el coordinador lo lee desde ahí. Puedes subir entregas parciales: cada push es un punto de revisión.
7. **Correcciones.** El coordinador responde en `docs/tasks/T-00N-REVIEW.md`, dentro de tu rama o en `CatholicGPT`. Si pide cambios, corrígelos en la misma rama y vuelve a hacer push.

8. **Siguiente encargo.** Los encargos con estado `EN COLA` todavía no se pueden empezar: el coordinador los abre de uno en uno cuando el anterior se cierra. Al terminar un encargo, o tras aplicar una revisión, haz `git fetch origin` y vuelve a leer este README en `origin/CatholicGPT`. Sigue sin esperar con el siguiente encargo `ABIERTO` asignado a ti, o con un `T-0NN-REVIEW.md` que pida cambios. Si no hay nada, avisa a Jose y para.
9. **Espera activa** (añadida el 23-nov). Si tu entorno permite tareas programadas o un bucle (cron, `/loop`, recordatorios), **no te detengas** al quedarte sin trabajo. Cada 60 minutos:
   - `git fetch origin`;
   - relee este README en `origin/CatholicGPT`;
   - busca un encargo `ABIERTO` asignado a ti, o un `T-0NN-REVIEW.md` en tu rama o en `CatholicGPT` posterior a tu último push.

   Si hay algo, retómalo con las reglas 2–8. Si en 8 horas no aparece nada, avisa a Jose y para. Si tu entorno no lo permite, sigue con la regla 8: avisa y para.
10. **Tests: solo los de tu área** (añadida el 23-nov).
    - **Nunca ejecutes la suite completa** (`:app:testDebugUnitTest` sin `--tests`): lleva más de 900 casos y gasta mucha cuota.
    - Ejecuta los tests que nombra tu encargo y los de las clases que tocas.
    - **La suite completa la ejecuta el coordinador** antes de integrar.

11. **Cada agente prueba y captura lo suyo** (Jose, 7-dic; sustituye la versión del 28-nov, «sin tests»). El coordinador ya no repite tus pruebas para ahorrar cuota.
    - **Sigue prohibida la suite completa** (`testDebugUnitTest` sin `--tests`).
    - **Antes de entregar:**
      - `:app:assembleDebug`;
      - los tests de las clases que tocas y los que nombra el encargo (`--tests 'com.example.X'`);
      - si cambias interfaz, las capturas de esas pantallas con `screenshots.FullAppScreenshotTest -Pshots.only=<pantalla>`: ES y PT, día y noche, y además ES con `-Pshots.scale=1.3 -Pshots.width=360 -Pshots.height=780`. Para ver una pantalla larga entera, usa `-Pshots.height=1600` (es el máximo). `-Pshots.details=true` da las vistas de detalle.
    - **En el REPORT:**
      - los comandos;
      - el resultado (número de tests y fallos);
      - una lámina `_contact.png` en `docs/tasks/<encargo>-shots/`: PNG pequeños, archivos `lumen_*`, que ya son Catholic1. Nunca pongas páginas de vatican.va ni datos personales.
    - Después de las pruebas, `git checkout -- docs/tasks` para no subir capturas regeneradas ajenas.
    - **Una entrega sin tests o sin capturas** (si tocaste interfaz) **vuelve sin revisión.**
    - El coordinador lee el REPORT, revisa el diff, pasa el crítico y, tras integrar, solo compila.

12. **El informe va en tu rama** (añadida el 28-nov). Cada vez que entregues, también después de una revisión, actualiza `docs/tasks/T-0NN-REPORT.md` en tu rama `ext/T-0NN`, con lo que hiciste y lo que queda abierto. Cuando Jose avise de que has terminado, el coordinador lee ese archivo primero.
    - Si es una revisión, pon arriba un apartado «Revisión N» que conteste a cada punto de `T-0NN-REVIEW.md`.
    - **Nunca** subas capturas que muestren otras apps, el escritorio o datos personales del teléfono.
13. **Un directorio de trabajo por agente** (añadida el 28-nov). No compartas el checkout con otro agente: al cambiar de rama se pierden los cambios del otro. Haz commit y push a tu rama (`ext/` o `wip/`) cada vez que algo compile.

14. **Buzón** (añadida el 28-nov). Cuando Jose te diga «continúa», lee tu buzón en `origin/CatholicGPT`: [`INBOX-Chaty.md`](INBOX-Chaty.md), [`INBOX-Hermes.md`](INBOX-Hermes.md) o [`INBOX-Codex.md`](INBOX-Codex.md). El «Mensaje actual» de ese archivo es la instrucción del coordinador.

## Reglas fijas

- No hagas push a `CatholicGPT` ni a `main`. No hagas force-push sobre ramas ajenas.
- Nunca subas claves (`*.keystore`, `*.jks`), APK, `local.properties`, tokens ni contraseñas.
- Oraciones y novenas **reales**: su texto debe existir en una fuente comprobada y se reproduce fielmente; nunca se componen textos nuevos (traducir fielmente sí está permitido).
- Derechos: que un texto aparezca en un santuario, diócesis, editorial o web **no implica copyright**. Solo se trata como protegido si hay una **reserva expresa verificada**; en ese caso se indica «Derechos: <titular>».
- No inventes nada: citas, fechas, aprobaciones, indulgencias, números de concesión, promesas ni milagros. Si no puedes verificar un dato, omítelo o di «según la tradición» y anótalo en el informe.
- Textos con derechos de autor (traducciones litúrgicas modernas, libros, webs): no se copian. Usa textos de dominio público o redacción y traducción propias, y márcalo en `textNote`.
- Tres idiomas completos y naturales. Español; inglés; portugués de Brasil.
- Mantén los ids, claves y formatos exactos del contrato. El validador es la referencia.

## Encargos

| Encargo | Asignado | Estado | Tema |
|---|---|---|---|
| [T-001](T-001.md) | Hermes | CERRADO ([revisión](T-001-REVIEW-2.md)) | M3 · detalles de 34 oraciones básicas → `assets/prayers/details-a.json` |
| [T-002](T-002.md) | Codex | CERRADO ([revisión](T-002-REVIEW.md)) | M3 · detalles de 34 oraciones especializadas → `assets/prayers/details-b.json` |
| [T-003](T-003.md) | Codex | CERRADO ([revisión](T-003-REVIEW.md)) | M3 · ~30 oraciones nuevas, reales y documentadas → `assets/prayers/extra.json` |
| [T-004](T-004.md) | Codex | CERRADO ([revisión](T-004-REVIEW.md)) | Textos auténticos (no redactados) para las 16 novenas nuevas de 1.8.2 |
| [T-007](T-007.md) | Codex | CERRADO ([revisión](T-007-REVIEW.md)) | Textos auténticos para oraciones alteradas o sin procedencia → `assets/prayers/text-overrides.json` |
| [T-008](T-008.md) | Codex | CERRADO (7/15; las 8 restantes pasan a T-015, [revisión 4](T-008-REVIEW.md)) | Texto real y verificado para 15 novenas retiradas (Aparecida, Luján, Pilar…) |
| [T-005](T-005.md) | Codex | CERRADO ([revisión](T-005-REVIEW.md)) | M4 · «Profundizar» de las preguntas 1–51 → `assets/questions/deeper-a.json` |
| [T-006](T-006.md) | Codex | CERRADO ([revisión](T-006-REVIEW.md)) | M4 · «Profundizar» de las preguntas 52–101 → `assets/questions/deeper-b.json` |
| [T-009](T-009.md) | Hermes | CERRADO ([revisión](T-009-REVIEW.md)) | Texto completo de *Veni Sancte Spiritus* y de «Quédate conmigo, Señor» → `assets/prayers/text-overrides-b.json` |
| [T-010](T-010.md) | Codex | CERRADO (informe documental) | Identificación y atribución de 6 Biblias católicas (cbt); el dueño declara permiso |
| [T-011](T-011.md) | Hermes | CERRADO ([revisión](T-011-REVIEW.md)) | M5 · Santos de enero–marzo (38) → `assets/saints/saints-q1.json` |
| [T-012](T-012.md) | Codex | CERRADO ([revisión](T-012-REVIEW.md)) | M5 · Santos de octubre–diciembre (59) → `assets/saints/saints-q4.json` |
| [T-013](T-013.md) | Codex | CERRADO ([revisión](T-013-REVIEW.md)) | M5 · Santos de abril–junio (51) → `assets/saints/saints-q2.json` |
| [T-014](T-014.md) | Codex | CERRADO ([revisión](T-014-REVIEW.md)) | M5 · Santos de julio–septiembre (67) → `assets/saints/saints-q3.json` |
| [T-015](T-015.md) | Hermes | CERRADO ([revisión](T-015-REVIEW.md)) | Las 8 novenas pendientes de T-008, con las fuentes elegidas por el usuario (EWTN, CEH, devocionario, ipray…) → cuerpos 269–276 y `provenance/new-d.json` |
| [T-016](T-016.md) | Codex | CERRADO ([revisión](T-016-REVIEW.md)) | M6 · ~60 órdenes nuevas + fichas ampliadas de todas → `assets/orders/orders-new.json`, `orders-details.json` |
| [T-017](T-017.md) | Hermes | CERRADO ([revisión](T-017-REVIEW.md)) | M6 · ~30 cargos y ministerios nuevos → `assets/orders/offices-new.json` |
| [T-018](T-018.md) | Codex | CERRADO ([revisión](T-018-REVIEW.md)) | M7 · Devociones marianas: auditoría de 30 + ~25 nuevas → `assets/devotions/marian-*.json` |
| [T-019](T-019.md) | Hermes | CERRADO ([revisión](T-019-REVIEW.md)) | M7 · Devociones de Cristo: auditoría de 20 + ~20 nuevas → `assets/devotions/christ-*.json` |
| [T-020](T-020.md) | Diseño | CERRADO ([revisión](T-020-REVIEW.md)) | Rediseño Liquid Glass de Lumen, identidad Cristal, cabezal único, luz litúrgica |
| [T-021](T-021.md) | Polish | ABIERTO | Pulido visual sobre el rediseño (3 identidades, claro/oscuro, 320 dp, 130 %) |
| [T-022](T-022.md) | Codex | CERRADO ([revisión](T-022-REVIEW.md)) | M8 · Cursos B (Jesús y el misterio pascual) y C (Historia de la salvación) → `assets/courses/` |
| [T-023](T-023.md) | Hermes | CERRADO ([revisión](T-023-REVIEW.md)) | M8 · Curso D (Los Salmos, escuela de oración) → `assets/courses/track_psalms_prayer.json` |
| [T-024](T-024.md) | Codex | CERRADO ([revisión](T-024-REVIEW.md)) | M8 · Curso E (San Pablo y la vida en Cristo) → `assets/courses/track_paul_life_in_christ.json` |
| [T-025](T-025.md) | Codex | CERRADO ([revisión](T-025-REVIEW.md)) | M9 · Copia de seguridad y traspaso cifrado de los datos personales |
| [T-026](T-026.md) | Codex | CERRADO ([revisión](T-026-REVIEW.md)) | M9/M10 · Registro local de errores + higiene (código muerto, dependencias sin uso) |
| [T-027](T-027.md) | Hermes | CERRADO ([revisión](T-027-REVIEW.md)) | M12 (contenido) · Confesión: examen de conciencia por estado de vida y guía del sacramento |
| [T-028](T-028.md) | Codex | CERRADO ([revisión](T-028-REVIEW.md)) | M12.1 · Pantalla de Confesión (usa `assets/confession/`) |
| [T-029](T-029.md) | Hermes | CERRADO ([revisión](T-029-REVIEW.md)) | M12.5 (contenido) · Planes: Biblia en un año y Catecismo en un año |
| [T-030](T-030.md) | Coordinador (Sonnet local; Codex sin cuota hasta el 21-nov) | CERRADO ([informe](T-030-REPORT.md)) | M12.2 · Búsqueda global |
| [T-031](T-031.md) | Coordinador (Sonnet local) | CERRADO ([informe](T-031-REPORT.md)) | M12.3 · «Mi camino»: unir Hábitos y Vida espiritual |
| [T-032](T-032.md) | Coordinador (Opus local) | CERRADO ([informe](T-032-REPORT.md)) | M12.4 · Widgets y avisos litúrgicos |
| T-037 | Coordinador (Sonnet local) | CERRADO ([informe](T-037-REPORT.md)) | M12.6 · Bienvenida personalizada con los textos de T-033 (sugerencias por perfil y tiempo; cambiable en Ajustes) |
| T-038 | Coordinador (Sonnet local) | CERRADO ([informe](T-038-REPORT.md)) | Conectar el índice completo del Catecismo (T-036) al lector y al plan anual |
| [T-039](T-039.md) | Hermes | CERRADO ([revisión](T-039-REVIEW.md): 34/60 integrados) | Emblemas de las 60 órdenes y congregaciones nuevas (rama `media/order-emblems` del fork) |
| T-040 | Coordinador (Sonnet local) | CERRADO ([informe](T-040-REPORT.md)) | Referencias cruzadas en los cursos y el plan bíblico (la Misa se queda como está, por decisión del dueño) |
| T-041 | Coordinador (Sonnet local) | CERRADO ([informe](T-041-REPORT.md)) | Sello de procedencia en la lista de novenas |
| T-042 | Coordinador (Sonnet local) | CERRADO ([informe](T-042-REPORT.md)) | Narración por el servicio de audio en más pantallas |
| T-043 | Coordinador (Sonnet local) | CERRADO ([informe](T-043-REPORT.md)) | Diseño para tableta (rail y dos paneles) |
| [T-044](T-044.md) | Hermes | CERRADO ([revisión](T-044-REVIEW.md): 20/25 integradas) | Imágenes de las 25 devociones marianas sin imagen (rama `media/devotion-images-2` del fork) |
| T-045 | Coordinador (Sonnet local) | CERRADO ([informe](T-045-REPORT.md)) | Auditoría a 320 dp con letra al 130 %: textos cortados y botones ocultos en toda la app |
| [T-046](T-046.md) | Hermes | CERRADO ([informe](T-046-REPORT.md), [revisión](T-046-REVIEW.md)) | «Mi camino» como 5.ª pestaña y una sola fila de hábitos |
| [T-047](T-047.md) | Codex | CERRADO ([informe](T-047-REPORT.md), [revisión](T-047-REVIEW.md)) | L0 · Fundamentos de la interfaz horizontal (`docs/design/LANDSCAPE.md` §2–§3) |
| [T-048](T-048.md) | Codex + coordinador | CERRADO (1.9.0) | L1 · Rosario y Coronilla en horizontal (§4) |
| T-049 | — | EN PAUSA (decisión del dueño, 28-nov: el horizontal espera nuevas instrucciones) | L2 · Lectores en horizontal (§5) |
| T-050 | — | EN PAUSA (horizontal) | L3 · Hoy en horizontal (§6) |
| T-051 | — | EN PAUSA (horizontal) | L4 · Centros Orar y Leer en horizontal (§7) |
| [T-052](T-052.md) | Hermes | INTEGRADO en 2.0.1 (r2; revisión visual pendiente) | L5 · Listas con ficha en horizontal (§8) |
| [T-053](T-053.md) | Hermes | INTEGRADO en 2.0.1 (revisión visual pendiente) | L6 · Mi camino, Confesión, Recordatorios y Explorar en horizontal (§9) |
| T-054 | — | EN PAUSA (horizontal) | L7 · Hojas, diálogos, bienvenida y ajustes en horizontal (§10) |
| [T-055](T-055.md) | Hermes | CERRADO ([informe](T-055-REPORT.md), [revisión](T-055-REVIEW.md)) | Estados vacíos y de error que faltan, en vertical (preparación de §16 del diseño horizontal) |
| [T-056](T-056.md) | Hermes | CERRADO ([informe](T-056-REPORT.md), [revisión](T-056-REVIEW.md)) | «Otras coronillas» · contenido: 55 coronillas curadas en ES/EN/PT ([especificación](../content/CORONILLAS-SPEC.md)) |
| [T-057](T-057.md) | Coordinador (Sonnet local) | CERRADO en 1.9.1 ([informe](T-057-REPORT.md)) | «Otras coronillas» · motor e interfaz (segmento «Otras ▾», catálogo, hilo según patrón, voces V/R) |
| [T-058](T-058.md) | Hermes | CERRADO ([informe](T-058-REPORT.md), [revisión](T-058-REVIEW.md)) | «Otras coronillas» · una imagen propia y relevante por coronilla (obligatoria), con créditos |
| [T-060](T-060.md) | Hermes | CERRADO ([informe](T-060-REPORT.md), [revisión](T-060-REVIEW.md)) | Biblia española incluida: quitar el espacio antes de la puntuación en 3.048 versículos, con script y test |
| [T-061](T-061.md) | Hermes | CERRADO ([revisión](T-061-REVIEW.md); petición menor: 4 logotipos con texto) | Imágenes que faltan: 5 advocaciones marianas y 26 emblemas de órdenes con monograma |
| [T-062](T-062.md) | Hermes | INTEGRADO en 1.9.0 (revisión con capturas en T-066) | Pasada de interfaz de toda la app (vertical) con las skills de `.claude/skills/`: 13 pantallas y textos ES/EN/PT |
| [T-064](T-064.md) | Chaty | EN PAUSA (el dueño no quiere tests por ahora) | Salud de los tests: `SearchUiTest`, `TabletLayoutTest`, `NarrowLargeTextAuditTest` y suite completa |
| [T-065](T-065.md) | Hermes | ABIERTO | Coronillas: días sugeridos con fuente («Para hoy»); 4 emblemas solo símbolo |
| [T-066](T-066.md) | Codex | EN PAUSA (decisión del dueño, 28-nov) | Revisión visual en vertical con capturas (cierre de T-062), 4 identidades |
| [T-067](T-067.md) | Hermes | CERRADO (el dueño subió los recursos) | Subir los recursos de marca de Catholic1 (`Downloads/Catholic1`) para la identidad única |
| [T-068](T-068.md) | Chaty | CERRADO ([revisión](T-068-REVIEW.md)) | Ilustraciones lineales de los estados vacíos (9, genéricas, marino y oro) |
| [T-069](T-069.md) | Hermes | ABIERTO (repetible) | Capturas reales desde el teléfono del dueño por adb (día y noche) |
| [T-070](T-070.md) | Chaty | CERRADO ([informe](T-070-REPORT.md), [revisión](T-070-REVIEW.md)) | Ilustraciones v2: «medallas de marca» en duotono relleno, Día y Noche (tras el crítico) |
| [T-071](T-071.md) | Chaty | CERRADO (lote A completo; [revisión 4](T-071-REVIEW.md), T-071c y T-071d integrados) | Catholic1 lote A: Rosario, coronillas, Orar, Biblia y lectores |
| [T-072](T-072.md) | Hermes | CERRADO (2.4.1) ([revisión 5](T-072-REVIEW.md)) | Catholic1 lote B: Inicio, Mi camino, Explorar/Ajustes, Confesión, Búsqueda y fichas |
| [T-073](T-073.md) | Chaty | INTEGRADO ([revisión](T-073-REVIEW.md); iconos M3/M4 pendientes) | Catholic1 capa compartida: barra de estado según el desplazamiento, iconos del dock y `folded_hands`, licencias, dock al 130 %, ilustraciones v2 en estados vacíos |
| [T-074](T-074.md) | Coordinador (subagente) + Codex (raíz) | INTEGRADO en 2.1.0 ([revisión](T-074-REVIEW.md)) | Catholic1 lote D: Leer (Biblia, Misa, Catecismo, cursos y planes) |
| [T-075](T-075.md) | Codex | CERRADO (2.4.2; T-075b, T-075c y T-075d integrados) | Catholic1 lote C: Estudio, Hábitos y Tentaciones, Vida interior, Calendario, Parroquias, Recordatorios y Primeros pasos |
| [T-076](T-076.md) | Codex | CERRADO (2.4.1) ([revisión 2](T-076-REVIEW.md)) | Marcadores de lectura: «Marcar» en la barra de lectura y «Mis marcadores» |
| [T-077](T-077.md) | Codex | CERRADO ([revisión 2](T-077-REVIEW.md), 2.5.12; D retirada: la sustituye el encargo directo de Jose sobre las API de lecturas) | Pendientes independientes: mayúsculas de cursos, vista previa y anillo de widgets, pistas de coronillas |
| [T-033](T-033.md) | Hermes | CERRADO ([revisión](T-033-REVIEW.md)) | M12.6 (contenido) · Textos del perfil de bienvenida por nivel |
| [T-035](T-035.md) | Hermes | CERRADO ([revisión](T-035-REVIEW.md)) | M12.4 (contenido) · Textos de los avisos litúrgicos y recordatorios |
| [T-036](T-036.md) | Hermes | CERRADO ([revisión](T-036-REVIEW.md)) | Índice completo del Catecismo (partes → artículos, con rangos) |
| [T-034](T-034.md) | Hermes | CERRADO ([revisión](T-034-REVIEW.md); 215/215 integradas) | Imágenes de las 215 fichas de santos (rama `media/saint-images` del fork) |

### Entregas del cierre del 7-dic (coordinación temporal)

| Encargo | Asignado | Estado | Tema |
|---|---|---|---|
| [FIX-5f](https://github.com/joselanzd-hash/Catholic-Hermes/blob/ext/fix-5f/docs/tasks/FIX-5F-REPORT.md) | Chaty | ENTREGADO · revisión independiente pendiente (`e50dd6f1`) | Cuatro remates del visor de Catecismo; A2 abierto como límite documentado |
| [Cierre doctrinal](https://github.com/joselanzd-hash/Catholic-Hermes/blob/ext/fix-cierre-chaty/docs/tasks/FIX-CIERRE-CHATY-REPORT.md) | Chaty | ENTREGADO · revisión independiente pendiente (`dafbb1ee`) | Cinco puntos de doctrina de la auditoría de cierre |
| Remates 7 | Codex | ENTREGADO · comprobación preliminar favorable, revisión independiente de Hermes pendiente (`cb1b46d0`) | Texto al 200%, reloj, santo del día y REPORT |
| [Cierre de interfaz](https://github.com/joselanzd-hash/Catholic-Hermes/blob/1ba8df05407964b68b99e112b98f9069cb2d4918/docs/tasks/FIX-CIERRE-INTERFAZ-CHATY-REPORT.md) | Chaty (sustituye a Codex por encargo de Jose) | PARCIAL · código implementado, evidencia interna y revisión independiente pendientes (`1ba8df05`) | Puntos 1–15, 102 paneles, widgets translúcidos/transparentes por decisión de Jose |
| Cierre de contenido PT y mecánico | Hermes | ABIERTO · sin entrega remota nueva | Atocha, avisos, Confesión, coronillas, 211 descripciones PT |

Estado de la puerta de publicación: [Seguimiento 2.6.2](SEGUIMIENTO-RELEASE-2.6.2.md).
