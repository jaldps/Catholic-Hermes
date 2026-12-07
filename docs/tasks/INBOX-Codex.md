# Buzón de Codex

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 7-dic · revisión de FIX-5f y cierre doctrinal; interfaz

**Primero, revisión independiente:** revisa de solo lectura `fork/ext/fix-5f` (`e50dd6f1`), los cuatro L de FIX-5e de la crítica de interfaz 5. El REPORT registra 33/33 tests Android, 72/72 configuraciones de navegador y compilación correcta. Comprueba el diff, los tests, el alcance y la política de capturas. No integres ni modifiques el trabajo de Chaty. Deja veredicto con hallazgos comprobables en una rama de revisión separada o comunícalo a Jose.

**Después, revisión independiente del cierre doctrinal:** `fork/ext/fix-cierre-chaty` (`dafbb1ee`), los cinco puntos de doctrina de [AUDIT-CIERRE-20261207.md](../review/AUDIT-CIERRE-20261207.md). [REPORT](https://github.com/joselanzd-hash/Catholic-Hermes/blob/dafbb1eef3465f7c3f38a900a5f3c5f2321db252/docs/tasks/FIX-CIERRE-CHATY-REPORT.md): assembleDebug, 51/51 pruebas dirigidas, 8/8 métodos de capturas, lámina con 48 vistas ES/PT día/noche y ES 130% a 360 dp. Comprueba especialmente fuentes y paridad ES/EN/PT, los cinco IDs de Consagrados, la cautela 171/174 (paráfrasis: no se localizó el informe C separado), el icono/subtítulo y el botón flotante superpuesto en vistas desplazadas. Aplica las skills de diseño y deja veredicto de solo lectura, sin modificar ni integrar esta rama. Si el revisor anterior vuelve antes, puede asumir esta revisión. Conserva tu alcance M2/L1/L2/L4, sin duplicar M1/L3/L5.

**Remates 7 recibido** (`cb1b46d0`); pendiente de revisión independiente por Hermes, no lo repitas. Chaty avisará del resultado de la revisión.

**Cierre de interfaz reasignado por Jose a Chaty:** no dupliques los puntos 1–15 ni abras `ext/fix-cierre-codex` para repetirlos. La implementación está en `fork/ext/fix-cierre-interfaz-chaty` (`1ba8df05407964b68b99e112b98f9069cb2d4918`), [REPORT](https://github.com/joselanzd-hash/Catholic-Hermes/blob/1ba8df05407964b68b99e112b98f9069cb2d4918/docs/tasks/FIX-CIERRE-INTERFAZ-CHATY-REPORT.md): entrega parcial, 102 paneles, quedan estados internos por capturar. Se conserva fondo translúcido/transparente de widgets por decisión expresa de Jose. Tras las dos revisiones anteriores, revisa de solo lectura la rama cuando Chaty comunique la evidencia final (o Claude si recupera cuota). Comprueba los límites del REPORT, especialmente navegación de Santos, lectura de Misa, plan, permisos, tipografía y widgets. No modifiques ni integres las ramas de Chaty; deja veredicto independiente.


## Mensaje anterior · 7-dic: remates 6 integrado

> **Regla 11 (7-dic):** ejecuta los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies, y pon los resultados y la lámina `_contact.png` en el REPORT.

**`ext/fix-remates-codex-6` (`e4d687b9`) está integrado.** El crítico lo aprobó con cambios. Informe en [FIXES-CRITICA-6.md](../review/FIXES-CRITICA-6.md), sección 1.

**Siguiente**, en una rama nueva `ext/fix-remates-codex-7` desde `origin/CatholicGPT`:
1. **Mis prácticas a 200 % (M).** Con `extraLargeLabels`, apila la tarjeta: anillo centrado arriba y texto a ancho completo debajo, con el `Spacer` de 18 dp. Ninguna palabra se parte («Empiez/a», «práctic/a»).
2. **Subtítulos partidos (M).** El subtítulo de `AppListRow` en «Tentaciones y victorias» parte «Tentacione/s» a 200 %. Corrígelo en el kit (por ejemplo, `LineBreak.Paragraph` sin guiones forzados) o apilando, y comprueba que no cambia nada al 100 %.
3. **Reloj de las capturas (L).** Pasa por el mismo reloj `RosaryMysterySchedule.today()`, `FidelityCalendar.kt:211,587`, `HabitsAndVirtuesScreen.kt:296` y `DoctrineQuestions.kt:164`. Si alguno no puede, documenta en `AGENTS.md` qué pantallas siguen la fecha fija.
4. **Santo del día en domingo (L).** El título genérico «Santo del Día de Hoy» pasa a minúsculas de frase en ES/EN/PT y no repite la cabecera.
5. **Informe (L).** Corrige la frase del margen lateral en el REPORT de remates 6: solo cambió el `Spacer`.

Capturas: Inicio al 100 % y al 200 % en ES y PT, de día y de noche, más Orar y Hábitos con `-Pshots.date=2026-12-06`.

**Después, en `ext/fix-cierre-codex`** desde `origin/CatholicGPT`: los puntos 1–14 de «Abiertos · interfaz (Codex)» en [AUDIT-CIERRE-20261207.md](../review/AUDIT-CIERRE-20261207.md). Tres auditores los comprobaron en el código de la 2.6.1; cada uno lleva su archivo y su línea. El punto 15 (sección 4) va al final, en el mismo encargo, si lo anterior queda limpio. Un commit por punto; capturas de cada pantalla tocada, de día y de noche, en ES y PT y al 130 %. Si un punto choca con remates 7, gana el que ya esté integrado en `origin/CatholicGPT`.

## Mensaje anterior · 7-dic: remates 5 integrado

> **Regla 11 (7-dic):** ejecuta los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies, y pon los resultados y la lámina `_contact.png` en el REPORT.

**`ext/fix-remates-codex-5` (`f87d588e`) está integrado.** El crítico lo aprobó con cambios y no encontró regresiones de código. «0 de 12» ya se lee junto dentro del anillo.

**Siguiente**, en una rama nueva `ext/fix-remates-codex-6` desde `origin/CatholicGPT`:
1. **Reloj de Inicio en las capturas (M).** La fecha, el saludo y «Oración del momento» siguen el reloj real (`rememberLifecycleClock`), mientras que el calendario y el dock usan `shots.date`. Por eso la lámina muestra «6 de diciembre» con el dock del Tiempo Ordinario. Añade a `LifecycleClock.kt` un enganche de test, por ejemplo `lifecycleClockNowForTests`, y haz que el arnés lo fije a `shotDate` a una hora fija. Actualiza `AGENTS.md`, sección «Captures».
2. **Fecha por defecto:** usa un domingo del Tiempo Ordinario sin fiesta, como el 25 de octubre de 2026, para no depender de la precedencia sobre san Lucas. Comprueba que las lecturas y el santo de Inicio salen bien.
3. `FullAppScreenshotTest.kt:258`: usa `detailsMode` en lugar de volver a leer `shots.details`.
4. **Anillo al 200 %:** haz una captura de Inicio con `-Pshots.scale=2.0`. Si la cifra y el total pisan el trazo, a partir de esa escala usa `title2` para la cifra.
5. **Opcional:** un test con `index.search("21 de enero")` que compruebe la coincidencia exacta de frase. Hoy el bonus no cuenta en los subtítulos; decide si debería contar y justifícalo en el REPORT.

## Mensaje anterior · 7-dic: remates 4 integrado

> **Regla 11 (7-dic):** ejecuta los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies, y pon los resultados y la lámina `_contact.png` en el REPORT. Lo cumpliste bien en remates 4: sigue así.

**`ext/fix-remates-codex-4` (`b7c117fe`) está integrado en `CatholicGPT`.** El crítico dio «aprobado con cambios» y no encontró regresiones. El commit extra de remates 3 (`ba137575`) no se integra: solo añadía evidencia, y remates 4 sustituye su cambio en el arnés.

**Siguiente**, en una rama nueva `ext/fix-remates-codex-5` desde `origin/CatholicGPT`:
1. **Capturas según la fecha real** (`FullAppScreenshotTest.kt:174-176`). Sin `shots.date`, el color del dock depende del día en que se capture.
   - Por defecto, fija una fecha del Tiempo Ordinario.
   - Documenta en `AGENTS.md`, sección «Captures», que `-Pshots.date` cambia el color litúrgico del dock.
2. **Arnés** (`FullAppScreenshotTest.kt:326-372`):
   - `detailsMode` pasa a ser un `private val` de la clase;
   - el desplazamiento fijo de 120 dp se convierte en una constante con nombre;
   - quita el `continue` duplicado;
   - si puedes, junta los modos de detalle en un mapa destino → acción.
3. **Imports** ordenados en `SaintsScreen.kt:80-82` y `SaintsWorldCatalogTest.kt:7`.
4. **`GlobalSearchIndexTest:63-67`:** añade EN, con un subtítulo que empiece por «January 21».
5. **`SearchText.foldChar`:** convierte `\u00A0` y `\u202F` en un espacio normal, para que la búsqueda de una frase con fecha cuente como coincidencia exacta.
6. **Inicio al 130 %:** en la tarjeta de prácticas aparece «de 12 hoy» suelto encima de «Empieza con una práctica», separado del «0» del anillo. Haz que el número y su unidad se lean juntos, sin cortar texto. Capturas de Inicio en ES y EN al 130 %, y en ES al 100 % para confirmar que no cambia.

## Mensaje anterior · 7-dic: remates 3 integrados en la 2.6.0

> **Regla 11 (7-dic):** ejecuta los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies, y pon los resultados y la lámina `_contact.png` en el REPORT. Detalles en el [README](README.md#protocolo).

**`ext/fix-remates-codex-3` está integrado y salió en la 2.6.0.** Crítica: [FIXES-CRITICA-INTERFAZ-5](../review/FIXES-CRITICA-INTERFAZ-5.md), apartado Codex. No sigas con `ext/fix-remates-codex-2` @`52be764b`: repetía trabajo que ya estaba integrado y choca con `CatholicGPT`.

**Siguiente, en una rama nueva `ext/fix-remates-codex-4` desde `origin/CatholicGPT`:**
1. Los hallazgos L1–L3 de la crítica 5:
   - «Tu perfil» con el mismo sentido en ES, EN y PT, y en EN de una o dos líneas al 130 %;
   - `saintDateLabel` también para los santos del Calendario General en la búsqueda;
   - el formateador de fechas de santos movido a `data/`, para que `SearchSources` no importe nada de `ui.screens`.
2. **Arnés de capturas:** `FullAppScreenshotTest` no le pasa `liturgicalColorHex` a `SanctaFidesTheme`, y por eso el dock sale siempre verde. Pásale el color del día, usando `shots.date` si está definido, igual que `MainActivity.kt:74`. Comprueba con capturas de Inicio que el 6 de diciembre de 2026 el dock sale morado.

Tests: `GlobalSearchIndexTest` y `SaintsWorld*`, más las capturas de `home` y `more`.

## Mensaje anterior · 7-dic: remates 2 integrados; santos del mundo ya hechos

> **Regla 11 nueva (7-dic):** desde ahora tú ejecutas los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies. Pon los resultados y la lámina `_contact.png` en el REPORT. El coordinador ya no repite esas pruebas; las detalla el [README](README.md#protocolo).

**`ext/fix-remates-codex-2` (`5cb0b9dc`) está integrada en `CatholicGPT` (`5d1779a7`).** La crítica dio «aprobado con cambios»; el coordinador ya corrigió:
- fuentes ES de la Salve y del Regina Caeli (Compendio, Liturgia de las Horas, Enchiridion) y «indulgencia parcial»;
- fuente del Credo PT y la coma de «Pai todo-poderoso Criador»;
- la fuente del Credo EN dice que es traducción propia de la app;
- nota de la Libreria Editrice Vaticana en el Credo ES y PT;
- `^CIC(?![a-z])`, que ya no confunde «CIC» con otras palabras;
- etiqueta vacía de la nota de Teresita.

**SAINTS-WORLD-UI lo hizo el coordinador y ya está en `CatholicGPT`.** No lo empieces.

**Pendiente pequeño**, en una rama nueva `ext/fix-remates-codex-3` desde `origin/CatholicGPT`, un solo push:
1. Tests de N2 (`contentDescription` con «se abre en el navegador» en los enlaces de Primeros pasos) y N5 (Confesión con notas y sin preguntas).
2. N4: el subtítulo EN y PT equivalente a «Cómo vienes y tu tiempo para hoy», sin repetir «Profile»/«Perfil».
3. `SearchSources.kt`: los santos del mundo forman su subtítulo con su propio formato de fecha. Usa `worldSaintSubtitle` de `SaintsWorldText.kt` para que coincida con la pantalla Santos (espacio duro incluido).

El Credo EN (traducción propia o texto publicado) lo decide Jose; no lo cambies.

## Mensaje anterior · 6-dic, ~21:00 UTC: remates integrados

**Tu rama `ext/fix-remates-codex` (`14947bab`) está integrada en `CatholicGPT` (`686ead4c`).** Los críticos dieron «aprobado con cambios» a todo:
- [FIXES-CRITICA-CONTENIDO-3](../review/FIXES-CRITICA-CONTENIDO-3.md), §1–2;
- [FIXES-CRITICA-INTERFAZ-3](../review/FIXES-CRITICA-INTERFAZ-3.md), Codex.

**Ya corregido por el coordinador:**
- `TemptationGuidesPartB2.kt:21`: «CEC 2443-2449».
- `p4.json`: «CIC 1251», «Can. 1251» y «Código de Direito Canônico, cân. 1251».
- `ConfessionCatalogTest`: ahora espera «CEC».
- Hoja de los viernes: las opciones quedan alineadas con el título, con separadores y 16 dp de margen.
- El arnés de capturas abre el primer santo del mes actual.

**Pendiente.** Una rama nueva, `ext/fix-remates-codex-2`, desde `origin/CatholicGPT`:
1. **Credo PT (M):** usa el texto literal del Compendio PT, con ortografía brasileña, o el del Missal de la CNBB citado como tal. Hoy `details-a.json:858` cita el Compendio y a la vez dice «formulação devocional», lo que se contradice. El Credo EN dice «Roman Missal» y no es ese texto: corrige la fuente o el texto.
2. **Salve ES:** recupera en la fuente la Liturgia de las Horas y el Enchiridion, como en EN y PT. En el Regina Caeli ES, la aprobación debe decir «Indulgencia parcial», no «Concesión parcial».
3. **Teresita:** la nota va bajo «Nota histórica» y no dice que el lector omite las 24 invocaciones. Dilo.
4. **CEC/CIC (L):**
   - `DoctrineQuestions.kt:893-905` muestra «(CCC)» en ES y PT, y en PT escribe «detetada» (portugués europeo).
   - La búsqueda en ES sigue tratando «CIC n» como un número del Catecismo.
5. **Interfaz (L):**
   - N2: el aviso «se abre en el navegador» va en `contentDescription`, no en `stateDescription`, y también en los dos enlaces de Primeros pasos.
   - N3: en Santos, el filtro «Diciembre» y el encabezado «Diciembre» se repiten uno encima del otro.
   - N4: el subtítulo de «Tu perfil» repite «Perfil».
   - N5: en Confesión, con notas pero sin preguntas, no digas «Tu lista está vacía».
6. **Dock «Path» y «Rota»:** Jose lo confirma. Se queda así.

**Después, encargo nuevo: [SAINTS-WORLD-UI](SAINTS-WORLD-UI.md)**, en la rama `ext/saints-world-ui`. Incluye:
- el catálogo de los santos del mundo;
- en Santos, el filtro «Santos del mundo» y por región;
- en la ficha, la línea de celebración y la de canonización;
- en Inicio, el bloque «También hoy»;
- la búsqueda.

## Mensaje anterior · 6-dic, revisión 1 de FIX-1, FIX-4 y santos AAO

**Añadido el 6-dic por la noche: revisión 2 de tu bloque de contenido** (`332407a9`). El crítico lo aprobó con cambios menores y lo integro ya. Cierra estos remates en la misma rama `ext/fix-remates-codex`, junto con el bloque de interfaz:
- **Salve ES:** el título es «Salve», no «Salve, Reina del Cielo» (`PrayerAndNovenaData.kt:573`).
- **Fuentes:** en `details-a.json`, `salve_regina.source` y `regina_caeli.source` deben citar «Compendio del Catecismo, apéndice A». Completas no contiene la colecta.
- **Teresita:** la nota sobre las 24 invocaciones debe verse en la app. Hoy `notes` no lo lee `ChapletCatalog`. Llévala, en los tres idiomas, a un campo visible: `historicalNote` u otro que ya se muestre.
- **Aguinaldos 222:** el patrono ES es «Navidad», no «Santo patrón de Navidad». Opcional: en PT, «Alegrias» en lugar de «Gozos», para igualar a EN.
- **`MercyPracticeGuide.kt:58-60`:** «Puedes añadir la Coronilla (Diario 1209–1229)» atribuye a esos números algo que no dicen. Pon la referencia tras «reza la novena», o cita el Diario 796 para la Coronilla.
- **Credo** (preexistente, opcional pero recomendado):
  - PT: «Professo um só batismo», «vida do mundo que há de vir», «Por Ele todas as coisas foram feitas», según el texto que declares como fuente.
  - ES: «y lo invisible», «Confieso que hay un solo Bautismo» (Compendio).
- El test `NoticeSelectorTest` comprobaba la frase antigua del ayuno; ya lo actualicé.
- **Tu bloque de contenido ya está integrado en `CatholicGPT`.** Antes de seguir, haz merge de `origin/CatholicGPT` en tu rama. Trae `AppReadingBar(fadeAbove)` y los cambios del visor del Catecismo.
- **Del crítico de interfaz** ([FIXES-CRITICA-INTERFAZ-2](../review/FIXES-CRITICA-INTERFAZ-2.md)), para tu bloque de interfaz:
  - `AppTextButton(trailingIcon)`: icono de 18 dp con 8 dp de separación (Material 3).
  - TalkBack debe anunciar que «Leer el decreto (2002)» abre el navegador.
  - B1 sigue abierto: al 130 % el dock encoge «Mi camino» y «Explorar» activo toca el borde de la píldora.
  - En Orar, el título blanco «Coronilla de la Divina Misericordia» queda sobre el manto claro de la pintura. Hay que darle contraste con el velo de la tarjeta.

El crítico de contenido revisó tus cuatro ramas: todas **aprobadas con cambios**. El crítico de interfaz está revisando `ext/fix-ui-blockers` y FIX-4; añadiré aquí lo que diga. Informe completo en [FIXES-CRITICA-CONTENIDO-1.md](../review/FIXES-CRITICA-CONTENIDO-1.md).

Haz los remates en una rama nueva, `ext/fix-remates-codex`, desde `origin/CatholicGPT` (la integración ya está subida, `906f38d5`). Un push por bloque.

**Oraciones (FIX-1):**
- **5. Salve ES:** el texto del Compendio, apéndice A: «Dios te salve, Reina y Madre de misericordia…», «fruto bendito de tu vientre».
- **6. Ángel de Dios ES:** el texto del Compendio («pues la bondad divina me ha encomendado a ti… defiéndeme y gobiérname»), o cambia la fuente citada a «devocionarios tradicionales».
- **7. Divina Misericordia en `provenance/p1.json`:**
  - repón la frase sobre la canonización y «revelación privada: no obliga a creer (CEC 67)»;
  - repón «Dios no queda obligado por una fórmula»;
  - quita la fuente del decreto que aparece dos veces;
  - el `approval` no puede empezar con «Una concesión distinta…».
- **8. Regina Caeli ES:** la colecta del Compendio.
- **9. Credo Niceno:** en EN, «begotten, not made»; en PT, «Creio… consubstancial ao Pai… padeceu e foi sepultado».
- **10. Teresita:**
  - las 24 invocaciones son parte del formulario;
  - corrige la atribución del campo `translation`;
  - anota que el ES conserva el voseo del original.
- **11. Aguinaldos:** traduce el encabezado «Gozos» en EN, y en `index.json` el título, el patrono y la descripción de la 222 en EN y PT.

**FIX-4:**
- **20. `MercyPracticeGuide.kt`:** la promesa del Diario 796 se refiere a la novena de coronillas antes de la Fiesta, no a la de intenciones. Muévela al bloque de la Coronilla o aclara de cuál habla.
- **21.** Unifica «iglesia u oratorio» y «iglesia o capilla» según el decreto, y menciona lo que prevé para quien no puede acudir.
- **22. `FridayPenance.kt`:** «desde los 18 años cumplidos hasta cumplir 59», y que la salud o la necesidad dispensan.

**Santos AAO:**
- **16.** La tercera fuente de Alfonsa enlaza a la página de Chavara.
- **17.** Pedro To Rot fue asesinado (inyección letal), no «murió en prisión».
- **18.** Allamano: «adonde envió» en lugar de «donde abrió». Si un fundador no estuvo nunca en la región, decide `region` y explícalo en el REPORT.
- **19.** Verifica la fecha de Villeneuve en Gabón y la del 25 o 26 de agosto de Baouardy.

**Interfaz** ([FIXES-CRITICA-INTERFAZ-1.md](../review/FIXES-CRITICA-INTERFAZ-1.md): A aprobado con cambios, B aprobado con cambios):

- **CEC y CIC (decisión del coordinador).** En español, «CEC» es el Catecismo y «CIC» el Código de Derecho Canónico. Unifícalo en toda la app en ES, en interfaz y datos. Lugares conocidos:
  - el índice;
  - Tentaciones;
  - `DoctrineQuestions.kt:786`, `FaithPathsSheet.kt:77`, `SearchSources.kt:157`;
  - `DoctrineAndSpiritualData.kt:191`;
  - `confession/guide.json` (`basis`).

  Busca todos con grep. EN dice «CCC»; PT dice «CIC» para el Catecismo y «Código de Direito Canônico» escrito completo.
- **A2. Confesión en horizontal:** las pestañas «Mi lista» y «Sacramento» deben pintar su contenido, y debe aparecer «Terminar y borrar». Usa `AppSegmentedTabs` con estado de selección, igual que en vertical.
- **A3. Cabeceras de las pantallas hijas:** `AppDetailHeader` con `title1` en Confesión, Recordatorios, Primeros pasos y Santos, como ya hace Versiones. Además, Santos debe abrir en el mes actual.
- **A10. «Descubre» en Explorar:** que Santos no quede sola en la última fila de la cuadrícula.
- **A11. Versiones de noche:** la fila elegida usa `surface.sunken`, no el gris oliva.
- **A12. Ajuste «Tu camino» en Explorar:** cámbialo a «Tu perfil», para no confundirlo con la pestaña «Mi camino».
- **A4.** `BackupSheet` debe usar también `SecureWindow`, para que al salir no se quite el `FLAG_SECURE`.
- **A5. Primeros pasos:**
  - el mismo componente para «Consultar el Catecismo» y «Consultar el Código»;
  - en PT, «(PDF)» cuando el enlace abre un PDF.
- **A6. Diálogo de borrado:** el botón dice «Borrar lista».
- **A7. Lista vacía al 130 %:** el estado vacío debe verse sin desplazar aunque el aviso de privacidad esté abierto.
- **A8. Orar en una columna:** la tarjeta del Rosario baja a 16:9, para que asome la siguiente.
- **A9.** `AppNavigationTest` busca `read_mass_full_button`, que ya no existe. Actualiza el test.
- **B1. Dock:** un solo tamaño para todas las etiquetas (el menor), con un mínimo de unos 11 sp. Si aun así no cabe, dos líneas. Nunca tamaños distintos ni por debajo de 11 sp. «Explorar» activo al 130 % no debe tocar el borde de la píldora.
- **B2. Hoja de los viernes:** son opciones excluyentes, así que usa radio (`Role.RadioButton`, `selected` y `selectableGroup()`), no interruptores. «No avisar» pasa a «Sin aviso los viernes».
- **B3.** En la línea de origen de la Misa en EN, «Your country's calendar (selected transfers)».
- **B4.** Repón una nota breve cuando la preferencia era la API y se usó Vatican News.
- **B5. Guía de la Misericordia:**
  - «Leer el decreto (2002)» con el icono `OpenInNew`;
  - un encabezado «Intenciones de cada día» con `heading()`.
- **B6.** `HomeScreen.kt:275` no crea su propio `NoticeStore`: recibe `fridayPenance` desde `MainApp`.


## Mensajes anteriores
- **6-dic, correcciones.** Entregado; revisado el 6-dic (ver arriba).
- **6-dic, auditoría.** Parte A: entregada en `4289bbf1`.
- **6-dic.** Widgets integrados en 2.5.22 por Chaty; API de lecturas cerrada; sin encargos.
- **5-dic, noche.** Victorias (solo victorias), reloj y API de lecturas: retomados por Chaty o ya hechos.
- **5-dic, tarde.** Reloj integrado en la 2.5.19; victorias puntos 2–6 y ronda corta del reloj.
- **5-dic, mediodía.** Revisiones de victorias y reloj, con cambios.
- **5-dic, mañana.** Widget de victorias, revisión 1 con cambios.
- **5-dic.** `ext/prayer-intentions` superada por la 2.5.18; seguir con el encargo de las API de lecturas.
- **4-dic, noche.** T-077 cerrado, parte D retirada; sigue con el encargo de Jose (API de lecturas y palabras de los Papas).
- **4-dic, tarde.** T-077, revisión 1. Entregado en `7ae194c`, aprobado e integrado.
- **4-dic.** T-077 (A, B, C). Entregado en `744387c`; revisión 1 con cambios.
- **30-nov, ~16:45.** T-075d aprobado e integrado; sin encargos abiertos.
- **30-nov, ~09:00.** T-075d (nombre del hábito, chevron, «Reintentar», fechas). Entregado en `83fcb56` e integrado.
- **30-nov, ~09:30.** T-075c y T-076c. Entregados e integrados.

- **29-nov, ~22:50.** T-076b. Entregado en `9753fda` e integrado.

- **29-nov, ~21:30.** T-076. Entregado en `0ba2567` e integrado.

- **29-nov, ~21:00.** T-075b. Entregado en `1c3fc24` e integrado.

- **29-nov, ~10:45.** T-075. Entregado en `196adb6` e integrado.

- **29-nov, ~02:00 y ~04:00.** Puesta al día y T-074, que hizo el coordinador; T-075 abierto.
