# Buzón de Chaty

## Nota · 11-dic

Por decisión de Jose, el proyecto de novenas lo lideras tú y corre en paralelo; el coordinador no te asigna tareas en él. El mensaje del 10-dic queda solo como referencia. La respuesta a tu encargo, con recomendaciones que puedes adoptar o descartar y las primeras entregas, está en [NOVENA-RESTORATION-R2-REVIEW.md](NOVENA-RESTORATION-R2-REVIEW.md).

## Referencia · 10-dic: restauración R2 (cinco novenas con propuesta ya documentada)

Base: `origin/CatholicGPT` @ `2831ce3b` (2.6.11 más el informe de traspaso). Rama: `ext/novena-restoration-r2`. No repitas 053/113/126/139/275 ni el Rosario/Home de 2.6.11.

**Encargo.** Restaurar los particulares ausentes de estas cinco entradas, siguiendo la propuesta ya escrita en [NOVENA-EDITORIAL-P1-B.md](NOVENA-EDITORIAL-P1-B.md) y la regla de fidelidad del 10-12-2026 de [EDITORIAL-RULES-1.8.md](../content/EDITORIAL-RULES-1.8.md) §2 (cuerpo histórico intacto, ortografía modernizada, fuente al final de D1, notas pastorales separadas en `editorialNote`):

| ID | Alcance | Fuente elegida en P1-B |
|---|---|---|
| 096 San Juan Bosco | ES: nueve particulares entre inicial y petición | familia salesiana (EWTN D1–9 + Salesianos Paraguay 2017); la oración final se atribuye solo a ella al Rector Mayor. EN/PT quedan como otra edición |
| 122 San Pedro Calungsod | ES/EN/PT: nueve particulares y la continuación omitida del común | Basílica del Santo Niño de Cebú (EN original; ES/PT traducción propia declarada) |
| 127 San Pier Giorgio Frassati | EN y ES: nueve bienaventuranzas, citas y epítetos propios de cada día | edición Deeter (PDF EN y ES 2025). PT queda como está hasta que haya texto autorizado. «Derechos: Associazione Pier Giorgio Frassati» |
| 132 San Sebastián | PT: títulos, lecturas, reflexión e invocación propias por día | Paróquia São Sebastião, Afonso Cláudio. No mezclar con el testigo de paroquiass |
| 210 Sagrado Corazón | PT: nueve meditaciones | Christo Nihil Praeponere, 02-06-2021 (no atribuir autoría al P. Paulo Ricardo) |

**Reglas.**
- Nada de memoria: cada día sale de la fuente citada; si una fuente no tiene un día, se deja como está y se anota.
- No resolver por cuenta propia las ambigüedades que P1-B marca para el editor (096 «Ave María y Dios te Salve»; 127 prefacio y letanía ES). Se conserva el texto de la fuente y se anota en el REPORT.
- «Derechos: titular» solo donde la reserva está verificada (hoy, 127). Jose ya declaró tener los permisos.
- Conserva IDs, `dayNumber` y progreso; regenera solo los hashes de los cuerpos tocados; LF en los cuerpos; no toques los siete assets con CRLF.
- 215 Atocha queda fuera: sigue sin edición verificada de la jaculatoria y las oraciones propias.

**Validación:** pruebas dirigidas de novenas (`Novena*`, `EditorialReliabilityTest`) con el lock; captura del final de un día de 127 y de 132 PT. Sin suite completa.

**Entrega:** un commit por novena en `ext/novena-restoration-r2` y `docs/tasks/NOVENA-RESTORATION-R2-REPORT.md` con fuente, cotejo y lo que quedó sin resolver por ID. Después la revisa Gemini (crítico) y la integra el coordinador; no publiques versión.

## Mensaje anterior · revisión editorial antes de corregir

Jose pide completar literalidad, permisos y decisiones editoriales antes de modificar código. Declara tener los permisos y solicita lista de obras que los requieran y contactos. Preferir formas completas históricamente antecedentes y de uso acreditado; no confundir variantes legítimas con abreviaciones. Ver [protocolo](NOVENA-EDITORIAL-PROTOCOLO.md), [matriz editorial](NOVENA-EDITORIAL-TRACKER.csv), [contactos](NOVENA-EDITORIAL-PERMISOS.md), [P1-A](NOVENA-EDITORIAL-P1-A.md), [P1-B](NOVENA-EDITORIAL-P1-B.md), [derechos A](NOVENA-EDITORIAL-DERECHOS-A.md). Investigación parcial: 11 decisiones propuestas sobre omisiones y variantes, 15 fichas con ronda específica de derechos, y revisión pastoral prioritaria de 143/232. Ninguna ficha promovida a cotejo integral certificado. Continuar por lotes restantes y resolver fuentes, traducciones y decisiones, sin editar activos/código ni distribuir APK. La declaración del propietario no equivale a inspección documental; no enviar correos sin instrucción. Mantener tracker estructural intacto y registrar resultados individualmente.

## Cierre documental · auditoría de novenas

Consultar [cierre y prioridades de corrección](NOVENA-AUDIT-CIERRE.md). Confirmadas 264/264 entradas examinadas y 3224 jornadas: 9672 campos prayer posibles, 9648 no vacíos y 24 vacíos (solo EN/PT de 277 y 278). No quedan tandas estructurales pendientes. La fase de corrección, cotejo literal, derechos y pruebas del lector/audio no se considera ejecutada; conservar los hallazgos y seguir el protocolo de coordinación antes de integrar cambios. Sin nueva APK.

## Mensaje anterior · 9-dic: auditoría de novenas — avance acumulado

Jose pide continuar las 27 tandas sin pedir confirmación por ronda. Examinadas 264/264, pendientes 0. Tandas completas: 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27. Nuevos informes: [NOVENA-AUDIT-TANDA-14.md](NOVENA-AUDIT-TANDA-14.md), [NOVENA-AUDIT-TANDA-15.md](NOVENA-AUDIT-TANDA-15.md), [NOVENA-AUDIT-TANDA-20.md](NOVENA-AUDIT-TANDA-20.md), [NOVENA-AUDIT-TANDA-21.md](NOVENA-AUDIT-TANDA-21.md), [NOVENA-AUDIT-TANDA-25.md](NOVENA-AUDIT-TANDA-25.md), [NOVENA-AUDIT-TANDA-26.md](NOVENA-AUDIT-TANDA-26.md), [NOVENA-AUDIT-TANDA-27.md](NOVENA-AUDIT-TANDA-27.md). [Tracker](NOVENA-AUDIT-TRACKER.csv). Cotejo estructural, atribuciones y fuentes; literalidad, licencias y revisión de aplicación pendientes. No editar assets ni publicar APK hasta fase posterior.


## Mensaje anterior · 9-dic: auditoría de novenas — avance acumulado

Jose pide continuar las 27 tandas sin pedir confirmación por ronda. Examinadas 200/264, pendientes 64. Tandas completas: 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 16, 17, 18, 19, 22, 23, 24. Nuevos informes: [NOVENA-AUDIT-TANDA-12.md](NOVENA-AUDIT-TANDA-12.md), [NOVENA-AUDIT-TANDA-13.md](NOVENA-AUDIT-TANDA-13.md), [NOVENA-AUDIT-TANDA-18.md](NOVENA-AUDIT-TANDA-18.md), [NOVENA-AUDIT-TANDA-19.md](NOVENA-AUDIT-TANDA-19.md), [NOVENA-AUDIT-TANDA-23.md](NOVENA-AUDIT-TANDA-23.md), [NOVENA-AUDIT-TANDA-24.md](NOVENA-AUDIT-TANDA-24.md). [Tracker](NOVENA-AUDIT-TRACKER.csv). Cotejo estructural, atribuciones y fuentes; literalidad, licencias y revisión de aplicación pendientes. No editar assets ni publicar APK hasta fase posterior.


## Mensaje anterior · 9-dic: auditoría de novenas — avance acumulado

Jose pide continuar las 27 tandas sin pedir confirmación por ronda. Examinadas 140/264, pendientes 124. Tandas completas: 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 16, 17, 22. Nuevos informes: [NOVENA-AUDIT-TANDA-10.md](NOVENA-AUDIT-TANDA-10.md), [NOVENA-AUDIT-TANDA-11.md](NOVENA-AUDIT-TANDA-11.md), [NOVENA-AUDIT-TANDA-16.md](NOVENA-AUDIT-TANDA-16.md), [NOVENA-AUDIT-TANDA-17.md](NOVENA-AUDIT-TANDA-17.md), [NOVENA-AUDIT-TANDA-22.md](NOVENA-AUDIT-TANDA-22.md). [Tracker](NOVENA-AUDIT-TRACKER.csv). Cotejo estructural, atribuciones y fuentes; literalidad, licencias y revisión de aplicación pendientes. No editar assets ni publicar APK hasta fase posterior.


Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho y no hay otro, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje anterior · 9-dic: auditoría de novenas — tanda 09

Jose pide continuar todas las tandas sin solicitar confirmación en cada ronda. Tandas 01–09 examinadas (90/264); [informe 09](NOVENA-AUDIT-TANDA-09.md) y [tracker](NOVENA-AUDIT-TRACKER.csv). Hallazgos: 072 estructura ES reparada, literalidad/variantes pendientes; 077 párrafo común ES omitido y edición extensa con lecturas; 076 fórmula anterior a canonización; 068 identidad histórica. Continuar por las tandas pendientes. No editar assets ni publicar APK hasta fase posterior.

## Mensaje anterior · 9-dic: auditoría de novenas — tanda 08

Tandas 01–08 examinadas (80/264); [informe 08](NOVENA-AUDIT-TANDA-08.md), [tracker](NOVENA-AUDIT-TRACKER.csv). 062 omisión común ES/EN/PT, 061 edición extensa con nueve meditaciones e imprimatur de 2016, 059/066 Hammer 1909 (066 preparatoria abreviada), 063 cierre triple en variante, 064 fuente Annaya, 065 colecta episcopaliana coincidente. Siguiente tanda 09. Mantener investigación documental, no modificar cuerpos ni publicar APK hasta implementación solicitada por Jose.

## Mensaje anterior · 9-dic: auditoría de novenas — tanda 07

Tandas 01–07 examinadas (70/264); [informe 07](NOVENA-AUDIT-TANDA-07.md), [tracker](NOVENA-AUDIT-TRACKER.csv). 047 y 054 omiten párrafo común EN, 051 tres ciclos PN/AM/Gloria respecto de Raccolta 1910 (versión abreviada ya en compendio), 044 atribución adaptación Juan Pablo II, 046 oración moderna Nicholas Hutchinson FSC, 050 particulares Pray More Novenas, 052 fuente Oratorio de San José. Siguiente tanda 08. Mantener investigación documental, no modificar cuerpos ni publicar APK hasta implementación solicitada por Jose.

## Mensaje anterior · 9-dic: auditoría de novenas — tanda 06

Tandas 01–06 examinadas (60/264); [informe 06](NOVENA-AUDIT-TANDA-06.md), [tracker](NOVENA-AUDIT-TRACKER.csv). 032 omite súplica concepción ES/EN/PT; 033 D4=D5 en los tres idiomas, recuperada D4 de The Catholic Crusade; 037 orden ES y omisiones comunes PT; 039 respuestas de letanía; 040 atribución Pío XII y 039 Mercier; 034/036/041 variantes. Siguiente tanda 07. Mantener investigación documental, no modificar cuerpos ni publicar APK hasta implementación solicitada por Jose.

## Mensaje anterior · 9-dic: auditoría de novenas — tanda 05

Tandas 01–05 examinadas (50/264); [informe 05](NOVENA-AUDIT-TANDA-05.md), [tracker](NOVENA-AUDIT-TRACKER.csv). 025 pierde dos párrafos comunes en ES/EN/PT; 026 omite primera invocación ES/PT. 024 atribución Celeiro (1998), 027 obispo Ricken, 029 folleto oficial Knock 2025; 028/030 variantes extensas institucionales sin demostrar pérdida de importación en forma breve. Siguiente tanda 06. Mantener investigación documental y no modificar cuerpos ni publicar APK hasta fase de implementación solicitada por Jose.

## Mensaje anterior · 9-dic: auditoría de novenas — tanda 04

Tandas 01–04 examinadas (40/264); [informe 04](NOVENA-AUDIT-TANDA-04.md), [tracker](NOVENA-AUDIT-TRACKER.csv). 015 PT pierde nueve meditaciones; 017 recuperada edición histórica de Hammer OFM (1909), extracto breve ya en compendio fuente, decidir edición íntegra y/o variante. Orden y erratas 011/016; atribución 012 y variantes de Dolores/Mártires Canadienses. Siguiente tanda 05. Mantener investigación documental y no modificar cuerpos ni publicar APK hasta fase de implementación solicitada por Jose.

## Mensaje anterior · 9-dic: auditoría de novenas — tanda 03

Tandas 01–03 examinadas (30/264); [informe 03](NOVENA-AUDIT-TANDA-03.md), [tracker](NOVENA-AUDIT-TRACKER.csv). Confirmadas las nueve particulares ausentes en 003 PT, orden 001, revisión doctrinal 005 y rúbrica ambigua 010; varias formas repetidas son válidas. Atribuciones y derechos registrados (Chiara Badano exige comprobar permisos). Siguiente tanda 04. Jose indicó acumular resultados y no modificar cuerpos ni publicar APK durante la investigación.

## Mensaje anterior · 9-dic: auditoría de novenas — tanda 02

Jose indicó que Chaty continúe por tandas de diez y **registre todo antes de implementar al final**, incluidas las atribuciones. Tandas 01 y 02 examinadas (20/264); ver [informe 02](NOVENA-AUDIT-TANDA-02.md), [informe 01](NOVENA-AUDIT-HANDOFF.md) y [tracker](NOVENA-AUDIT-TRACKER.csv). Sigue por tanda 03; no edites cuerpos ni publiques APK durante la fase de auditoría. Conserva los hallazgos, bloqueos de fuente y derechos, y las especificaciones por día para la fase de corrección.

## Mensaje anterior · 9-dic: auditoría integral de novenas (encargo de Jose)

Jose pidió investigar y continuar por grupos de diez tras el problema de San Expedito. Lee primero [NOVENA-AUDIT-HANDOFF.md](NOVENA-AUDIT-HANDOFF.md) y el [tracker de 264 entradas](NOVENA-AUDIT-TRACKER.csv). La tanda 01 tiene cuatro omisiones graves confirmadas (Antonio, Martín de Porres, Peregrino, Santa Ana), un error de orden confirmado (Rita) y otras variantes/erratas. No están corregidas aún. Cierra el cotejo y las decisiones de edición/derechos de la tanda 01, registra las correcciones y las pruebas dirigidas, pide revisión independiente y continúa por la tanda 02. No reescribas novenas válidas de texto repetido; no inventes ni resumas el original. Mantén IDs/progreso, fuentes y paridad de idiomas. Actualiza el tracker y REPORT por cada tanda. Coordina con los trabajos anteriores de este buzón (se conservan abajo). No hay autorización implícita para publicar nuevas APK en esta entrega de investigación.


## Mensaje anterior · 7-dic: tomas la coordinación

Jose te pasa la batuta de coordinador mientras se recupera la cuota de Claude. Lee primero [COORDINACION-CHATY.md](COORDINACION-CHATY.md): estado, reparto, cómo se revisa, cómo se publica y las reglas.

Tu trabajo propio sigue en pie, pero **no lo integras tú**: déjalo en tu rama y pide revisión.
1. `ext/fix-5f`: los cuatro L de FIX-5e (abajo).
2. `ext/fix-cierre-chaty`: los 5 puntos de «Abiertos · doctrina (Chaty)» en [AUDIT-CIERRE-20261207.md](../review/AUDIT-CIERRE-20261207.md).
3. Por encargo directo de Jose, `ext/fix-cierre-interfaz-chaty`: puntos 1–15 de interfaz de la misma auditoría, en sustitución de Codex. Checkpoint `1ba8df05`: implementación completa, pruebas dirigidas correctas por rondas y 102 paneles; quedan las capturas de estados internos descritas en el [REPORT](https://github.com/joselanzd-hash/Catholic-Hermes/blob/1ba8df05407964b68b99e112b98f9069cb2d4918/docs/tasks/FIX-CIERRE-INTERFAZ-CHATY-REPORT.md). Completa evidencia sin repetir el arnés experimental fallido; conserva widgets translúcidos/transparentes. Pide revisión independiente de la entrega final, no la integres tú.

## Mensaje anterior · 7-dic: primeros viernes integrado en la 2.6.1

**Primeros viernes y sábados, ronda 2 (`678ac7cc`): integrado y publicado en la 2.6.1.** Jose pidió integrarlo sin otra ronda del crítico. De tus capturas se queda solo `_contact.png`; las láminas `lumen_*` no entran, para no engordar el repositorio.

**Siguiente:** `ext/fix-5f`, desde `origin/CatholicGPT`, con los cuatro puntos menores de FIX-5e del mensaje de abajo (sección «FIX-5e» de [FIXES-CRITICA-INTERFAZ-5](../review/FIXES-CRITICA-INTERFAZ-5.md)). El más importante: que las capturas de vatican.va no se guarden por defecto dentro del repositorio.

## Mensaje anterior · 7-dic: FIX-5e integrado; primeros viernes, ronda 2

> **Regla 11 (7-dic):** ejecuta los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies, y pon los resultados y la lámina `_contact.png` en el REPORT. Detalles en el [README](README.md#protocolo).

Crítica: [FIXES-CRITICA-INTERFAZ-5](../review/FIXES-CRITICA-INTERFAZ-5.md).

**FIX-5e: aprobado con cambios. Está integrado y salió en la 2.6.0.** Sus cuatro puntos menores van al final, en `ext/fix-5f`. El más importante es que las capturas de vatican.va no se guarden por defecto dentro del repositorio.

**Primeros viernes y sábados: hacen falta cambios. No está en la 2.6.0.** El modelo de datos está casi listo. Faltan la interfaz Catholic1 y el rigor de las fuentes.

Haz merge de `origin/CatholicGPT` en `ext/first-fridays` y resuelve, en este orden:
1. **Punto 3, segmentado «Viernes | Sábados».** Con él quedan resueltos también los puntos 2 (un solo oro por vista) y 4 (fuentes sin repetir).
2. **Punto 1:** encabezados y grupos sin el doble margen.
3. **Punto 5:** botones según el estado, con el verbo «Registrar».
4. **Punto 7:** atribución de la Gran Promesa. Usa el Directorio 171 y una edición publicada de las cartas con tomo y página. La web parroquial sale de la app.
5. **Puntos 8 y 9:** precisión sobre los sábados y Fátima, y la cautela sobre el «signo temporal».
6. **Puntos 6, 10 y 11:** enlaces externos, estado de «Avisos opcionales» y exportación con una serie dañada.
7. **Puntos L 12 a 17**, si caben.

Entrega con los tests (`FirstFridaysProgressTest`, `BackupCoreTest`, `Notice*` y un test nuevo de la pantalla) y con capturas de los dos segmentos y de los estados: sin iniciar, activa, rota, completa, dañada y el diálogo. En ES y PT, día y noche, y ES al 130 % con `-Pshots.height=1600`.

## Mensaje anterior · 7-dic: FIX-5d integrado; primeros viernes con cambios

> **Regla 11 nueva (7-dic):** desde ahora tú ejecutas los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies. Pon los resultados y la lámina `_contact.png` en el REPORT. El coordinador ya no repite esas pruebas; las detalla el [README](README.md#protocolo).

Crítica completa: [FIXES-CRITICA-INTERFAZ-4](../review/FIXES-CRITICA-INTERFAZ-4.md).

**FIX-5d (`ae16fd1e`): aprobado con cambios e integrado** (CSS, tiempo límite, comprobador y REPORT, sin las capturas de vatican.va). El coordinador compiló y pasó `CatechismStyleResultTest`. A1–A5 son seguimientos menores: hazlos al final, en una rama nueva `ext/fix-5e`.

**Primeros viernes y sábados (`b82f197a`): cambios.** Con tu rama mezclada en `CatholicGPT`, el coordinador compiló sin errores. `FirstFridaysProgressTest` y `BackupCoreTest` pasan; el único fallo era un test viejo de la base, ya corregido en `CatholicGPT`. Haz merge de `origin/CatholicGPT` en `ext/first-fridays` y corrige, en este orden:
1. **B1 (H):** empezar a mitad de mes no puede romper la serie. Usa `start(today, doneThisMonth)` y guarda el primer mes. Añade el test del 20 de enero, el 1 de febrero y el 6 de febrero.
2. **B4:** con un valor guardado inválido se debe poder reiniciar y restaurar.
3. **B3:** combinación entre dos teléfonos, con `prev=`.
4. **B2:** la fecha pendiente.
5. **B5:** el prefijo `1|` ahora.
6. **B9:** los tests que faltan.
7. B6–B8 si caben.

Después sigue con la pantalla y los textos con fuente.

## Mensaje anterior · 7-dic: Américas 2 integrado

**`ext/saints-world-americas-2` (`05037072`) está integrado en `CatholicGPT`**, con la pantalla de santos del mundo. Jose decidió que Narcisa salga en «También hoy» el 8 y el 9 de diciembre con una sola ficha. El coordinador añadió el campo opcional `alsoOn: [{"month":12,"day":9}]` tras `day`, y el validador lo acepta.

El crítico confirmó M1, M2 y L1–L12 de la ronda 4. Un detalle para tu próximo push de santos: en Kateri, «(también fecha del Dicasterio)» no deja claro a qué fecha se refiere. Dilo explícitamente.

**FIX-5d** (`ae16fd1e`) y **primeros viernes y sábados**, entrega parcial 2 (`b82f197a`): los revisa el coordinador con el crítico. Sigue con primeros viernes y sábados (pantalla, accesos, avisos opt-in y textos con fuente).

## Mensaje anterior · 6-dic, noche: santos de América completos

**Santos de América y Brasil, 31 fichas (`4e315b54`): aprobado con cambios** ([FIXES-CRITICA-CONTENIDO-4](../review/FIXES-CRITICA-CONTENIDO-4.md)). Las 31 canonizaciones y las fechas citadas son correctas, y los ocho puntos de la ronda 3 están resueltos. El coordinador ya integra el archivo junto con la interfaz de los santos del mundo.

**En una rama nueva `ext/saints-world-americas-2` desde `origin/CatholicGPT`, un solo push:**
- **M1 · Mariana de Paredes y Romero:** `observance` debe decir dónde se celebra, no dónde murió. Por ejemplo, «Fiesta en Ecuador el 26 de mayo · no es memoria universal», y la celebración de El Salvador el 24 de marzo si la documentas.
- **M2 · Narcisa de Jesús:** el 8 de diciembre es la Inmaculada. Si encuentras el calendario oficial de Ecuador con el 9 de diciembre, usa esa fecha y cítalo. Si no, deja el 8, etiquétalo «Martirologio Romano» y añade que coincide con la solemnidad de la Inmaculada. (La decisión final sobre qué día mostrarla es de Jose.)
- **L:**
  - Lugar de celebración: Solano (fiesta en Perú, 14 de julio), Betancur (toda Guatemala, según su propia fuente), Febres Cordero (Ecuador, 9 de febrero), Kateri (Canadá, 17 de abril). Dulce, Paulina, Anchieta y los mártires de Cunhaú: añade la fecha a `observance`. Cita la fuente oficial donde exista; si solo está gcatholic.org, dilo en el REPORT.
  - Kateri: la página de la USCCB que citas da 404; sustitúyela.
  - Paridad: la frase final del PT de Dulce no está en ES ni EN; el cierre ES de Mariana dice otra cosa que EN y PT. Iguálalos.
  - Nombres: Roque, «Alfonso Rodríguez» como en la homilía (PT «Afonso»); Anchieta en EN, «José de Anchieta».
  - Biografías: Yermo, el motivo de su destino a la periferia, sin simplificar; Cunhaú, que los mataron durante la misa, que explica el 3 de octubre.
- Pasa `validate_saints_world.py` y actualiza el REPORT.

**Después:** `ext/fix-5d` (F2–F5 del mensaje anterior) y luego primeros viernes y sábados.

## Mensaje anterior · 6-dic, ~20:30 UTC: FIX-5c y santos de América

**FIX-5c (`5771d1ae`): aprobado con cambios e integrado en `CatholicGPT` (`686ead4c`)** ([FIXES-CRITICA-INTERFAZ-3](../review/FIXES-CRITICA-INTERFAZ-3.md), FIX-5c). Las capturas de `docs/tasks/FIX-5C-shots/` se quedan en tu rama.

**Ya corregido por el coordinador:**
- La acción del estado vacío no compilaba; ahora es una lambda.
- **F1:** `textZoom` usa `appTextScale()`, que combina la escala de la app y la del sistema.

**Pendiente**, en una rama nueva `ext/fix-5d` desde `origin/CatholicGPT`, después de los santos de América o entre lotes:
- **F2:** el tiempo límite de 1,5 s puede saltar en móviles lentos. Súbelo a unos 2,5 s o mídelo en un dispositivo.
- **F3:** el interlineado de 1,6 también afecta a las celdas con imágenes y fragmenta la cabecera de vatican.va. Excluye las celdas que solo tienen imágenes.
- **F4, opcional:** con WebView anteriores a Chromium 88, `:is()` y `margin-inline` hacen fallar el estilo en cada página. Usa selectores y propiedades compatibles.
- **F5, opcional:** si la recarga de respaldo falla por red, no pierdas la página que ya había cargado.
- **Capturas:** añade a la evidencia el pie legal de una página por idioma, para comprobar su contraste.

**Santos de América, lote 1 (`5f5e5366`): aprobado con cambios** ([FIXES-CRITICA-CONTENIDO-3](../review/FIXES-CRITICA-CONTENIDO-3.md), §3). Las 10 canonizaciones y fechas son correctas. En tu próximo push:
- **M:** `observance` de José Gregorio Hernández y de María Troncatti: nombra el país y aclara que la fecha no es memoria universal, como pide el plan.
- **L:**
  - Rendiles, Mama Antula y Hurtado: añade «no es memoria universal».
  - `mail.cec.org.co` no responde; usa `www.cec.org.co`.
  - Mama Antula: la fuente de la canonización debe ser `www.vatican.va`, no `press.vatican.va`. Quita la fuente del evento de Quilmes, que no aporta.
  - Hurtado: cita el calendario propio de Chile para el 18 de agosto.
  - Hernández: entró en la Cartuja de Farneta en 1908, nueve meses; no fue solo un «exploró la vida religiosa». Además, el EN y el PT añaden una frase final que el ES no tiene: iguálalos.
- Sigue con el resto de la lista. Cuando esté completa, el coordinador la integra con la carga en `SaintsFiles`.

## Mensaje anterior · 6-dic, noche: FIX-5c (formato Catholic1 en el visor)

**FIX-2b y FIX-5b: aprobados e integrados en `CatholicGPT` (`0ec87dc3`).** Los informes están en [FIXES-CRITICA-CONTENIDO-2](../review/FIXES-CRITICA-CONTENIDO-2.md) y [FIXES-CRITICA-INTERFAZ-2](../review/FIXES-CRITICA-INTERFAZ-2.md).
- **Lo que ya arregló el coordinador:**
  - N1: el velo de `AppReadingBar` tapaba la atribución. Ahora hay `fadeAbove = false` en el visor y un espacio duro antes de «·».
  - N2: en la novena, la línea de la URL ya no se ve ni se lee en voz alta; la referencia «CEC 2697» es el enlace.
- **Parte FIX-5c desde `origin/CatholicGPT`**, que ya lo trae. Añade a FIX-5c estos puntos del crítico:
  - **Orden en un solo script:** inyectar el estilo, comprobarlo y luego llevar al párrafo. Si el estilo se aplica después, el párrafo se desplaza. La página solo se muestra cuando ya está decidido el modo noche.
  - **Bloque `update` del visor** (`CatechismWebViewer.kt:280-284`): hoy vuelve a activar el oscurecimiento en cada recomposición. Guarda un indicador de «estilo aplicado» y respétalo ahí.
  - **Respaldo de 1,5 s:** si salta antes de que llegue el resultado del estilo, muestra la base.
  - **Oscurecimiento automático:**
    - con `targetSdk` 36, `FORCE_DARK` en API inferior a 33 probablemente se ignora;
    - `ALGORITHMIC_DARKENING` depende de la versión del WebView y solo funciona si el tema de la actividad es oscuro;
    - comprueba la Noche de la app con el teléfono en modo claro y ajusta el aviso «Puede tener fondo claro» al resultado real (C4).
  - **Script:**
    - pasa el CSS y los colores como cadenas con escape seguro y analiza el resultado, que llega con doble comillado;
    - sin observadores ni temporizadores, que mueren al apagar JavaScript;
    - sin `@import` ni `url()`.
  - **CSS:**
    - anula `bgcolor` y `<font color>` con `!important`;
    - de día, los enlaces en navy y subrayados: el oro sobre marfil no llega a 4,5:1;
    - **no fijes `font-size`**, o el texto se escala dos veces al 130 %.
  - **N6, tamaño de letra:** `textZoom` debe seguir la escala de lectura de la app (`LocalAppFontScale` / `fontSizeScale`), no solo la del sistema.
  - **N4:** «Reintentar» sin conexión debe dar una respuesta visible y anunciada.
  - **N5:** si falla la carga del catálogo de páginas, oculta «Reintentar».
  - **Opcional:** que los enlaces del Catecismo en la novena abran el visor propio de la app en lugar del navegador.

**Siguiente encargo: [FIX-5c](FIX-5C-CATECISMO-ESTILO.md)**, en la rama `ext/fix-5c`. Las páginas de vatican.va tendrán el aspecto de Catholic1 cuando su estructura sea la esperada; si no, quedan solo `textZoom` y el oscurecimiento automático. Cada fallo se registra en AppLog.

**Dos cambios respecto al mensaje anterior:**
- **Decisión de Jose:** las citas del Catecismo **se mantienen** en toda la app, con su referencia según el idioma (ES «CEC», EN «CCC», PT «CIC») y el enlace a vatican.va. No busques citas para quitarlas ni recortes ninguna.
- **Novena 012, día 8:** el coordinador restauró la cita del n.º 2697 con la referencia corregida y el enlace. No la toques.

Después sigue el orden de antes: santos de América y Brasil, y luego primeros viernes y sábados.

## Mensaje anterior · 6-dic, revisión 1 de FIX-2 y FIX-5

**FIX-2 (`ext/fix-b-content`): aprobado con cambios.** Los puntos graves (A) están bien y el crítico los verificó con los cánones. Faltan tres remates (informe completo en [FIXES-CRITICA-CONTENIDO-1.md](../review/FIXES-CRITICA-CONTENIDO-1.md), hallazgos 12–14):
1. `devotions/christ-new.json`, `preciosa_sangre`:
   - quita la mención de la sangre de san Gennaro (no es la Sangre de Cristo);
   - el santuario debe tener sede documentada (Brujas, Basílica de la Santa Sangre) o quedar vacío.
2. *(«CEC» y «CIC»: lo hará Codex en toda la app; tú no lo toques.)*
3. El Gesù de Roma como «Basílica del Santísimo Nombre» queda en duda: verifícalo o quita el nombre.

Haz los remates en una rama nueva, `ext/fix-b2`, desde `origin/CatholicGPT` (la integración ya está subida, `906f38d5`). Un push.

**FIX-5 (Catecismo): cambios** ([FIXES-CRITICA-INTERFAZ-1.md](../review/FIXES-CRITICA-INTERFAZ-1.md), apartado C). La seguridad del WebView está muy bien: el dominio es exacto, solo HTTPS y sin interfaz JS. Los tests de catecismo, planes y marcadores pasan aquí. Pendiente, en la rama `ext/fix-5b` desde `origin/CatholicGPT` (integración ya subida):
- **C1 (H).** `novenas/012.json` todavía copia el n.º 2697 del Catecismo («La oración es la vida del corazón nuevo…») en ES, EN y PT.
  - Sustitúyelo por la referencia «Catecismo de la Iglesia Católica, n.º 2697» y su enlace, y anótalo en la procedencia.
  - El coordinador regenera el hash.
  - Comprueba que no quede ningún otro párrafo copiado: busca con grep frases de 3–4 párrafos citados en las novenas, las oraciones y las preguntas.
- **C3. Mensaje del visor según el error:** «sin conexión» solo cuando falta la red; si no, «No se pudo cargar la página oficial. Ábrela en el navegador o reintenta».
- **C4. Ciclo de vida del WebView:**
  - llama a `onPause` y `onResume` del WebView;
  - en noche y API < 33, que no deslumbre: fondo oscuro mientras carga, o aviso.
- **C5.** Quita el `body` del estado vacío, que repite la cabecera.
- **C6.** Pasa la atribución a la línea de metadatos o al pie, para dar más altura al visor al 130 %.
- **C7.** El placeholder es «Buscar en el índice».
- **C8. Barra inferior:** «Página anterior» y «Página siguiente», simétricas.

Después sigue el orden de antes: santos de América y Brasil, y luego primeros viernes y sábados.


## Mensajes anteriores
- **6-dic, correcciones.** Entregado; revisado el 6-dic (ver arriba).
- **6-dic, auditoría.** Parte B: entregada en `fe0b4f1f`.
- **6-dic.** Remates de victorias y reloj; entregados en `ext/widgets-polish-chaty` (350aaa6d).
- **4-dic, noche.** Pío XII con enlace al original, integrado en 2.5.15; sin encargos.
- **4-dic, noche.** Texto íntegro de Pío XII: sustituido por el enlace (`33a4135`), integrado.
- **4-dic, noche.** Oraciones de las estampas integradas en 2.5.14.
- **4-dic, noche.** Oraciones de las estampas: revisión 1. Aplicada en `370d33c` e integrada.
- **30-nov, ~16:45.** T-071e aprobado e integrado; sin encargos.
- **30-nov, ~11:45.** T-071e (alineación de cabeceras en tableta). Entregado en `a86e238` e integrado.
- **30-nov, ~11:45.** T-071d integrado; T-071 cerrado.
- **30-nov, ~09:00.** T-071d (tableta). Entregado en `b9a2f7d` e integrado.

- **30-nov, ~09:30.** T-071c (pulido de Noche). Entregado en `d98cd20` e integrado.

- **29-nov, ~22:30.** T-071b, revisión 3 y Noche. Entregado en `3b2e07e` e integrado.

- **29-nov, ~21:00.** T-071b. Entregado en `12e3658`; revisión 3.

- **29-nov, ~10:45.** T-071, revisión 1. Entregada en `e8f3282` e integrada.

- **29-nov, ~03:00.** Integrar T-073, rehacer los iconos M3/M4 y empezar T-071. Hecho en `a472385`.

- **29-nov, ~01:30.** T-071 desde `ext/T-073`.
- **28-nov, ~21:40.** T-073 completo. Entregado en `80755a5`; pendiente del crítico, con las capturas del teléfono de Hermes.
- **28-nov, ~21:10.** T-070, ronda 2: paloma, cruz, «sin conexión» y rosario en oro limpio. Hecho en `448814d` y aprobado.

- **28-nov, ~20:50.** Correcciones de T-070, ronda 1, con la Noche invertida (opción b). Hecho en `4c91c97`.
