# Auditoría de oraciones · fase 1

Revisión palabra por palabra de las 98 oraciones del catálogo (68 en `PrayerAndNovenaData.kt` y 30 en `assets/prayers/extra.json`), con sus fichas y textos de reemplazo.

## Criterio

- **Español e inglés:** texto del *Compendio del Catecismo de la Iglesia Católica*, apéndice A (Libreria Editrice Vaticana, 2005), cuando la oración está allí.
- **Portugués:** palabras del Compendio en portugués, con ortografía de Brasil (norma de la app), o la forma tradicional usada en Brasil.
- **Sin texto oficial:** traducción literal del original latino o la forma tradicional más difundida, indicada como tal en la ficha.
- **No se copiaron** traducciones litúrgicas modernas con derechos (ICEL, misales y Liturgia de las Horas de las conferencias episcopales).
- No se inventó ninguna oración ni se atribuyó a nadie sin fuente.

## Resumen

- Corregidas: 24 (la súplica de Pío XII se corrigió en la tanda 6)
- Correctas: 56 (de ellas, 10 solo con el título latino corregido)
- Pendientes de decisión: 18 (sin fuente oficial o con derechos dudosos; no se tocaron sus textos)

## Pendientes para la fase 2

Las marcadas como «Pendiente» en la tabla no tienen un texto oficial verificable. Quitarlas o sustituirlas es una decisión editorial, así que no se cambiaron aquí.

Además, la fila «Selección abreviada» de la pantalla de Laudes (`PrayersAndNovenasScreen.kt`) ahora dice «Guía de Laudes» («Guide to Lauds», «Guia de Laudes»), cambiado tras fusionar el PR #1.

## Tabla

| Oración | id | Resultado | Qué se hizo | Fuente |
|---|---|---|---|---|
| El Credo de los Apóstoles | `creed` | Corregida | PT: «na vida eterna» sin «e», forma de Brasil. | Compendio (ES); forma brasileña (PT) |
| El Ángelus del Señor | `angelus` | Corregida | ES al texto del Compendio («obra y gracia», «Verbo de Dios», oración final). PT: la oración final era la del misal brasileño (con derechos); se puso la tradicional. Se añadió el Gloria final. | Compendio (ES, EN, PT) |
| Laudes · guía de la oración de la mañana | `laudes` | Corregida | Tenía un himno y un salmo parafraseados y una oración final sin fuente. Ahora es una guía de la estructura de Laudes con los textos fijos completos. | Ordenación General de la Liturgia de las Horas; Lc 1,68-79 |
| El Acordaos (Memorare) | `memorare` | Corregida | ES y PT al texto del Compendio (antes, versiones distintas). | Compendio |
| Alma de Cristo (Anima Christi) | `anima_christi` | Corregida | ES al Compendio; EN a la versión rimada del Compendio; PT al Compendio. | Compendio |
| Ofrecimiento de las Obras del Día | `morning_offering` | Corregida | Estaba cortado con «…» y era una oración distinta en cada idioma. Ahora es el ofrecimiento completo del Apostolado de la Oración en los tres. | Apostolado de la Oración (EN); traducción fiel (ES, PT) |
| Acto de Contrición (Examen de Conciencia) | `act_of_contrition` | Corregida | ES estaba abreviado (faltaba «Ayudado de tu divina gracia»); PT al Compendio. | Compendio |
| Padre Nuestro | `our_father` | Corregida | ES: sobraba una «y» antes de «no nos dejes». PT: «O pão nosso de cada dia nos dai hoje». | Compendio (ES); forma brasileña (PT) |
| Gloria al Padre | `glory_be` | Corregida | PT decía «por todos os séculos dos séculos», que no es la fórmula. | Compendio; forma brasileña (PT) |
| Oración de Fátima | `fatima_prayer` | Corregida | Se quitó una respuesta que no es parte de la jaculatoria y un título en latín erróneo; texto igual al de la guía del Rosario. | Forma usual en cada idioma |
| Reina del Cielo | `regina_caeli` | Corregida | EN y PT tenían incompleta la tercera antífona («Rejoice and be glad», «Exultai e alegrai-vos»). | Compendio (ES); forma tradicional (EN, PT) |
| Ave, Reina de los Cielos | `ave_regina_caelorum` | Corregida | Las tres versiones eran paráfrasis y omitían dos versos. Ahora, traducción literal completa del latín. | Antífona latina; traducción literal |
| Bajo tu amparo | `sub_tuum_praesidium` | Corregida | ES al Compendio; EN «from all dangers»; PT forma tradicional; se quitó una respuesta añadida. | Compendio (ES, EN) |
| Acto de Fe | `act_of_faith` | Corregida | Las tres eran textos no oficiales. Ahora, el Compendio. | Compendio |
| Acto de Esperanza | `act_of_hope` | Corregida | Igual que el acto de fe. | Compendio |
| Acto de Caridad | `act_of_charity` | Corregida | Igual que el acto de fe. | Compendio |
| Acción de Gracias antes de las Comidas | `grace_before_meals` | Corregida | Se quitó el inicio del Padre nuestro puesto como respuesta. | Benedic, Domine (tradicional) |
| Acción de Gracias después de las Comidas | `grace_after_meals` | Corregida | Tenía un añadido («especialmente por esta comida») y una respuesta ajena. Ahora, traducción literal del latín. | Agimus tibi gratias (tradicional) |
| Descanso Eterno | `eternal_rest` | Corregida | ES y PT a la forma usual; la respuesta era una paráfrasis del versículo «Fidelium animae». | Compendio; versículo tradicional |
| Oh sagrado convite | `o_sacrum_convivium` | Corregida | La respuesta era solo media frase; ahora versículo y respuesta completos. | Antífona latina tradicional |
| Oración de Jesús | `jesus_prayer` | Corregida | Se quitó un Gloria al Padre añadido como respuesta. | Fórmula tradicional |
| Oración a San Judas Tadeo | `st_jude_thaddeus` | Corregida | Era una versión muy abreviada. Ahora, la oración tradicional completa. | Oración tradicional (EN); traducción fiel (ES, PT) |
| Oración a la Inmaculada Concepción | `immaculate_conception` | Corregida | Se quitó una respuesta inventada por la app. | Inscripción de la Medalla Milagrosa |
| Oración a San Antonio | `st_anthony` | Pendiente | Texto sin edición identificada; no es una oración tradicional conocida. Título latino corregido. | Texto actual sin edición identificada. Para distinguirlo del responsorio histórico: Si quaeris miracula, tradi… |
| Oración de la Noche | `evening_prayer` | Pendiente | Composición sin fuente; habría que sustituirla por una oración aprobada (p. ej., de Completas) o quitarla. Título latino corregido. | Devocionarios tradicionales; Liturgia de las Horas (Completas). |
| Quédate conmigo, Señor | `stay_with_me_lord` | Pendiente | Atribución a san Pío y edición sin verificar. | Oración de san Pío de Pietrelcina después de la comunión; edición no identificada. |
| Oración de Navidad | `christmas_prayer` | Pendiente | Traducción tradicional de la colecta; edición no identificada. Título latino corregido. | Misal Romano, Misa de la Noche de Navidad (colecta: Deus, qui hanc sacratissimam noctem…). |
| Oración de Apertura de la Divina Misericordia | `divine_mercy_opening_prayer` | Pendiente | Traducciones modernas del Diario de santa Faustina; los derechos de esas traducciones no están verificados. Título latino corregido. | Santa Faustina, Diario, 84, 186–187 y 1319; USCCB, Chaplet of Divine Mercy; Padres Marianos, All-Occasion Pray… |
| Oración de Cierre de la Divina Misericordia | `divine_mercy_closing_prayer` | Pendiente | Igual que la anterior. Título latino corregido. | Santa Faustina, Diario, 950; Padres Marianos, The Chaplet of Divine Mercy, sección Optional Concluding Prayer. |
| Oración de Pascua | `easter_prayer` | Pendiente | Traducción tradicional de la colecta; edición no identificada. Título latino corregido. | Misal Romano, Misa del Domingo de Pascua (colecta: Deus, qui hodierna die…). |
| Dios Santo | `holy_god` | Pendiente | Igual que la anterior. Título latino corregido. | Santa Faustina, Diario, 476; Padres Marianos, The Chaplet of Divine Mercy, invocación conclusiva; para el Tris… |
| Oración de Cuaresma | `lenten_prayer` | Pendiente | Origen no identificado; no es del Misal. Título latino corregido. | Texto de origen no identificado; no se atribuye al Misal Romano. |
| Oración por los Difuntos | `prayer_for_the_dead` | Pendiente | Traducción de la colecta sin edición identificada. Título latino corregido. | Bonaventure Hammer, General Catholic Devotions, 1909, oraciones tras la Letanía de Todos los Santos; colecta F… |
| Oración a San Patricio | `prayer_to_st_patrick` | Pendiente | Invocación sin fuente; no es la Coraza de san Patricio. Título latino corregido. | Texto actual sin fuente externa identificada. Para distinguir géneros: Confesión de Patricio; Lorica de atribu… |
| Oración a Santa Rita | `prayer_to_st_rita` | Pendiente | Fórmula devocional de autor y edición no verificados. Título latino corregido. | St. Rita of Cascia, página «Novenas to St. Rita», primera novena, testimonio del formulario difundido; autor, … |
| Oración a Santa Teresita | `prayer_to_st_therese` | Pendiente | Fórmula devocional de autor y edición no verificados. Título latino corregido. | Society of the Little Flower, «Prayers to St. Thérèse», sección My Novena Rose Prayer; no se verificó la prime… |
| Oración de la Armadura de Dios | `armor_of_god` | Pendiente | Paráfrasis orante de Ef 6, sin autor ni edición. Título latino corregido. | Ef 6,10–18, fundamento de las imágenes; autor y edición de la adaptación orante actual no identificados. |
| Padre Eterno | `eternal_father` | Pendiente | Igual que la anterior. Título latino corregido. | Santa Faustina, Diario, 474–476; Padres Marianos, The Chaplet of Divine Mercy, relato e instrucciones de la de… |
| Súplica a la Inmaculada (Pío XII) | `immaculate_conception_supplication` | Corregida | Sustituida la versión abreviada por el texto íntegro de 1953. La Santa Sede solo lo publica en italiano; ES, EN y PT son traducciones fieles del original. | Pío XII, Rapiti dal fulgore, 21 de noviembre de 1953 (vatican.va, en italiano) |
| Conversación con Jesucristo | `conversation_with_jesus_christ` | Pendiente | Transcripción de una estampa; sin fuente eclesial. | Transcripción portuguesa y traducciones propias al español e inglés; se omite el compromiso de impresión y dis… |
| Oración a San Expedito | `saint_expeditus_urgent_causes` | Pendiente | Transcripción de una estampa; sin fuente eclesial. | Transcripción de la oración portuguesa y traducciones propias al español e inglés; se omiten publicidad y afir… |
| Oración a Jesús por una causa imposible | `jesus_impossible_request` | Pendiente | Texto recibido sin fuente. | Textos recibidos en español e inglés, con traducción al portugués de Brasil. |
| Oración a San Miguel Arcángel | `st_michael` | Correcta | Sin cambios. | Preces leoninas (León XIII, 1884-1886); Inter Oecumenici (1964, §48 j); Regina Caeli de Juan Pablo II (24-4-19… |
| Ave María | `hail_mary` | Correcta | Sin cambios. | Lc 1,28 y 1,42; Breviario Romano (1568); Enciclopedia Católica (Hail Mary). |
| Salve | `salve_regina` | Correcta | Sin cambios. | Compendio del Catecismo, apéndice A; Liturgia de las Horas, Completas (antífona mariana); Enciclopedia Católic… |
| Madre amorosa del Redentor | `alma_missionum` | Correcta | Sin cambios. | Santa Sede, Maria Santissima Madre di Dio, primi Vespri e Te Deum, 31 de diciembre de 2017, p. 50, latín de Al… |
| Comunión Espiritual | `act_of_spiritual_communion` | Correcta | Sin cambios. | Redentoristas, Provincia de Baltimore, «An act of spiritual Communion», 6 de mayo de 2020; Enchiridion Indulge… |
| Oración por la Paz de San Francisco | `peace_prayer` | Correcta | Sin cambios. | La Clochette, 1912, publicación anónima; Jack Wintz, OFM, «A Look at the Peace Prayer of St. Francis», Francis… |
| Ven, Espíritu Santo | `come_holy_spirit` | Correcta | Sin cambios. | Misal Romano, secuencia de Pentecostés (Veni Sancte Spiritus). |
| Ven, Espíritu Creador | `veni_creator_spiritus` | Correcta | Sin cambios. | The Raccolta, 1910, n.º 35, pp. 27–28, texto latino; Hugh Henry, Veni Creator Spiritus, The Catholic Encyclope… |
| Ángel de Dios | `guardian_angel` | Correcta | Sin cambios. | Compendio del Catecismo, apéndice A, Ángel de Dios (Ángele Dei). |
| Adoro te devote | `adoro_te_devote` | Correcta | Sin cambios. | The Raccolta, 1910, n.º 106, pp. 86–88, texto latino; The Catholic Encyclopedia, 1907, Adoro Te Devote; Enchir… |
| Tantum ergo | `tantum_ergo` | Correcta | Sin cambios. | Santo Tomás de Aquino, Pange lingua eucarístico, estrofas finales; Enchiridion Indulgentiarum, 1999, concesión… |
| Alabado sea Dios | `laudes_divinas` | Correcta | Sin cambios. | Preces Latinae, Laudes Divinae, serie latina completa; The Raccolta, 1910, n.º 426, p. 369, forma histórica má… |
| Consagración al Sagrado Corazón de Jesús | `sacred_heart_consecration` | Correcta | Sin cambios. | León XIII, Annum sacrum, 25 de mayo de 1899, contexto de la consagración; Enchiridion Indulgentiarum, cuarta e… |
| Oración a San José | `st_joseph` | Correcta | Sin cambios. | León XIII, Quamquam pluries, 15 de agosto de 1889; The Raccolta, 1910, n.º 308, p. 281; Enchiridion Indulgenti… |
| Toma, Señor, y recibe (Suscipe) | `suscipe_prayer` | Correcta | Sin cambios. | San Ignacio de Loyola, Ejercicios espirituales, 230–234; Santa Cruz de Madrid, material EELoyola, cita de 234;… |
| Signarse (Signo de la Cruz) | `signarse` | Correcta | Sin cambios. | Mt 28,19; Misal Romano. |
| Persignarse | `persignarse` | Correcta | Sin cambios. | Nm 6,24-26; Misal Romano (bendición). |
| Bendita sea tu pureza | `bendita_sea_tu_pureza` | Correcta | Sin cambios. | Diócesis de Jaén, «Carta del Obispo: ¡Bendita sea tu pureza!», 7 de diciembre de 2018. Testimonio del uso devo… |
| Credo Niceno-Constantinopolitano | `nicene_creed` | Correcta | Sin cambios. | Compendio del Catecismo, Símbolo niceno-constantinopolitano. |
| Ven, ven, Emmanuel (Antífonas del Adviento) | `advent_antiphons` | Correcta | Sin cambios. | Antiphonae majores, texto latino en compilación de Adam McCune, con referencia a Patrologia Latina 78, pp. 732… |
| Cántico de Simeón | `canticle_of_simeon` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | Lc 2,29-32; Liturgia de las Horas, Completas. |
| Cántico de Zacarías | `canticle_of_zechariah` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | Lc 1,68-79; Liturgia de las Horas, Laudes. |
| Corona de San Miguel Arcángel | `chaplet_of_st_michael` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | The Raccolta, Burns & Oates/Benziger, 1910, n.º 291, Angelical Crown, pp. 261–263. |
| Yo pecador (Confiteor) | `confiteor` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | Misal Romano, Ordinario de la Misa, acto penitencial; Ordenación General del Misal Romano, 51; USCCB, Newslett… |
| Letanía de Loreto | `litany_of_loreto` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | The Raccolta, 1910, n.º 189, pp. 168–170; Santa Sede, Santo Rosario, Letanía lauretana; Congregación para el C… |
| Letanía del Sagrado Corazón | `litany_of_the_sacred_heart` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | Bonaventure Hammer, General Catholic Devotions, 1909, Litany of the Sacred Heart of Jesus; Project Gutenberg 3… |
| Magnificat | `magnificat` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | Lc 1,46-55; Liturgia de las Horas, Vísperas. |
| Oración ante el Crucifijo | `prayer_before_crucifix` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | Enchiridion Indulgentiarum, cuarta edición, 1999, concesión 8, texto En ego, o bone et dulcissime Iesu; Sal 22… |
| Señal de la Cruz | `sign_of_the_cross` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | Mt 28,19; Liturgia de las Horas y Misal Romano. |
| Te Deum | `te_deum` | Correcta | Texto sin cambios; se corrigió el título latino, que era la primera línea entera o una retrotraducción. | The Catholic Encyclopedia, «Te Deum», discusión de la autoría y de los testimonios; Enchiridion Indulgentiarum… |
| Letanía de San José | `litany_of_st_joseph` | Correcta | Sin cambios. | Traducción propia del formulario latino tradicional con las invocaciones de 2021, cotejada con la edición ingl… |
| Letanía del Santísimo Nombre de Jesús | `litany_of_the_holy_name` | Correcta | Sin cambios. | Traducción propia y fiel del formulario latino de dominio público, según la Raccolta de 1910. Catholic Hermes,… |
| Letanía de la Preciosísima Sangre | `litany_of_the_precious_blood` | Correcta | Sin cambios. | Traducción propia del formulario latino tradicional, sin copiar una traducción litúrgica moderna. Catholic Her… |
| Salve, estrella del mar | `ave_maris_stella` | Correcta | Sin cambios. | Traducción propia del himno latino de dominio público, en siete estrofas, sin pretensión de versión métrica of… |
| Estaba la Madre dolorosa | `stabat_mater` | Correcta | Sin cambios. | Traducción propia y completa de la forma latina de dominio público de la Raccolta de 1910; no es una traducció… |
| Todo tuyo · fórmula montfortiana breve | `montfort_short_consecration` | Correcta | Sin cambios. | Traducción propia de la fórmula latina montfortiana documentada, de origen anterior al siglo XX. Catholic Herm… |
| Oración de Santo Tomás antes del estudio | `thomas_before_study` | Correcta | Sin cambios. | Traducción propia y fiel del texto latino tradicional de dominio público. Catholic Hermes, 2026. No se copió l… |
| Acción de gracias de Santo Tomás | `thomas_after_communion` | Correcta | Sin cambios. | Traducción propia del formulario latino tradicional de dominio público. Catholic Hermes, 2026. No es una tradu… |
| Preparación para la Comunión · atribuida a San Ambrosio | `ambrose_before_mass` | Correcta | Sin cambios. | Traducción propia completa del formulario latino tradicional de dominio público. Catholic Hermes, 2026. No se … |
| Nada te turbe | `nada_te_turbe` | Correcta | Sin cambios. | Estrofa española tradicional de dominio público; se conserva íntegra. Las versiones inglesa y portuguesa son t… |
| Cántico de las criaturas | `canticle_of_creatures` | Correcta | Sin cambios. | Traducción propia completa del original umbro medieval de dominio público (Catholic Hermes, 2026). |
| Oración cuaresmal atribuida a san Efrén | `ephrem_lenten_prayer` | Correcta | Sin cambios. | Traducción propia del original griego antiguo de dominio público (Catholic Hermes, 2026), sin la variante entr… |
| Oración por el Papa | `oremus_pro_pontifice` | Correcta | Sin cambios. | Traducción propia del original antiguo de dominio público (Catholic Hermes, 2026); no es una traducción litúrg… |
| Invocación de la medalla de San Benito | `benedict_medal_prayer` | Correcta | Sin cambios. | Traducción propia del original antiguo de dominio público (Catholic Hermes, 2026); no es una traducción litúrg… |
| Ángel de Dios · latín | `angele_dei_latin` | Correcta | Sin cambios. | Original latino de dominio público, conservado deliberadamente en las tres interfaces; explicaciones traducida… |
| Salve · latín | `salve_regina_latin` | Correcta | Sin cambios. | Original latino de dominio público, conservado deliberadamente en las tres interfaces; explicaciones traducida… |
| Alma de Cristo · latín | `anima_christi_latin` | Correcta | Sin cambios. | Original latino de dominio público, conservado deliberadamente en las tres interfaces; explicaciones traducida… |
| Bendición de la mesa · latín | `benedic_domine_latin` | Correcta | Sin cambios. | Original latino de dominio público, conservado deliberadamente en las tres interfaces; explicaciones traducida… |
| Al comenzar una tarea | `actiones_nostras` | Correcta | Sin cambios. | Traducción propia del original antiguo de dominio público (Catholic Hermes, 2026); no es una traducción litúrg… |
| Visita, Señor, este hogar | `visita_quaesumus` | Correcta | Sin cambios. | Traducción propia del original antiguo de dominio público (Catholic Hermes, 2026); no es una traducción litúrg… |
| Antes de una reunión · Adsumus | `adsumus_full` | Correcta | Sin cambios. | Traducción propia del original latino antiguo de dominio público (Catholic Hermes, 2026); no es una traducción… |
| Oh Víctima salvadora | `o_salutaris_hostia` | Correcta | Sin cambios. | Traducción propia del original latino antiguo de dominio público (Catholic Hermes, 2026); no es una traducción… |
| Pan de los ángeles | `panis_angelicus` | Correcta | Sin cambios. | Traducción propia del original latino antiguo de dominio público (Catholic Hermes, 2026); no es una traducción… |
| Hiere mi alma con tu amor | `transfige_dulcissime` | Correcta | Sin cambios. | Traducción propia del original latino antiguo de dominio público (Catholic Hermes, 2026); no es una traducción… |
| Para estudiar con recta intención | `concede_mihi_short` | Correcta | Sin cambios. | Traducción propia del original latino antiguo de dominio público (Catholic Hermes, 2026); no es una traducción… |
| Súplica a Nuestra Señora de la Medalla Milagrosa | `miraculous_medal_supplication` | Correcta | Sin cambios. | Transcripción de la estampa en portugués y traducciones propias al español e inglés. Las repeticiones y la inv… |

## Nota sobre el Rosario

Las guías del Rosario y de la Coronilla de la Misericordia (`RosaryScreen.kt`) ya usaban textos completos. Los campos con «…» de `RosaryDecade` en `PrayerAndNovenaData.kt` no se muestran en la app.


# Fase 2 · ampliación

## Criterio (actualizado por Jose)

- Las oraciones oficiales y tradicionales se citan completas aunque se publiquen en páginas con copyright; esto prevalece sobre la regla de `M3-ORACIONES-SPEC.md` sobre traducciones litúrgicas modernas.
- Las oraciones tradicionales sin fuente oficial también tienen su lugar: la Iglesia tiene milenios y muchas oraciones legítimas no tienen autor conocido. Se etiquetan como tradicionales o devocionales, con la procedencia que se conozca.
- Los salmos no se añaden como oraciones.
- No se inventan ni se parafrasean textos. Donde existe versión oficial en un idioma, se usa.

## Ángelus en portugués

La oración final del Ángelus en PT vuelve a ser la colecta oficial del Misal Romano en uso en Brasil (4.º domingo de Adviento, «Gratiam tuam»).

## Oraciones nuevas (`extra-b.json`)

Cada ficha guarda su fuente en `source`. «Traducción propia» significa traducción literal del latín hecha para la app y señalada en `textNote`. Lo que no se pudo cotejar en línea va indicado.

| id | Título | Fuente | Verificación |
|---|---|---|---|
| `fatima_angel_pardon` | Oración del Ángel de Fátima: «Dios mío, yo creo» | Memorias de la Hermana Lucía, IV Memoria; texto portugués según el Santuario de Fátima (fatima.pt, «Orações de Fátima»). | ES y PT cotejados con fatima.pt; EN traducción señalada |
| `fatima_angel_trinity` | Oración del Ángel de Fátima a la Santísima Trinidad | Memorias de la Hermana Lucía, IV Memoria; texto portugués según el Santuario de Fátima (fatima.pt, «Orações de Fátima»). | ES y PT cotejados con fatima.pt; EN traducción señalada |
| `fatima_sacrifice_prayer` | Oración de Fátima al ofrecer un sacrificio | Memorias de la Hermana Lucía, aparición del 13 de julio de 1917; textos inglés y portugués según el Santuario de Fátima (fatima.pt). | EN y PT cotejados con fatima.pt; ES traducción tradicional señalada |
| `fatima_eucharistic_prayer` | Oración eucarística de Fátima | Memorias de la Hermana Lucía, aparición del 13 de mayo de 1917; texto portugués según el Santuario de Fátima (fatima.pt). | PT cotejado con fatima.pt; ES y EN traducción señalada |
| `salus_infirmorum_francis` | Oración a María, Salud de los enfermos (Papa Francisco) | Papa Francisco, Oración a la Virgen del Divino Amor, 11 de marzo de 2020 (vatican.va, versión española). | ES, EN y PT cotejados con vatican.va |
| `gloria_in_excelsis` | Gloria a Dios en el cielo | Misal Romano, Ordinario de la Misa (Conferencia Episcopal Española, 3.ª ed., 2016; texto común con los misales de América Latina). | PT cotejado con hoja litúrgica (CNBB); ES (CEE 2016) y EN (ICEL 2011) sin cotejo en línea |
| `sanctus_agnus_dei` | Santo y Cordero de Dios | Misal Romano, Ordinario de la Misa (Conferencia Episcopal Española, 3.ª ed., 2016; texto común con los misales de América Latina). | Misal CEE / ICEL / CNBB; sin cotejo en línea |
| `domine_non_sum_dignus` | Señor, no soy digno | Misal Romano, Ordinario de la Misa (Conferencia Episcopal Española, 3.ª ed., 2016; texto común con los misales de América Latina). | Misal CEE / ICEL / CNBB; sin cotejo en línea |
| `adoramus_te_christe` | Te adoramos, oh Cristo (Vía Crucis) | Antífona latina de la fiesta de la Exaltación de la Santa Cruz; Vía Crucis del Coliseo (Oficina de las Celebraciones Litúrgicas del Sumo Pontífice). | Latín de dominio público |
| `victimae_paschali_laudes` | Secuencia de Pascua | Leccionario, domingo de Pascua (Conferencia Episcopal Española). | PT cotejado con hoja litúrgica; ES y EN de los leccionarios, sin cotejo en línea |
| `ave_verum_corpus` | Salve, verdadero Cuerpo | Himno latino del siglo XIV (manuscrito de Reichenau); texto según el Graduale Romanum y los cantorales usuales. | Latín de dominio público; traducción propia literal |
| `flos_carmeli` | Flor del Carmelo (Nuestra Señora del Carmen) | Secuencia «Flos Carmeli», primera estrofa, en el Propio de la Orden del Carmen. | Latín de dominio público; traducción propia literal |
| `attende_domine` | Atiende, Señor (himno de Cuaresma) | Liber Usualis, cantos varios para Cuaresma, «Attende Domine». | Latín de dominio público; traducción propia literal |
| `ubi_caritas` | Donde hay caridad y amor | Misal Romano, Jueves Santo, Misa de la Cena del Señor (forma tradicional del estribillo, según el Graduale Romanum). | Latín de dominio público; traducción propia literal |
| `si_quaeris_miracula` | Responsorio de San Antonio: «Si buscas milagros» | Julián de Espira, Officium rhythmicum Sancti Antonii (c. 1235), responsorio «Si quaeris miracula». | Latín de dominio público; traducción propia literal |
| `tota_pulchra` | Toda hermosa eres, María (Inmaculada) | Antífona «Tota pulchra es», según los cantorales gregorianos (Liber Usualis, Inmaculada Concepción). | Latín de dominio público; traducción propia literal |
| `te_lucis_ante_terminum` | Himno de Completas: «Antes de que acabe la luz» | Breviario Romano, Completas, himno «Te lucis ante terminum» (forma anterior a 1971). | Latín de dominio público; traducción propia literal |
| `christus_factus_est` | «Cristo se hizo obediente» (Semana Santa) | Flp 2,8-9; gradual del Jueves Santo y antífona del Triduo en el rito romano. | Latín de dominio público; traducción propia literal |
| `traditional_aspirations` | Jaculatorias tradicionales | Formas tradicionales en cada idioma; Jn 20,28; Diario de santa Faustina; Medalla Milagrosa (1830). | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `aaronic_blessing` | Bendición de Aarón (Números 6) | Nm 6,24-26, Leccionario de la Misa (CEE), 1 de enero. | Leccionarios CEE / USCCB / CNBB; sin cotejo en línea |
| `signum_crucis_latin` | Señal de la cruz · latín | Compendio del Catecismo de la Iglesia Católica (2005), apéndice A, texto latino. | Latín de dominio público |
| `pater_noster_latin` | Padre nuestro · latín | Compendio del Catecismo de la Iglesia Católica (2005), apéndice A, texto latino. | Latín de dominio público |
| `ave_maria_latin` | Avemaría · latín | Compendio del Catecismo de la Iglesia Católica (2005), apéndice A, texto latino. | Latín de dominio público |
| `gloria_patri_latin` | Gloria · latín | Compendio del Catecismo de la Iglesia Católica (2005), apéndice A, texto latino. | Latín de dominio público |
| `symbolum_apostolorum_latin` | Credo de los Apóstoles · latín | Compendio del Catecismo de la Iglesia Católica (2005), apéndice A, texto latino. | Latín de dominio público |
| `requiem_aeternam_latin` | Dales, Señor, el descanso eterno · latín | Misal Romano, Misa de difuntos, antífona de entrada; Enchiridion Indulgentiarum (1999). | Latín de dominio público |
| `regina_caeli_latin` | Reina del cielo · latín | Compendio del Catecismo de la Iglesia Católica (2005), apéndice A, texto latino. | Latín de dominio público |
| `sub_tuum_latin` | Bajo tu amparo · latín | Liturgia de las Horas, antífona mariana final de Completas; Enchiridion Indulgentiarum (1999). | Latín de dominio público |
| `sancte_michael_latin` | San Miguel Arcángel · latín | Acta Sanctae Sedis (1886), oración de León XIII tras la Misa rezada. | Latín de dominio público |
| `memorare_latin` | Acordaos · latín | Enchiridion Indulgentiarum (1999), concesión 17, texto latino. | Latín de dominio público |
| `patris_corde_st_joseph` | Oración a san José (Papa Francisco, Patris corde) | Francisco, carta apostólica Patris corde (8 de diciembre de 2020), oración final; texto de vatican.va. | ES, EN y PT cotejados con vatican.va |
| `veni_sancte_reple` | Ven, Espíritu Santo, llena los corazones | Antífona de Pentecostés, Sal 104,30 y colecta de la Misa votiva del Espíritu Santo; Enchiridion Indulgentiarum (1999). | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `oh_senora_mia` | Consagración a la Virgen: «Oh Señora mía» | Atribuida a Nicolás Zucchi, S.J. (siglo XVII); indulgenciada por Pío IX (1851). | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `st_gertrude_souls` | Oración por las almas del purgatorio (atribuida a santa Gertrudis) | Oración devocional del siglo XX atribuida popularmente a santa Gertrudis; sin fuente en sus escritos. | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `blood_and_water` | Oh Sangre y Agua (Divina Misericordia) | Santa Faustina Kowalska, Diario, 187; traducción difundida en español. | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `foucauld_abandonment` | Oración de abandono (san Carlos de Foucauld) | Carlos de Foucauld, meditación de 1896 sobre Lc 23,46; forma difundida por los Hermanitos de Jesús. | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `augustine_late_have_i_loved` | «Tarde te amé» (san Agustín) | San Agustín, Confesiones X, 27; texto de la Liturgia de las Horas, Oficio de lectura del 28 de agosto. | Liturgia de las Horas en cada idioma; sin cotejo en línea |
| `san_damiano_prayer` | Oración ante el Crucifijo de San Damián (san Francisco) | San Francisco de Asís, Oración ante el Crucifijo (c. 1205), en sus Escritos. | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `prayer_for_generosity` | Oración por la generosidad | Oración tradicional atribuida a san Ignacio de Loyola; no consta en sus escritos. | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `litany_of_humility` | Letanía de la humildad | Atribuida al cardenal Rafael Merry del Val (siglo XX); forma tradicional difundida. | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `aparecida_consecration` | Consagración a Nuestra Señora Aparecida | Acto tradicional del Santuario de Aparecida, rezado por Francisco el 24 de julio de 2013; texto de vatican.va. | ES, EN y PT cotejados con vatican.va |
| `holy_family_prayer` | Oración a la Sagrada Familia (Papa Francisco) | Francisco, Amoris laetitia (2016), oración final. | EN cotejado (texto de Amoris laetitia); ES y PT cotejados con la versión de 2013 de vatican.va salvo la cuarta estrofa |
| `st_andrew_christmas_novena` | Oración de Navidad de San Andrés | Tradicional, origen desconocido; ediciones con imprimátur desde 1897. | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `st_joseph_worker_pius_x` | Oración de san José obrero (san Pío X) | San Pío X (1906). | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `breathe_in_me_holy_spirit` | «Respira en mí, oh Espíritu Santo» | Tradicional, atribuida a san Agustín (no consta en sus obras). | Forma tradicional difundida en cada idioma; sin cotejo en línea |
| `st_blaise_blessing` | Bendición de san Blas | Bendicional, bendición de las gargantas. | Fórmula del ritual; la redacción puede variar según la edición nacional |
| `itinerarium_travel` | Oración para un viaje (Itinerarium) | Breviario Romano, Itinerarium clericorum, antífona. | Latín original; traducción propia en ES, EN y PT |
| `thanksgiving_collect` | Oración de acción de gracias | Colecta tradicional «Deus, cuius misericordiae», Misa de acción de gracias. | Latín original; traducción propia en ES, EN y PT |
| `salva_nos_compline` | «Sálvanos, Señor, despiertos» | Liturgia de las Horas, Completas, antífona del cántico de Simeón. | Latín original y antífona de la Liturgia de las Horas en ES, EN y PT; EN y PT cotejados |
| `guadalupe_jpii` | Oración a la Virgen de Guadalupe (san Juan Pablo II) | San Juan Pablo II, México, enero de 1979. | ES y PT cotejados con vatican.va (dos erratas del original corregidas en ES); EN cotejado con el texto de la USCCB |
| `veni_sancte_spiritus_sequence` | Secuencia de Pentecostés | Misal Romano, misa del día de Pentecostés. | ES cotejado; EN cotejado estrofa por estrofa; PT cotejado con la versión publicada por el Opus Dei en Brasil |
| `thomas_more_good_humor` | Oración del buen humor (santo Tomás Moro) | Atribuida a santo Tomás Moro; citada por Francisco, discurso a la Curia, 22 de diciembre de 2014, nota 14. | ES, EN y PT cotejados con vatican.va |
| `lumen_fidei_mary` | «¡Madre, ayuda nuestra fe!» | Francisco, Lumen fidei (2013), n. 60. | ES, EN y PT cotejados con vatican.va |
| `spe_salvi_star_of_hope` | «Estrella del mar» | Benedicto XVI, Spe salvi (2007), n. 50. | ES, EN y PT cotejados con vatican.va |
| `lourdes_jpii` | Oración a la Virgen de Lourdes | San Juan Pablo II, gruta de Lourdes, 14 de agosto de 2004 (vatican.va). | ES, EN y PT cotejados con vatican.va |
| `tobit_spouses_prayer` | Oración de los esposos (Tobías y Sara) | Tobías 8,5-8; lectura de la misa de matrimonio. | Traducción fiel del texto griego que siguen las Biblias católicas actuales, en ES, EN y PT |
| `our_lady_of_carmel_simon_stock` | Oración a la Virgen del Carmen (san Simón Stock) | Oración tradicional atribuida a san Simón Stock. | ES cotejado con ACI Prensa (EWTN); EN y PT traducidos fielmente del español |
| `st_patrick_breastplate` | Coraza de san Patricio (Lorica) | Atribuida a san Patricio; Liber Hymnorum. | EN: traducción de Kuno Meyer (1911) cotejada con Project Gutenberg; ES y PT traducidos fielmente de esa versión; texto íntegro |

## Tanda 6

Se añadieron la oración de los esposos (Tobías 8), la oración a la Virgen del Carmen de san Simón Stock y la Coraza de san Patricio íntegra, y la súplica de Pío XII pasó a su texto íntegro. Donde no hay una versión de referencia en un idioma, el texto es una traducción fiel y se indica en la nota del texto.

El validador (`validate_prayers.py`) bloqueaba la frase «share it with others» de la oración de Tomás Moro. El patrón ahora solo detecta cadenas del tipo «compártela con 10 personas».

## Las 19 oraciones sin fuente oficial

Se mantienen todas. Su `textNote` ahora las presenta como oración tradicional o devocional, con la procedencia conocida (autor desconocido, atribución, Diario de santa Faustina, colecta del Misal), en lugar de hablar de permisos pendientes.

La súplica de Pío XII (`immaculate_conception_supplication`) ya tiene el texto íntegro, traducido del original italiano.

## Fase 3: «¿Por qué quieres rezar?»

Cada oración tiene ahora sus ocasiones en `app/src/main/assets/prayers/occasions.json`. El archivo define 79 ocasiones en cinco grupos y, para cada una, la lista de oraciones en orden de preferencia. Así una oración puede estar en varias ocasiones sin tocar `PrayerAndNovenaData.kt` ni los JSON de oraciones.

- **Lo que necesitas (25):** cada día, pedir ayuda, casos difíciles, dar gracias, calma, confianza, soledad, esperanza, fe, trabajo, estudios, decisiones, amor y matrimonio, familia, enfermedad, perdón, protección, tentación, difuntos, viajes, mañana, noche, bendecir la mesa, la Iglesia y el Papa, rezar en latín.
- **Jesucristo (8):** Misa y comunión, adoración, Sagrado Corazón, Divina Misericordia, Santo Nombre, Preciosísima Sangre, la Cruz, Santísima Trinidad.
- **La Virgen María (14):** una general y 13 advocaciones o fiestas con su fecha (Madre de Dios, Lourdes, Anunciación, Fátima, Visitación, Carmen, Asunción, Dolores, Rosario, Aparecida, Medalla Milagrosa, Inmaculada, Guadalupe).
- **Santos y ángeles (26):** cada uno con su fiesta del calendario romano (o del propio de su orden, como san Simón Stock).
- **Tiempos del año (6):** Adviento, Navidad, Cuaresma, Semana Santa, Pascua y Pentecostés.

Las 156 oraciones están en al menos una ocasión. La pantalla resalta el tiempo litúrgico actual y las fiestas de los próximos 7 días: fechas fijas (`feasts`, MM-DD) y fiestas movibles (`celebrations`, por la clave del calendario litúrgico de la app: Pentecostés, Sagrado Corazón, Divina Misericordia…). Una fiesta fija trasladada por coincidir con un domingo o una solemnidad se resalta en su fecha habitual.

Validador: `python3 docs/tasks/tools/validate_occasions.py` (ids existentes, textos en los tres idiomas, fechas válidas, cobertura de todas las oraciones). Prueba: `PrayerOccasionsCatalogTest`.

## Fase 4

Alcance pedido: las anotaciones, comentarios y promesas van siempre al pie, después de la oración; y la app no muestra textos del proceso editorial. Los textos de las novenas no se revisaron de nuevo.

### Notas al pie
- Novenas, vista del día: la nota editorial y pastoral, su fuente, el aviso de edición abreviada y la nota pastoral se muestran después de la oración. Se quitó el diálogo que pedía leer la nota antes de escuchar; «Escuchar» lee la oración directamente. Al compartir, la nota va después del texto.
- Devociones: promesas, milagros y reconocimiento eclesial pasan después de la oración, antes de las fuentes.
- Detalle de oraciones, ficha de la novena y hoja de información de coronillas ya ponían las notas después del texto; no cambian.

### Textos del proceso que salían en la app
- Quitados en los tres idiomas: registros de revisión con fecha («Revisión 2026-12-09…», «Revisión interna 12-XII-2026», «Lote 68/69»), identificadores de tareas y arreglos (T-007, FIX-1), hashes, nombres de archivos del código, nombres de agentes y herramientas (Hermes, Codex), «Registro previo», «por decisión editorial de Jose», «para revisión pastoral» y similares.
- Fichas de devociones que decían «no se incluye…» o «ficha actual sin verificación» se reescribieron como hechos: lo que consta y lo que no consta.
- Nuevo validador `docs/tasks/tools/validate_no_internal_notes.py`: falla si vuelve a aparecer uno de esos restos en un campo visible. Sobre la rama anterior marcaba 425 casos; ahora 0. Ignora los campos que la app no muestra (`notes` de coronillas, `note` de créditos) y los números de catálogo de Wellcome.

### Coronillas y devociones
- Validadores de coronillas, oraciones, ocasiones, órdenes y devociones: sin errores nuevos.
- Corona de San Miguel (Raccolta, inglés): «an suffer us» corregido a «and suffer us», errata de la transcripción.
- Las 51 oraciones de devociones tienen los tres idiomas y terminan en «Amén».
- Rosario del Espíritu Santo: la fuente (IVE) abre con un fragmento de la Secuencia de Pentecostés que termina en «…». Por decisión del propietario, ahora se reza la Secuencia completa, con el mismo texto litúrgico de `veni_sancte_spiritus_sequence` (ES, EN, PT). El paso lleva `liturgicalText` y el validador de fidelidad comprueba que coincide palabra por palabra con esa oración. No hay otras coronillas ni devociones con fragmentos de la Secuencia.
- Ya existía antes de esta fase: el validador de fidelidad de coronillas marca dos pasos de «24 Glorias a Santa Teresita» porque la transcripción guardada es de Hozana y la coronilla sigue el tríptico de la Fundación La Santa Faz.
