# Crítica de contenido: entregas FIX-1 a FIX-4 y santos del mundo

Rama revisada: `integ/fixes`, comparada con `origin/CatholicGPT`. Para comprobar los textos litúrgicos descargué el Compendio del Catecismo en ES y PT de vatican.va, la biografía vaticana de Bakhita y el tríptico de La Santa Faz.

## Veredictos

| Entrega | Veredicto |
|---|---|
| 1a · Codex, FIX-1 (Aguinaldos, oraciones, avisos) | APROBADO CON CAMBIOS |
| 1b · Hermes, Atocha EN/PT (`215.json`) | **CAMBIOS** |
| 2 · Chaty, FIX-2 | APROBADO CON CAMBIOS |
| 3 · Hermes, FIX-3 | APROBADO CON CAMBIOS |
| 4 · Codex, santos de Asia, África y Oceanía | APROBADO CON CAMBIOS |
| 5 · Codex, FIX-4 §5 y §6 | APROBADO CON CAMBIOS |

## Hallazgos

### Entrega 1b · Niño de Atocha

1. **H.** El PT de `novenas/215.json` no se puede publicar. Revisé el día 5 párrafo a párrafo; los 9 días son idénticos.
   - Palabras en español: «tuviste», «falabas», «Jardín», «cediendo», «juicio», «cristianos», «ALABANZAS», «Santísima».
   - Palabras que no existen: «Enodado Menino», «Obtendoremos», «Touhapoderoso», «consolas», «auxília».
   - Errores de sentido:
     - «Sugere-lhe que me dá luz» en lugar de «Suplica-lhe que me dê».
     - «rendição» en lugar de «resignação».
     - «AS NOVENAS AVE-MARIAS» en lugar de «NOVE».
     - «Com pena, Senhora» en lugar de «Compadece-te».
     - «lançado» por «clavado»; debe ser «pregado».
     - «Às ignorantes eles logo alumbrais».
     - «para te louvando».
     - «aquela leite».
   - Además mezcla tú y vós.
   - **Corrección:** retraducir el PT completo con revisión nativa.
2. **H.** El EN de `215.json` tiene errores de sentido:
   - «Con grillos estás» se tradujo como «You are among the dogs» (y en PT «Com cães»). «Grillos» son los grilletes, en una advocación de presos. Debe ser «In shackles you are» / «Com grilhões estás».
   - «PRAYER TO HER HOLY MOTHER» debe ser «HIS».
   - «Alcanza de tu Santísimo Hijo» se tradujo «Please Your Most Holy Son»; debe ser «Obtain from».
   - «Suplícale» se tradujo «Implore her»; debe ser «Implore Him».
   - «Sagrario» se tradujo «Ark»; debe ser «Tabernacle».
   - «apolillada» se tradujo «disheveled»; debe ser «moth-eaten».
   - «A Jesús, Pastor divino» quedó como «A divine Jesus».
   - «ALABANZAS» quedó como «CELEBRATIONS»; debe ser «PRAISES».
   - «Jaculatoria» quedó sin traducir.
   - «Trono delicadísimo de la Majestad increada» quedó como «throne of the most delicate Majesty beyond measure».
   - «con lo que sabes necesito» quedó como «because I know what I need».
   - «como que Tú eres el Autor de miestra vida» quedó como «as if… my life»; debe ser «since… our life».
3. **M.** La lista de erratas del ES en el REPORT está mal:
   - «Adórente los Ángeles» es correcto (subjuntivo con pronombre), no una errata.
   - «Extremaunción» es la grafía correcta.
   - «miestra» corresponde a «nuestra», no a «mi».
   - Faltan erratas reales: «Celebtre» (ALABANZAS) y «Avemarias» sin tilde.
4. **M.** Falta declarar la traducción.
   - `provenance/p4.json` (`novena-al-santo-nino-de-atocha`) no la declara.
   - En `index.json`, el título, el patrón y la descripción de 215 y de 222 siguen en español en EN y PT.
   - La descripción de 215 («oirá benigno nuestra súplica en el instante») suena a garantía.
   - **Corrección:** añadir la nota de traducción, traducir el índice y matizar la promesa como tradición.

### Entrega 1a · Codex, FIX-1

5. **M.** La Salve sigue sin coincidir con la fuente que cita el REPORT (`PrayerAndNovenaData.kt:576`).
   - Dice «Salve, Reina del cielo, Madre de misericordia… fruto de tu vientre».
   - El Compendio ES dice «Dios te salve, Reina y Madre de misericordia… Dios te salve… fruto bendito de tu vientre».
   - **Corrección:** usar el texto del Compendio.
6. **M.** Ángel de Dios en ES no coincide con la fuente que ahora cita (`details-a.json:421`, Compendio, apéndice A).
   - La app dice «a quien la piedad divina me ha confiado… rígeme».
   - El Compendio dice «pues la bondad divina me ha encomendado a ti… defiéndeme y gobiérname».
   - **Corrección:** adoptar el texto del Compendio o volver a citar «devocionarios tradicionales».
   - El PT sí coincide literalmente con el Compendio PT. Correcto.
7. **M.** En `provenance/p1.json:130`, el campo `approval` de Divina Misericordia empieza «Una concesión distinta…» sin referente.
   - Se borraron la canonización y la frase «revelación privada: no obliga a creer (CEC 67)».
   - En `promise.conditions` se quitó «Dios no queda obligado por una fórmula».
   - **Corrección:** reponer ambas frases y suprimir la fuente del decreto, que aparece dos veces.
8. **L.** Regina Caeli ES (`PrayerAndNovenaData.kt:567`): la colecta dice «concédenos, por lo tanto…».
   - El Compendio dice «has llenado el mundo de alegría, concédenos, por intercesión de su Madre, la Virgen María, llegar a alcanzar los gozos eternos».
9. **L.** Credo Niceno EN: está bien declarado como traducción propia, pero dice «begotten rather than made». Debe ser «begotten, not made» (*genitum, non factum*).
   - El PT sigue en plural («Cremos»), con «da mesma natureza» y «padecendo e morrendo».
   - **Corrección:** en PT, «Creio… consubstancial ao Pai… padeceu e foi sepultado».
10. **L.** Teresita (`chaplets/teresita-24-glorias.json`):
    - El tríptico manda «Récese 24 veces Gloria… intercalando una de las invocaciones» (24 invocaciones con «Ruega por nosotros»). Las notas las llaman «letanía complementaria» y las omiten. Hay que nombrarlas como parte del formulario o incluirlas.
    - El campo `translation` (línea 77) atribuye a «Hermes» un texto EN/PT que ahora es de Codex.
    - El ES conserva el voseo del original («acordate, derramá»). Es fiel, pero conviene anotarlo.
11. **L.** Aguinaldos `222.json`: sobre la edición de 1843 y el artículo de Rueda Peñaloza de 2026 (`p4.json`), tengo duda; no lo verifiqué.
    - Con los días 1, 5 y 9 en ES, EN y PT cotejados, la traducción es fiel y natural.
    - El encabezado «Gozos» queda sin traducir en EN.

### Entrega 2 · Chaty, FIX-2

Los puntos de severidad A están bien, verificados con los cánones:
- B-CON01 y B-CON04 (c. 1252);
- los cargos B-ORD01–04, 08–10 y 17 (cc. 403–406, 477, 566 §2, 910 §2, 1031 §2; motu proprio de 2023 sobre los cc. 295–296);
- B-SAN01, B-VID01 y B-C01.

Bakhita coincide con *Spe salvi* 3 y la biografía vaticana confirma el 9-I-1890 y Schio.

12. **M.** `devotions/christ-new.json`, `preciosa_sangre`, que FIX-2 tocó:
    - `miracles` cita «el período de la reliquia de la Sangre de san Gennaro», que no es la Sangre de Cristo.
    - El santuario «Basílica… (Nápoles)» es dudoso.
    - **Corrección:** eliminar la mención de san Gennaro y poner una sede documentada (Brujas) o dejar el campo vacío.
13. **L.** `DoctrineAndSpiritualData.kt:191` en ES dice «CIC 2351»; en español CIC es el Código, así que debe ser «CEC 2351». La misma ambigüedad está en `guide.json`, `basis: "CIC 1456"`.
14. **L.** Que el Gesù de Roma sea «Basílica del Santísimo Nombre» es una duda; es preexistente.

### Entrega 3 · Hermes, FIX-3

15. **M.** `provenance/new-c.json:303`: el `origin` sigue diciendo «Fuente: CEPAR… PDF de dos páginas… transcripción fiel conservando erratas».
    - El único enlace es ahora un espejo de *Quem Reza Salva* (2022), cotejado solo «en los tramos clave».
    - **Corrección:** cotejar los 9 días completos y declarar en `origin` que el texto se contrasta con esa copia.
    - El cambio del reloj y el de Vedruna están bien.

### Entrega 4 · santos de Asia, África y Oceanía

Verifiqué año, papa y fecha en los 25 santos. Todos coinciden, entre ellos Calungsod, Alfonsa, MacKillop, To Rot, Maloyan, De Jacobis, Comboni, Foucauld, Britto, Allamano, Ezequiel Moreno y los mártires de Damasco. No repiten santos de `saints-q*.json`, no hay citas inventadas y el tono es sobrio.

16. **L.** En el JSON (línea 82), la tercera fuente de Alfonsa enlaza a la página de causesanti de Chavara.
17. **L.** En `w_pedro_to_rot`, la biografía dice «murió en prisión»; debe decir que lo mataron (inyección letal), coherente con «mártir».
18. **L.** `w_jose_allamano`, campo `country`: «Kenia, donde abrió su primera misión» insinúa que fue él. Debe ser «adonde envió…». Villeneuve y Allamano están en `region: africa` sin haber pisado África; es una decisión editorial que conviene confirmar.
19. **Duda.** La fecha de Gabón para Villeneuve («al año siguiente», ¿1848 o 1849?) y la del 26 o 25 de agosto para Baouardy en el calendario carmelita.

### Entrega 5 · FIX-4 §5 y §6

Comprobé las intenciones de la novena (Diario 1210–1228), la Coronilla (Diario 476), la Hora de la Misericordia (Diario 1320 y 1572) y el decreto de 2002. Coinciden con las fuentes.

20. **M.** En `MercyPracticeGuide.kt:61-63`, la promesa del Diario 796 («En esta novena concederé…») se refiere a la novena de coronillas que empieza el Viernes Santo, no a la de intenciones (Diario 1209). Aquí se presenta como promesa de la novena de intenciones.
    - **Corrección:** «Sobre la novena de coronillas antes de la Fiesta, Jesús dice…», o moverla al bloque de la Coronilla.
21. **L.** La guía dice «iglesia u oratorio» y FIX-1 (`p1.json`) dice «iglesia o capilla». Hay que unificar. Falta mencionar las formas que el decreto prevé para quien no puede acudir.
22. **L.** `FridayPenance.kt:23-25` dice «Ayuno de los 18 a los 59 años», que es ambiguo según el c. 1252.
    - **Corrección:** «desde los 18 años cumplidos hasta cumplir 59». Conviene añadir que la salud o la necesidad dispensan.
    - La lógica es correcta: una solemnidad en viernes queda exenta también en Cuaresma, y Ceniza y Viernes Santo se marcan como ayuno.

**Antes de integrar** hay que corregir los puntos 1 y 2 (el Atocha EN/PT) y los de severidad M 5, 6, 7, 12, 15 y 20.