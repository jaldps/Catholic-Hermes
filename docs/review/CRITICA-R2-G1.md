# Crítica independiente G1 — novenas 096, 122, 127, 132, 210 + candidatos 215 y 143

Rama revisada: `origin/ext/novena-restoration-r2` frente a `origin/CatholicGPT` (solo lectura). Evidencia en scratchpad `w/` y `w/src/`.

## 0. Método y límites

- Fuentes descargadas con curl y comparadas por diff de palabras o a mano, no solo con resúmenes:
  - EWTN ES y EN (096).
  - Basílica de Cebú (122).
  - piergiorgio.com.br `?p=167` y `?page_id=520` (127).
  - paroquiasaosebastiao.org.br (132).
  - Cartaya: PDF de la Universidad de Sevilla, 20 páginas, OCR ruidoso (132).
  - Vilariño 1923: texto djvu de archive.org, pp. 349-354 y 11-12 (210).
  - Facsímil COLSAN de Atocha: PDF de imagen sin OCR; leí las imágenes de las pp. 5-6 y 15-17 (215).
  - Raccolta 1910, PDF p. 158 (143).
- Sin acceso: `frassatiusa.org` (403) y los PDF de ecatholic de Deeter. No se cotejó la edición de Deeter, que P1-B proponía para 127. Tampoco verifiqué las citas a Il Giovane Provveduto 1951 ni a Intercede de las notas de 096; las doy por no comprobadas.
- Colación palabra por palabra:
  - 127 PT: los 9 días contra la fuente. Similitud 0,94-0,96; las diferencias son solo ortografía, puntuación y erratas declaradas.
  - 127 ES/EN: D1, D4, D7, D8.
  - 132 PT: D1, D2, D3 y D9 contra el OCR de Cartaya; el resto de días solo en estructura.
  - 210 PT: D1, D2, D3, D7 y D8 contra Vilariño.
  - 096: D1 completo en ES y EN.
  - 122: D1 en EN, ES y PT.
  - 215: las 132 cadenas del JSON frente a los .md (0 divergencias); imágenes D1 y D5 frente a la transcripción.
  - 143: contra Raccolta 394 I.
- Integridad (`novena-body-hashes.json`): sha256 de los bytes de 096, 122, 127, 132 y 210 en la rama igual al registrado, los cinco. `id`, `dayNumber` 1-9 y claves de nivel superior sin cambios frente a la base. Los sha256 de los .md y del JSON de 215 coinciden con los declarados (3c8889e7…, 1900aef3…, fd0264d5…, 1567e71c…). El PDF de Atocha coincide (f973d316…).
- Ninguna nota de estas novenas afirma «Derechos: titular» ni aprobación eclesiástica. Las menciones a derechos son prudentes: «el sitio declara derechos reservados» en 122 se verifica con el pie «© 2026 … All Rights Reserved»; la licencia de piergiorgio.com.br se verifica en «Reprodução dos textos. Pedimos que ao ser utilizado nosso material seja informada a fonte».

## 1. Veredictos

| ID / idioma | Veredicto |
|---|---|
| 096 ES | **CAMBIOS** (regresión grave, H1) |
| 096 EN / PT | APROBADO CON CAMBIOS |
| 122 ES / EN / PT | **CAMBIOS** (no hay restauración; solo notas) |
| 127 PT | APROBADO CON CAMBIOS |
| 127 EN / ES | APROBADO CON CAMBIOS |
| 132 PT | **CAMBIOS** (cambio de familia sin decisión; mal rotulado) |
| 132 ES / EN | APROBADO CON CAMBIOS |
| 210 PT | **CAMBIOS** (cambio de familia sin ratificar; notas defectuosas) |
| 210 ES | APROBADO CON CAMBIOS |
| 210 EN | APROBADO (sin cambios de cuerpo) |
| 215 candidato (ES/EN/PT) | APROBADO CON CAMBIOS (solo documental) |
| 143 candidato (ES/EN/PT) | APROBADO CON CAMBIOS |

## 2. Hallazgos

### Alta (H)

**H1. 096 ES: la rama sustituyó texto salesiano real, atestiguado por EWTN, por una traducción propia de una oración breve inglesa. Es una regresión.**
- Base ES D1 (`origin/CatholicGPT`): Oración inicial («Te damos gracias, Señor, por Juan Bosco…»), «Oración para obtener una gracia», «Oración a Don Bosco» y la rúbrica «Se reza un Padrenuestro, Avemaría, Dios te Salve y Gloria». Todo coincide con EWTN ES (`/es/oracion/novena-a-san-juan-bosco`, Día 1). Solo faltaba la «Oración para el primer día» y los otros ocho particulares.
- Rama ES D1: ese cuerpo desapareció. Ahora es «San Juan Bosco, padre y maestro de la juventud, en mi necesidad de ayuda especial acudo a ti…», traducción propia de https://www.ewtn.com/catholicism/devotions/novena-in-honor-of-st-john-bosco-289. Esa página EN es una sola oración breve («Father and Teacher of the Young… (Recite the Our Father, Hail Mary, and Glory Be)»), no una novena de nueve días.
- Consecuencias:
  - Se pierde el texto histórico ES publicado que P1-B pedía restaurar con los nueve particulares.
  - La nota afirma que EWTN «confirma» la plegaria, pero la EWTN ES que sí es novena tiene otra forma.
  - Se sustituye una fuente atestiguada en español por una traducción.
  - Viola la regla de fidelidad, §2, aunque se declare.
- Fix: revertir 096 ES al cuerpo de la base y **insertar** entre «Oración inicial» y «Oración para obtener una gracia» los nueve particulares de EWTN ES, verbatim. Primeras líneas de cada día:
  - D1 «¡Oh Don Bosco Santo! Por el amor ardiente que tuviste a Jesús Sacramentado…»
  - D2 «…Por el amor ternísimo que tuviste a María Auxiliadora…»
  - D3 «…Por el amor filial que tuviste a la Santa Iglesia…»
  - D4 «…Por el amor grande con que amaste a la Juventud…»
  - D5 «…Tú que a fin de continuar y extender siempre más tu santo apostolado…»
  - D6 «…Tú que a fin de obtener en el mundo más abundantes frutos de fe práctica…»
  - D7 «…Tú que amaste con amor inefable a todas las almas…»
  - D8 «…Tú que amaste con un amor de predilección la bella virtud de la pureza…»
  - D9 «…Tú que fuiste siempre tan compasivo hacia las humanas desventuras…»
- Rúbrica: conservar el «Dios te Salve» de la fuente sin inventar. Si EWTN ES dice «Salve» en D1, comprobar el término en el HTML antes de pegar.
- Dejar la forma breve como candidata (`096-short-alternative.json`), no como activo.

**H2. 132 PT: la rama reemplazó el cuerpo PT por otra novena distinta (Cartaya, siglo XVIII, traducida del español por el agente) sin decisión del coordinador y con rótulo engañoso.**
- Evidencia:
  - Base PT D1 coincide palabra por palabra con Afonso Cláudio, la fuente asignada: «No tempo em que viveu Sebastião… Oração do dia: Ó glorioso mártir, são Sebastião, que, para vos conservar fiel à fé de vosso batismo…» y «Oração final: …exemplo vivo de fé, de caridade, de fortaleza…» (https://www.paroquiasaosebastiao.org.br/site/novena-de-sao-sebastiao/).
  - Rama PT D1: «Ato de contrição para todos os dias… Deus onipotente e meu Senhor Jesus Cristo, que fostes enviado do céu…», con cinco Pai-Nosso y cinco Ave-Maria y la «Oração particular» tipo «Bem-aventurado mártir e glorioso defensor da fé…». Es traducción de Cartaya, PDF idus.us.es, f. 3-6.
- La propia documentación (REPORT, «Actualización de estado») dice «Decisión sobre cambio de familia… pendiente». Pero el activo ya se cambió y el hash ya se actualizó.
- La nota D1 PT abre con «Edição histórica portuguesa», que es falso. Es un impreso sevillano en español, traducido por el agente; la frase «tradução própria» aparece después y matiza. Debe abrir diciendo «Tradução própria para o português de um impreso espanhol».
- Efecto de producto: la misma novena 132 reza cosas distintas según el idioma. PT = Cartaya con nueve particulares; ES/EN = forma breve («Glorioso Sebastián… una multitud de flechas no pudo acabar contigo»). El usuario que cambia de idioma ve otra devoción.
- Se pierde además la familia brasileña que P1-B marcaba como candidata de restauración, con lecturas bíblicas y nueve temas.
- Fix, a elegir por el coordinador y documentado:
  - (a) Restaurar PT a la base y completar con Afonso Cláudio: título, lectura, reflexión y oración de cada día, más el común final.
  - (b) Mantener Cartaya solo como `132-cartaya-pt-alternative.json` (ya existe en candidatos).
  - Si se mantiene en el activo, reescribir la nota (rótulo) y alinear ES/EN o declarar la divergencia visible al lector.

**H3. 210 PT: igual que H2, se descartó la serie meditativa PT por otra familia (Vilariño 1923) sin ratificar.**
- Base PT D1: «Lembrai-vos, ó dulcíssimo Jesus… Pondera, alma minha, como o Coração de Jesus foi o templo mais sagrado…», familia CNP/Oremus que P1-B proponía completar con las nueve meditaciones.
- Rama PT D1: «Pelo sinal da santa Cruz… Ato de contrição… Oração particular do dia: Ó Coração sacratíssimo e melífluo de Jesus…», traducción de Vilariño pp. 349-354.
- Fidelidad de la traducción: sólida. D1, D2, D3, D7 y D8 reproducen Vilariño (D1-D8: contrición pp. 11-12, oración al Eterno Padre, oración final, antífona y oración en castellano p. 351). La expansión de D3 está declarada en la nota D3.
- El problema es de gobernanza, no de calidad textual:
  - La propia nota de la rama dice «distinta da série de meditações anteriormente disponível».
  - REPORT dice «pendiente de aprobación de familia».
  - Aun así se retiró del activo el único material PT existente.
- La nota PT D1 también empieza con «Edição histórica portuguesa», engañoso: es traducción propia de un impreso español.
- Fix: igual que H2. Decidir familia; si se queda Vilariño, corregir el rótulo y aclarar que ES (adaptación local) y PT (traducción de Vilariño) no son el mismo texto (ver M4).

**H4. 122 ES/EN/PT: no hay restauración; el cuerpo es byte a byte el de la base. Solo se añadieron notas y enlaces.**
- Los tres cuerpos D1 son idénticos a la base (`prayer` de los tres idiomas = base) y los nueve días son iguales entre sí (1 valor distinto por idioma).
- Faltan, aunque el texto completo estaba disponible en https://santoninodecebubasilica.org/pray/9-days-novena-to-st-pedro-calungsod/:
  - «Prayer to San Pedro Calungsod» con «young migrant» y la continuación «and intercede for us before the throne of Mercy and Grace… AMEN».
  - Los nueve «Petition» del día: «Knowing the Faith», «Living the Faith», «Proclaiming the Faith», «Being Poor in Spirit», «Promoting Faith», «Praying Always», «Being a True Friend», «Leaving Sin Behind», «Dying for the Faith».
  - La oración final «CLOSING PRAYER: Almighty and ever-living God…».
- La nota D2-D9 («The local text is abridged. See day 2…») remite al lector a un enlace externo en lugar de restaurar el texto. Es transparente pero no es restauración; la regla del propietario pide el cuerpo histórico.
- Fix: restaurar EN con los nueve particulares, la inicial completa y el cierre, tomados del sitio, citando fuente al final del día 1. Marcar ES/PT como traducciones propias del EN.

### Media (M)

**M1. 122: títulos y temas no coinciden con la fuente, sin aviso específico.**
- Los nueve temas EN/ES/PT son inventados o reformulados. Ejemplos:
  - D3 «Sharing the faith» (fuente «Proclaiming»).
  - D5 «Peace» (fuente «Promoting Faith»).
  - D8 «Conversion» (fuente «Leaving Sin Behind»).
  - D9 «Faithfulness until death» (fuente «Dying for the Faith»).
- La nota D1 dice que los encabezados son «propios» (bien), pero P1-B pedía no corregir D5 por conjetura. Aquí se sustituyó el título por otro propio.
- Fix: usar los títulos de la fuente en el tema, o mantener los propios solo como guía fuera del cuerpo.

**M2. 122 ES/PT: el cuerpo es traducción, pero la nota no lo declara como traducción propia.**
- La nota D1 solo dice «forma abreviada importada de CatholicNovenaApp.com». No dice quién tradujo ES/PT ni que no es edición autorizada.
- Fix: añadir «ES/PT: traducción propia del texto inglés».

**M3. 096 EN/PT: cuerpo con elementos que la fuente no trae, y notas defectuosas.**
- Fuente EWTN EN: una oración, sin «Amen» inicial ni «Saint John Bosco, pray for us!», y rúbrica «(Recite the Our Father, Hail Mary, and Glory Be)».
- El cuerpo EN/PT incluye signo de la cruz inicial y final y «Saint John Bosco, pray for us!». Estaban en la base, no son novedad de la rama, pero no se declaran como adición de la app.
- La rama expandió «Our Father / Hail Mary / Glory Be» a texto completo en EN y PT, y declaró la expansión en EN/PT. En ES dejó la rúbrica sin desarrollar («Padre nuestro. Dios te salve, María. Gloria al Padre.»), así que ES y EN/PT difieren en el tratamiento y la nota ES no dice nada.
- Notas D2-D9: en EN/PT repiten un párrafo interno («All nine English bodies match the short Intercede form…») que es jerga de auditoría, no nota pastoral. En ES las notas D2-D9 están vacías. Inconsistente entre idiomas.
- Fix:
  - Unificar el desarrollo de las tres oraciones entre idiomas, o no desarrollar en ninguno.
  - Reducir las notas D2-D9 a una línea o dejarlas vacías.
  - Eliminar «Intercede» (término sin explicar) del texto visible.

**M4. 210 ES vs PT: dos textos distintos bajo el mismo rótulo de «familia Vilariño».**
- ES D1 (adaptación local): contrición moderna («también me pesa porque podéis castigarme con las penas del infierno»), «corregir y desterrar la sequedad» y «a vuestros siervos, mis amigos».
- Vilariño (djvu, pp. 349-350, 11-12): «deseáis corregir la sequedad» sin «desterrar», «a vuestros siervos N. N.» y contrición distinta. La PT sí sigue Vilariño («Ato de contrição… confio que… mos perdoareis», «N. N.»).
- La nota ES lo declara («No… se identifica esta adaptación con el impreso literal»), pero la nota PT afirma que «A forma em espanhol pertence a esta família», lo que sobrevalora la coincidencia.
- Fix: matizar la nota PT («o espanhol é uma adaptação próxima, não literal») o alinear ES a Vilariño.

**M5. 210 PT: notas diarias repetitivas e incorrectas.**
- D1 repite dos veces la frase CIC 478 («adoração… dirige-se à pessoa divina do Verbo encarnado» y «O Coração de Jesus é adorado na pessoa divina do Filho encarnado»). Cierra con «Nenhum resultado temporal é garantido», que duplica «sem garantia de um resultado determinado».
- D2-D9 empiezan con «A expressão histórica “entre todas as criaturas”…», que solo viene al caso del párrafo de D1 («entre todas las criaturas» está en la oración final común). Es boilerplate pegado cada día y desvía de la nota propia del día.
- D3 y D7 sí aportan nota específica (reticencias, «palabras atribuidas al Padre eterno»), pero al final llevan el mismo boilerplate.
- Fix: nota D1 completa una vez; D2-D9 solo lo propio del día; la advertencia común una vez.

**M6. 132 PT: omisión no declarada de la Antífona y Oremus del impreso.**
- Cartaya p. 14 cierra la novena con «ANTIFONA: Beatus es, et bené tibi erit, Egregie Martir Sebastiane…» y «OREMUS: Deus, qui mentis Beatissimi…».
- Ningún día PT (D1-D9) los incluye (comprobado: sin «Antífona» ni «Oremos»). La nota D1 no declara la omisión.
- Fix: añadir ambas piezas como cierre del día 9 (o del día, según rúbrica) con traducción declarada, o declarar la omisión y el motivo.

**M7. 127 EN/ES: lecturas bíblicas traducidas del PT, no de una Biblia aprobada, y con salto de registro.**
- D1 EN: «Blessed are the poor in spirit, for the kingdom of heaven is made up of them» (calco del PT «é deles que é feito o reino dos céus»). D7 EN usa «they shall be called children of God», fórmula bíblica corriente.
- Dentro de la misma novena la cita evangélica EN/ES alterna calco y versión corriente, y D1 se aparta del texto bíblico.
- Fix: declarar en la nota que las citas evangélicas son traducción de la versión brasileña, no de una edición bíblica, o sustituirlas por una traducción bíblica identificada. Para D1 usar «for theirs is the kingdom of heaven» o declarar el calco.

**M8. 127: tres modificaciones del cuerpo respecto de la fuente.**
- Inserción de «(Mt 5,3)» a «(Mt 5,11-12)» dentro del texto de «Jesús dijo…». La fuente no trae referencias y el campo `scripture` ya las tiene. La nota no lo menciona.
- Se retira la rúbrica Padre nuestro / Ave María / Gloria y la señal de la cruz que la base tenía. Es coherente con la fuente, que no los prescribe (la nota lo dice).
- Correcciones PT declaradas pero que son decisiones editoriales: D2 «culminada→cumulada» y «necessário→necessária», D8 «perseveram→perseverar» (única de las tres que la nota D2 no menciona; solo declara «é necessária»).
- Fix: sacar las referencias del cuerpo o declararlas como adición editorial; listar en la nota todas las correcciones («culminada», «perseveram»).

### Baja (L)

**L1. 127 PT, mezcla de tratamiento heredada de la fuente.** «ensina-me… Conduzi-me… Doa-me», «sua intercessão… te peço». Es fiel a la fuente. Valorar una nota de una línea («tratamiento tal como en el testigo»).

**L2. 127 ES: «Pier Giorgio responde: …».** El tono es fiel al PT. Nada que corregir.

**L3. 132 PT: repetición diaria de contrición y oración común.** El impreso las pone una sola vez, «para todos los días». La repetición diaria es decisión de lector y no está declarada. La nota D1 dice que desarrolló «as cinco orações de cada espécie», pero no que repita el bloque cada día.

**L4. 132 PT D3: laguna del OCR.** «semeando com lágrimas em uns a fé e em outros a constância» sale de un tramo ilegible del OCR («sembrando cor*-la- … otros ht Constancia»). No pude confirmarlo sin las imágenes. REPORT dice que hubo cotejo visual de pp. 3-13, y lo creo, pero la nota debería indicar que el pasaje se leyó del facsímil.

**L5. 210 PT D8: pérdida de «mutuamente».** Vilariño: «a quienes deseáis abrasados mutuamente en vuestro amor». PT: «que desejais ver, por sua vez, abrasados em vosso amor». «Por sua vez» no equivale a «mutuamente / uns aos outros». Fix: «abrasados uns nos outros em vosso amor» o «mutuamente».

**L6. 210 PT D7: falta «vos».** «e a que peço nesta novena» frente a «e a que vos peço» de los demás días. La OCR de la fuente («la qí pido») permite «os pido». Fix: «e a que vos peço».

**L7. 143: notas con frases duplicadas y referencia a código.**
- La nota ES repite «Oramos por la unidad…» y «No se ofrecen antiguas indulgencias…» dos veces; EN/PT igual.
- Nombra `RosaryScreen.kt`, nombre de archivo interno, en texto visible al usuario.
- Fix: depurar duplicados y quitar la referencia a código.

**L8. 096: notas ES vacías en D2-D9 y asimétricas con EN/PT** (ver M3).

## 3. Candidatos no activos

**215 (Vanegas Arroyo), `215-vanegas-fragments.json` + MD de transcripción y de traducción EN/PT: APROBADO CON CAMBIOS (documental).**
- Los 132 triples ES/EN/PT del JSON son idénticos a los .md (0 divergencias), y los hashes de documentos coinciden con los declarados.
- Imágenes del facsímil frente a la transcripción:
  - D1: «María Esparza… cayó en la cárcel por primera vez, el mes de febrero de 1822» y la oración «Preciosísimo Niño de Atocha, Arca fundamental del Celeste imperio…».
  - D5: «Angélico Niño de Atocha… emprendiéndola del Pozo de Sichem á Necmas».
  - Coinciden. La transcripción conserva las anomalías (María Esparza / Maximiana).
- Traducciones D5 EN/PT fieles; la jaculatoria rimada se traduce por sentido, declarado en el método.
- Pendientes que ya reconoce el propio expediente:
  - Orden ritual: la secuencia propuesta se declara «sujeta a ratificación».
  - Gloria D4-D9 inferido, con la oración de D5 diciendo explícitamente «con Gloria Patri».
  - Petición D7-D9 inferida.
  - Es una propuesta de lector; no debe pasar a activo sin decisión del coordinador y revisión de la terminología histórica (por ejemplo «Padre» dirigido al Niño, que las advertencias ya señalan).
- Cambio menor: la decisión «Gloria D4-D9 no es prescripción numérica» debería reflejar que D5 la escribe expresamente en la oración (p. 15-16).

**143 (Raccolta 1910, n. 394 I, PDF p. 158): APROBADO CON CAMBIOS.**
- EN fiel al impreso: «With confident hearts we fly to thee, blessed Bridgett… Through CHRIST our LORD. Amen.» y las tres invocaciones. Normalizaciones declaradas: «suffering s», mayúsculas de JESUS, Pater/Ave/Gloria desarrollados.
- La repetición nueve veces del mismo texto es construcción de la app, no de la fuente. La nota lo dice («la fuente no lo prescribe como novena»). Bien.
- ES y PT, traducciones propias desde el inglés, declaradas. Revisar frases duplicadas y la referencia a código (L7).
- Ninguna reserva de derechos, texto de 1910.

## 4. Lo que está bien

- Las notas quedan separadas del cuerpo, en `editorialNote`, en las cinco novenas.
- Las traducciones se declaran propias en 127, 132 PT y 210 PT.
- 127 PT sigue la fuente brasileña casi literal. Los cambios son ortografía y erratas declaradas, y «Beato→São» en las invocaciones, declarado en la nota.
- No se afirma aprobación eclesiástica ni titularidad no verificada. La cautela sobre derechos es la correcta.
- 210 PT es traducción cuidada del texto de Vilariño; no hay hallazgo de fidelidad grave dentro del propio texto.
- Los hashes están actualizados y coinciden en los cinco archivos.
- El expediente de 215 es el más riguroso del lote.

## 5. Resumen de acciones

1. 096 ES: revertir a la base e insertar los nueve particulares EWTN ES (H1).
2. 132 PT y 210 PT: decisión del coordinador sobre cambio de familia. Mientras tanto, restaurar la base o rotular con honestidad y alinear idiomas (H2, H3).
3. 122: restaurar EN completo desde la Basílica y ES/PT como traducción declarada (H4, M1, M2).
4. Depurar las notas repetidas: 210 PT, 096 EN/PT, 143 (M3, M5, L7).
5. 132 PT: añadir o declarar la omisión de la Antífona y el Oremus (M6).
6. 127: declarar las citas bíblicas, las referencias insertadas y las correcciones (M7, M8).
