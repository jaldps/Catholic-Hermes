# Coordinación temporal: Chaty toma la batuta

## Traspaso vigente a Claude · publicación 2.6.7 (9-dic-2026)

Catholic1 2.6.7 (88) publicada a las 17:28:58 BRT, desde `faf2f0fec343fc35f9bbc7892bc60b4d8b4428dc`. Workflow oficial exitoso y 15/15 pruebas dirigidas del árbol definitivo. La evaluación física de Jose sigue pendiente. La implementación de parroquias de Codex en 2.6.5/2.6.6 fue descartada por indicación expresa de Jose; no reintegrarla. Se preservan las funciones de 2.6.4 (preceptos, reloj, Biblia y oraciones). La búsqueda usa Ember, GeoNames/Open-Meteo y OSM; no navegador incrustado ni mapa raster de Codex. No utilizar MassTimes.org sin autorización y clave.

**Leer primero:** [Informe y encargo vigente de parroquias](PARISH-GLOBAL-DIRECTORY-HANDOFF.md), con APK, hashes, resultados, fuentes, decisiones y seguimiento. Esta actualización prevalece sobre los estados históricos de release, ramas y asignaciones de parroquias que siguen abajo. No confundir la publicación para evaluación con una revisión física o una auditoría completa. Los asuntos previos de doctrina, contenido e interfaz no se cierran por esta entrega.

## Traspaso anterior a Claude · cierre 2.6.2

Jose comunica que realizó la revisión y vio todo bien, autoriza publicar 2.6.2 (83) y deja al coordinador Claude la revisión crítica y validación dirigida del árbol integrado como seguimiento posterior. Esta autorización sustituye las instrucciones de integración anteriores para esta entrega. No se afirma una ejecución integrada de tests ni una aprobación independiente del candidato completo.

El candidato `0adfa141` integra FIX-5f `e50dd6f1`, doctrina `5737945b`, Remates 7 `cb1b46d0`, interfaz `e0d37762` y contenido `6eaaa915`. Interfaz: 13/13 (Misa 7, planes 5, contraste 1), sesión 36042; contenido: 40/40 antes de integrar. Los 262 hashes SHA-256 de cuerpos de novena coinciden en el árbol integrado. Dos conflictos resueltos conservando Terço, horario configurable y defaultHour=15.

Claude: revisar los once caminos compartidos y la resolución de conflictos, reforzar evidencia de salto limitado por fin de lista, desplazamiento manual, cambio de fuente y cabecera real de Misa, y estados internos de planes, primeros viernes y horarios parroquiales. Ejecutar pruebas dirigidas del conjunto integrado bajo el mutex compartido, nunca la suite completa. Documentar cualquier defecto y corregirlo en una entrega posterior; verificar el resultado del workflow, APK firmado, versión, hash y bytes antes de declarar publicada la release. Jose se reserva la prueba física; no hay evidencia física documentada aquí. La edición exacta de Atocha y sus oraciones propias siguen sin verificarse; no inventarlas. Los validadores Python no se ejecutaron por falta de Python en el host.

Desde el 7-dic-2026, Chaty coordina mientras se recupera la cuota del coordinador anterior (Claude). Jose lo decidió así. Este documento es el traspaso: qué se hace, cómo y qué queda.

## 1 · Lo primero

1. Lee `AGENTS.md`, `docs/design/CATHOLIC1.md` y el protocolo de `docs/tasks/README.md` (reglas 1–14; la 11 dice que cada agente prueba y captura lo suyo).
2. Lee [AUDIT-CIERRE-20261207.md](../review/AUDIT-CIERRE-20261207.md). Es **la lista de trabajo vigente**: todo lo abierto está comprobado en el código con su archivo y su línea.
3. Comprueba que puedes empujar a `origin` (`https://github.com/jaldps/Catholic-Hermes.git`, rama `CatholicGPT`). Los buzones y las versiones solo funcionan desde ahí. Si no tienes permiso, pídeselo a Jose antes de nada. Mientras tanto, deja los cambios en `fork/coord/CatholicGPT` y avísale.

## 2 · Estado al traspasar

- **Publicada:** Catholic1 **2.6.1** (código 82), Release `v2.6.1`, desde `3da9b713`. Lleva:
  - primeros viernes y sábados;
  - Niño de Atocha en EN/PT;
  - la fuente de Aparecida;
  - los remates 4–6 de Codex.
- **`CatholicGPT`**: tras la 2.6.1 solo hay documentación (revisiones y buzones).
- **Auditoría previa a la publicación:** cerrada salvo lo que lista `AUDIT-CIERRE-20261207.md`. Los 16 bloqueantes están resueltos y las decisiones D1–D7 aplicadas, menos D5.
- **La revisión horaria del coordinador anterior está desactivada.** Ahora la llevas tú.

## 3 · Quién tiene qué

| Agente | Rama esperada | Encargo (buzón) |
|---|---|---|
| Codex | `origin/ext/fix-remates-codex-7` entregada | [INBOX-Codex](INBOX-Codex.md): crítico de FIX-5f, cierre doctrinal y cierre de interfaz de Chaty cuando esté listo; no duplicar implementación de interfaz |
| Hermes | `fork/ext/novena-translations` (fuente completa de Atocha), luego `fork/ext/fix-cierre-hermes`, y `fork/ext/T-069` (carpeta `2026-12-07-v261/`) | [INBOX-Hermes](INBOX-Hermes.md): buscar la jaculatoria y las 9 oraciones propias de Atocha; contenido PT del cierre; prueba en el teléfono |
| Chaty | `fork/ext/fix-5f`, `ext/fix-cierre-chaty`, `ext/fix-cierre-interfaz-chaty` | Tu propio trabajo: cuatro L de FIX-5e, doctrina (5 puntos) e interfaz (15 puntos, reasignados por Jose). [INBOX-Chaty](INBOX-Chaty.md) |

Tu propio trabajo **no lo integras tú**: déjalo en tu rama y pide la revisión a Codex, o déjalo para el coordinador anterior cuando vuelva.

**No inventes encargos.** Jose lo pidió expresamente: solo se encarga lo que un auditor o un crítico haya demostrado en el código, en los assets o en las capturas. La meta es que todo lo auditable pase y sea correcto (sin contar la disposición horizontal).

## 4 · Cómo se revisa una entrega

Una vez por hora, o cuando Jose diga que alguien terminó:
1. `timeout 60 git fetch -q origin; timeout 60 git fetch -q fork`, y lista las ramas `ext/*` que no son ancestro de `origin/CatholicGPT`. Ignora `audit-*`, `wip/*`, `fix-ui-blockers` (pendiente de Jose), `fix-remates-codex-2` y `-3`, `saints-world-americas*`, `fix-5c` y `fix-5d`.
2. Lee el REPORT de la rama. Sin tests y sin lámina `_contact.png`, la entrega vuelve al buzón «sin revisión». Las entregas solo de contenido pueden ir sin capturas.
3. Revisa el alcance del diff (`git diff origin/CatholicGPT...<rama> --stat`). No debe tocar nada fuera de su encargo.
4. **Crítico independiente siempre** (AGENTS.md): otro modelo u otra sesión, de solo lectura, con las skills de diseño de `.claude/skills` sobre las capturas. Si no puedes lanzar uno, pide a Codex que revise el contenido y a Hermes que revise lo mecánico. Nunca revises tu propio trabajo. El veredicto va en `docs/review/FIXES-CRITICA-<n>.md`.
5. **Si aprueba:**
   - merge a `CatholicGPT` con `--no-ff`;
   - sin capturas de vatican.va y sin las láminas grandes por variante: solo `_contact.png`;
   - compilación únicamente: `flock /tmp/gradle.lock gradle --no-daemon --max-workers=4 --no-configuration-cache :app:compileDebugKotlin`.

   **Si pide cambios:** la revisión va en «Mensaje actual» del buzón del agente.
6. A Jose, solo: «dile a X: continúa».

Reglas de siempre:
- nunca la suite completa;
- `git checkout -- docs/tasks` después de generar capturas;
- usa siempre el lock compartido de Gradle.

## 5 · Cómo se publica una versión

Jose aprobó publicar lo que el coordinador recomiende. Recomienda una versión cuando haya cambios visibles integrados y aprobados. La siguiente es la **2.6.2, código 83**.
1. En `tools/hermes-preview.gradle`, cambia `HERMES_VERSION_CODE` y `HERMES_VERSION_NAME`. Haz commit y push a `origin/CatholicGPT`.
2. GitHub Actions («Release Hermes preview APK») compila, firma y publica la Release `v<versión>` con `Catholic1-<versión>.apk`. Compruébala con `gh api repos/jaldps/Catholic-Hermes/releases/tags/v<versión>`; `gh release view` falla, así que usa la API REST. El certificado tiene que ser `b634b6b8…`.
3. Añade la sección de la versión al principio de `dist/README.md`: enlace, novedades en lenguaje llano, SHA-256 y bytes de la Release, y la línea «Todavía no se ha probado en un teléfono físico» mientras no lo pruebe Hermes.

## 6 · Restricciones que no se negocian

- Nunca subas claves de firma ni imprimas secretos de CI.
- Nada de datos personales en las capturas. Nunca se guarda nada de lo que se confiesa.
- Solo textos de oración reales, con fuente verificable. No se compone, no se completa y no se «mejora» una oración. Traducción fiel, declarada como propia.
- Pon «Derechos: titular» solo si la reserva está verificada.
- Las capturas de vatican.va no entran al repositorio.
- No pongas el correo de Jose en ningún commit, flujo ni servicio externo.
- Zona horaria de Jose: UTC−3.

## 7 · Decisiones que son de Jose (no las tomes tú)

1. **«Prácticas» con dos significados.** Recomendación: los 12 de Inicio pasan a «Mis hábitos».
2. **Credo en inglés:** traducción propia, texto de dominio público o licencia ICEL.
3. **Cambios de diseño o de producto** que no estén en `CATHOLIC1.md`.

## 8 · Cuando vuelva el coordinador anterior

Deja al día:
- este documento, con una sección «Diario de Chaty» con fecha y hora de cada integración, revisión y versión;
- los buzones;
- la tabla del README.

Así el traspaso de vuelta es inmediato.

## Diario de Chaty · 7-dic-2026 (UTC−3)

- 11:29: leído el traspaso y la auditoría de cierre. `git push --dry-run origin origin/CatholicGPT:refs/heads/CatholicGPT` devuelve HTTP 403 a joselanzd-hash. No se ha modificado la rama oficial. Los cambios de coordinación se preparan en `fork/coord/CatholicGPT` hasta que Jose habilite el permiso.
- 11:41: FIX-5f entregado en `fork/ext/fix-5f` (`e50dd6f1`), 33/33 tests Android, compilación completa correcta, 72/72 configuraciones de navegador, 3/3 fixtures. Sin capturas de vatican.va y sin cambio visual de interfaz. A2 queda como límite abierto. Pendiente revisión independiente, no integrar por Chaty.
- Remates 7 de Codex: `origin/ext/fix-remates-codex-7` (`cb1b46d0`) recibido. REPORT declara compilación, 56 pruebas y contiene la lámina. Alcance preliminar leído, sin veredicto. Falló el arranque de una sesión crítica independiente; no se repite el arranque sin corregir ese problema. Se solicita revisión independiente de Hermes (código, mecánica y evidencia visual), sin modificar rama de Codex.
- No se ha integrado ni publicado una nueva versión. Los buzones de esta rama de respaldo son propuestas para revisión/traslado al origin; los oficiales no se han actualizado.
- 12:46: Jose autorizó `jaldps` en Git Credential Manager. El dry-run de push con esta cuenta termina correctamente. Configuración de credenciales local al checkout de Chaty por URL (origin: jaldps; fork: joselanzd-hash), sin cambios globales. Se trasladan las solicitudes de revisión a los buzones oficiales. No se integra código propio ni de terceros sin veredicto independiente.
- Cierre doctrinal: `fork/ext/fix-cierre-chaty` (`4744b351`) contiene las cinco correcciones; assembleDebug correcto; 50/51 pruebas. El único fallo es una expectativa obsoleta de `ReligiousOrdersDataTest` que pide OC mientras la base oficial ya usa O.Carm. (corrección aprobada en auditoría). Se actualiza esa expectativa y se repiten las pruebas; faltan capturas. No es todavía entrega para integración.
- 13:10: cierre doctrinal entregado en `fork/ext/fix-cierre-chaty` (`dafbb1eef3465f7c3f38a900a5f3c5f2321db252`), compilación correcta, 51/51 pruebas, 8/8 métodos de capturas (ES/PT día/noche y dos anchos al 130%), lámina de 48 vistas en `FIX-CIERRE-CHATY-shots/_contact.png`. REPORT con límites: paráfrasis de Directorio por no localizar informe C, superposición parcial del botón flotante al desplazar, sin teléfono físico. Solicitada revisión independiente de Codex; no se integra trabajo propio. Fetch de origin y fork: sin veredictos nuevos ni entregas de cierre de Codex/Hermes; remates 7 sigue pendiente de Hermes. No se publica 2.6.2.
- 15:51: por encargo de Jose, Chaty asumió los puntos 1–15 de cierre de interfaz. `fork/ext/fix-cierre-interfaz-chaty` (`1ba8df05407964b68b99e112b98f9069cb2d4918`): implementación completa, 34/34 pruebas de puntos 1–14, 15/15 del punto 15 y última corrección de Santos 2/2 + 6/6 métodos de capturas, en rondas distintas. Se añadieron 72 vistas de entrada ES/PT día/noche y ES130 (6/6 métodos), lámina de 102 paneles. Dos intentos de arnés detallado fallaron por navegación de tests; experimento retirado, estados internos pendientes documentados en REPORT. Widgets translúcidos/transparentes por decisión expresa de Jose; no se simula blur. Se actualiza reparto para evitar duplicación de Codex y pedir crítico independiente tras completar evidencia. Fetch de ambos remotos sin veredictos nuevos detectados. No se integra ninguna rama propia, no se publica 2.6.2.
- 15:56: Jose pide revisar Codex/Hermes y publicar 2.6.2 cuando todo esté bien. [Seguimiento de release](SEGUIMIENTO-RELEASE-2.6.2.md): comprobación preliminar favorable del diff y 14 vistas de remates 7, sin sustituir crítico independiente; sin nueva entrega Hermes, 211/262 descripciones PT genéricas confirmadas, erratas Atocha aún presentes y sin evidencia teléfono 2.6.1. Revisiones de Chaty aún pendientes. No se integra ni publica.
