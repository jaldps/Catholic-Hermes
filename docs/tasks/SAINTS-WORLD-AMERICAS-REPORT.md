# Santos del mundo · América y Brasil (Chaty)

## Entrega parcial 1 · 10 fichas (6-dic-2026)

Rama `ext/saints-world-americas`, base `origin/CatholicGPT` 7fc96aef. Se entrega el prefijo de la lista: cinco canonizaciones recientes, Argentina, Chile y Colombia. Pendientes Ecuador, Perú, Guatemala, El Salvador, México, Paraguay/Río de la Plata, Brasil y Norteamérica/Hawái, más los candidatos necesarios hasta 30–35 fichas. La galería no sustituye al Calendario Romano General. La UI, carga del catálogo e imágenes pertenecen a la integración del coordinador y a Hermes.

| Santo | Fecha de la celebración | Canonización | Fuente de la fecha |
|---|---|---|---|
| Carlo Acutis | 12 oct | León XIV, 7 sep 2025 | Dicasterio |
| Pier Giorgio Frassati | 4 jul | León XIV, 7 sep 2025 | Dicasterio |
| José Gregorio Hernández | 26 oct | León XIV, 19 oct 2025 | Dicasterio |
| María Carmen Rendiles | 9 may | León XIV, 19 oct 2025 | Dicasterio / CEV |
| María Troncatti | 25 ago | León XIV, 19 oct 2025 | Dicasterio |
| Mama Antula | 7 mar | Francisco, 11 feb 2024 | Dicasterio |
| Cura Brochero | 16 mar | Francisco, 16 oct 2016 | Conferencia Episcopal Argentina |
| Alberto Hurtado | 18 ago | Benedicto XVI, 23 oct 2005 | Iglesia en Chile |
| Teresa de los Andes | 13 jul | Juan Pablo II, 21 mar 1993 | Calendario propio de Chile |
| Laura Montoya | 21 oct | Francisco, 12 may 2013 | Calendario propio de Colombia (memoria obligatoria) |

### Fuentes y decisiones editoriales

Cada ficha contiene URLs de la homilía o decreto de canonización, más fuentes del Dicasterio, episcopados o biografías institucionales. Se consultaron, en particular:

- [Canonizaciones Acutis y Frassati](https://www.vatican.va/content/leo-xiv/en/homilies/2025/documents/20250907-omelia-frassati-acutis.html), [Acutis](https://www.causesanti.va/it/santi-e-beati/carlo-acutis.html), [Frassati](https://www.causesanti.va/it/santi-e-beati/pier-giorgio-frassati.html).
- [Canonizaciones del 19 de octubre de 2025](https://www.vatican.va/content/leo-xiv/en/homilies/2025/documents/20251019-canonizzazioni.html), [Hernández](https://www.causesanti.va/it/santi-e-beati/jose-gregorio-hernandez-cisneros.html), [Rendiles](https://www.causesanti.va/it/santi-e-beati/carmen-rendiles-martinez.html), [Troncatti](https://www.causesanti.va/it/santi-e-beati/maria-troncatti.html). La fecha litúrgica de Hernández es el 26 de octubre, no la fecha de canonización. Se consultó además la revista de la Sociedad Venezolana de Historia de la Medicina para sus estudios y docencia.
- [Mama Antula](https://www.causesanti.va/it/santi-e-beati/maria-antonia-de-san-jose.html), [Brochero: fiesta argentina](https://episcopado.org/ver/2663). Se diferencia expresamente el 16 de marzo, nacimiento de Brochero, del 26 de enero, muerte.
- [Biografía vaticana de Hurtado](https://www.vatican.va/news_services/liturgy/saints/ns_lit_doc_20051023_cruchaga_en.html), [calendario propio de Chile](https://www.iglesia.cl/795-calendario-propio-de-chile.htm), [Teresa de los Andes](https://www.causesanti.va/it/santi-e-beati/teresa-de-jesus-de-los-andes.html). El 13 de julio se toma del calendario chileno, no de su fallecimiento.
- [Decreto de canonización de Laura Montoya](https://www.vatican.va/content/francesco/la/apost_letters/documents/papa-francesco_lettera-ap_20130512_santa-laura-montoya-y-upegui.html), [calendario propio de Colombia](https://www.cec.org.co/sistema-informativo/mar-adentro-blog/nueva-edicion-del-calendario-liturgico-propio-de-colombia).

Las 30 biografías son redacción original, no reproducción de las fuentes. Se deja `quote: null` y patronazgos vacíos hasta tener documentación específica de las concesiones. No se hacen afirmaciones de milagros, promesas ni rangos litúrgicos no documentados. La fecha de fundación de Laura se limita al año 1914 porque las biografías consultadas difieren en el día de partida hacia Dabeiba. Juan Diego se excluye: ya existe `juan_diego_cuauhtlatoatzin` en el calendario general. Los dos italianos llevan `region: europe` conforme al plan.

### Validación

Se utilizó Python 3.13.5 embebido en una carpeta temporal, sin instalación del sistema; SHA-256 de su ZIP coincide con el SPDX publicado por python.org. Se ejecutó el validador del repositorio sin modificarlo:

```text
WARN  partial delivery: 10 entries
10 entries, 0 errors, 1 warnings
```

Control adicional: 30 biografías, 146–163 palabras cada una; diez claves únicas, cero colisiones de IDs con los cuatro catálogos trimestrales y el lote AAO; fechas válidas. El validador tampoco produjo avisos de parecido de nombres. `git diff --check` limpio. No se ejecutó Gradle ni pruebas de Android: entrega solo de datos, sin modificación de lógica y conforme a la regla 11. Pendiente de revisión editorial y del resto de fichas; **no es el lote completo**.

## Entrega parcial 2 · 22 fichas (6-dic-2026)

Buzón oficial consultado en `46371d9c`. Se incorporan los remates de la crítica de contenido 3: observancias locales y no universales para Hernández, Troncatti, Rendiles, Mama Antula y Hurtado; enlace CEC de Colombia corregido; homilía de Mama Antula en www.vatican.va (italiano), retirada de la referencia de Quilmes; calendario propio chileno añadido a Hurtado; ingreso de Hernández en la Cartuja de Farneta en 1908, retorno por salud tras nueve meses, y paridad de la conclusión en ES/EN/PT.

Nuevas fichas (todas las URL institucionales constan en el JSON):

| Santo | Fecha usada | Canonización | Fuente de la fecha |
|---|---|---|---|
| Mariana de Jesús Paredes | 26 may | Pío XII, 9 jul 1950 | Dicasterio |
| Narcisa de Jesús Martillo | 8 dic | Benedicto XVI, 12 oct 2008 | Dicasterio |
| Miguel Febres Cordero | 9 feb | Juan Pablo II, 21 oct 1984 | La Salle |
| Juan Macías | 18 sep | Pablo VI, 28 sep 1975 | Conferencia Episcopal Peruana |
| Francisco Solano | 14 jul | Benedicto XIII, 27 dic 1726 | Dicasterio / provincia franciscana |
| Pedro de San José Betancur | 24 abr | Juan Pablo II, 30 jul 2002 | Diócesis de Sololá-Chimaltenango |
| Óscar Romero | 24 mar | Francisco, 14 oct 2018 | Dicasterio |
| Dulce dos Pobres | 13 ago | Francisco, 13 oct 2019 | CNBB |
| Frei Galvão | 25 oct | Benedicto XVI, 11 may 2007 | CNBB |
| Madre Paulina | 9 jul | Juan Pablo II, 19 may 2002 | CNBB |
| José de Anchieta | 9 jun | Francisco, 3 abr 2014 (equipolente) | CNBB |
| Mártires de Cunhaú y Uruaçu | 3 oct | Francisco, 15 oct 2017 | CNBB |

Decisiones de fuentes: el calendario de la [CNBB](https://www.cnbb.org.br/missal-romano-calendario-proprio-dos-santos-brasil/) confirma las cinco fechas brasileñas, sin especificar sus rangos; no se inventan. Galvão: 25 oct en Brasil frente a 23 dic en el Dicasterio. Macías: 18 sep en Perú frente a 16 sep en el Dicasterio; se corrige asimismo su fecha de muerte al 16 sep, conforme al Dicasterio y a los dominicos. Betancur: 24 abr en la diócesis guatemalteca citada frente a 25 abr en el Dicasterio. Narcisa: se usa la fecha del Dicasterio, sin atribuirle rango universal. Para Solano no se localizó la bula de 1726 en vatican.va: se conservan las fichas oficiales del Dicasterio y de la provincia franciscana; la URL franciscana con 1905 es un calendario navegable y sí muestra el 14 de julio y el santo correcto. Se comprobó la accesibilidad y pertinencia de las fuentes nuevas, incluidos los documentos antiguos de Mariana de Paredes y Febres Cordero y las cinco fichas brasileñas del Dicasterio. No se atribuyen patronazgos ni citas sin documentación.

Validación oficial sin modificar el validador: 22 entradas, 0 errores, 5 avisos (entrega parcial, dominio causesanti.va de Solano, tres falsos positivos por el nombre religioso de Madre Paulina, que no es Teresa de Ávila, Teresa de Lisieux ni la celebración del Nombre de Jesús). Comprobación independiente: 66 biografías, 130–169 palabras, fechas válidas, claves únicas sin colisiones con catálogos trimestrales ni AAO. Sin Gradle ni pruebas Android por tratarse solo de datos.

Pendientes: nueve fichas de México, Paraguay/Río de la Plata, Norteamérica y Hawái. No es entrega final. La integración y las imágenes siguen reservadas al coordinador y Hermes.

## Entrega final · 31 fichas (6-dic-2026)

Lote completo conforme a SAINTS-WORLD-PLAN: 31 fichas (22 Américas, 5 Brasil, 2 Europa y 2 Oceanía), 93 biografías originales ES/EN/PT. Se conserva el orden de la entrega parcial 2 (2228e84f) y se añaden las nueve fichas restantes.

| Santo | Fecha utilizada | Canonización | Fuente de la observancia |
|---|---|---|---|
| José Sánchez del Río | 10 feb | Francisco, 16 oct 2016 | Iglesia local de México; Dicasterio: 20 nov |
| Rafael Guízar y Valencia | 24 oct | Benedicto XVI, 15 oct 2006 | Fiesta patronal en Xalapa; Dicasterio: 6 jun |
| José María de Yermo y Parres | 19 sep | Juan Pablo II, 21 may 2000 | Diócesis de Tenancingo; Dicasterio: 20 sep |
| Roque González, Alonso Rodríguez y Juan del Castillo | 15 nov | Juan Pablo II, 16 may 1988 | Paraguay; Brasil: 19 nov |
| Kateri Tekakwitha | 14 jul | Benedicto XVI, 21 oct 2012 | USCCB; Dicasterio: 17 abr |
| Isabel Ana Seton | 4 ene | Pablo VI, 14 sep 1975 | USCCB |
| Junípero Serra | 1 jul | Francisco, 23 sep 2015 | USCCB, memoria facultativa; Dicasterio: 28 ago |
| Damián de Molokai | 10 may | Benedicto XVI, 11 oct 2009 | USCCB, memoria facultativa; Dicasterio: 15 abr |
| Mariana Cope | 23 ene | Benedicto XVI, 21 oct 2012 | USCCB, memoria facultativa; Dicasterio: 9 ago |

Las fuentes de canonización y biografía, con sus URL específicas, están en cada ficha. Las fechas de Norteamérica/Hawái se toman del calendario propio de Estados Unidos (USCCB); no se presume que el rango diocesano de Honolulu sea el mismo. Para Roque se usa la celebración paraguaya, y se explicita la brasileña. Las dos fichas hawaianas llevan región oceania según el plan. No se duplica a Juan Diego. Para Serra se contextualiza la misión en la colonización española sin ignorar sus consecuencias indígenas.

Validación final: validador oficial sin --partial, **31 entradas, 0 errores, 14 avisos**. Uno es la excepción de fuente histórica de Francisco Solano (Dicasterio, no se localizó la bula de 1726 en vatican.va); tres corresponden a la similitud del nombre religioso de Madre Paulina con celebraciones de Teresa de Ávila, Teresa de Lisieux y el Nombre de Jesús; diez a la expresión genérica «and companions» en Roque González frente a otros grupos de mártires. Se revisaron las identidades y no son duplicados. No se cambia el validador para ocultar los avisos.

Control independiente: 31 claves únicas, sin colisiones con los cuatro trimestres ni AAO; 93 biografías, 130–169 palabras; fechas de calendario válidas; cada canonización está incluida entre las 2–5 fuentes; ninguna cita ni patronazgo sin documentación. Sin Gradle ni testDebugUnitTest: solo contenido. Las fechas de la CNBB no presuponen un rango que la página no especifica. Las entregas parciales anteriores se conservan como historial; las tareas pendientes allí enumeradas quedan completadas en este lote. Integración de SaintsFiles, UI e imágenes a cargo del coordinador y Hermes.

## Revision de contenido 4 - remates (6-dic-2026)

Base oficial 4f80886c; el catalogo aun no estaba en origin/CatholicGPT. Se recuperaron exclusivamente el JSON y el informe de la entrega 4e315b54, en la rama nueva ext/saints-world-americas-2, sin modificar UI ni archivos de otros agentes.

- M1: Mariana de Paredes, fiesta en Ecuador el 26 de mayo, corroborada por el calendario de GCatholic (secundario, https://gcatholic.org/calendar/2026/EC-es) y la agenda de la provincia ecuatoriana de los jesuitas (https://jesuitas.ec/eventos/). No se encontro el calendario nacional oficial para acreditar el rango; se declara esta limitacion. Romero: celebracion en El Salvador el 24 de marzo, documentada en Vatican News (2022) y la ficha del Dicasterio.
- M2: se mantiene 8 de diciembre (Martirologio Romano), explicitando la solemnidad de la Inmaculada. La agenda de los jesuitas ecuatorianos y el programa 2024 del Santuario Nacional de Nobol documentan la celebracion local del 9 de diciembre; se enlazan ambos. El buscador indexa el programa del santuario, aunque no se pudo abrir directamente su PDF en esta consulta. No se encontro el calendario nacional de la Conferencia Episcopal Ecuatoriana que exige el buzon para cambiar month/day. Decisión de producto resuelta por Jose: mostrarla en «También hoy» tanto el 8 como el 9 de diciembre, explicando la salvedad (véase la nota de integración siguiente).
- L1-L4: Solano, celebracion en Peru y familia franciscana (fuente oficial de los franciscanos peruanos); Betancur, celebracion en Guatemala segun la fuente diocesana ya citada; Febres Cordero, Ecuador y La Salle, con fuente del arzobispado de Cuenca para el 9 de febrero y GCatholic como contraste del rango nacional; Kateri, 14 de julio EE.UU. y 17 de abril Canada, respaldada por decreto de la conferencia episcopal canadiense. No se asigna rango universal.
- L5: retirada la URL generica USCCB que devolvia 404; se cita el formulario de misa especifico de Kateri y el decreto de Canada. La URL de Cope cuestionada en la critica aparece indexada con el formulario oficial y la memoria facultativa del 23 de enero; se conserva.
- L6-L8: paridad de Dulce (retirada la frase adicional PT), Alfonso Rodriguez en ES/EN y Afonso en PT; nombre EN de Jose de Anchieta conforme a la homilia.
- L9-L12: fechas explicitas para Dulce, Paulina, Anchieta y martires de Cunhau/Uruacu segun CNBB; Yermo: diferencia entre renuncia a cargos por enfermedad y el encargo posterior de dos iglesias; martires: se menciona la misa en Cunhau y el martirio del grupo de Uruacu el 3 de octubre, sin atribuir una circunstancia identica a los dos episodios; cierre de Mariana igualado en tres idiomas.

Validacion: 31 entradas, 0 errores, 14 avisos ya documentados (13 similitudes de nombre, 1 fuente de Solano). Control independiente: 93 biografias, 130-169 palabras, claves unicas, fechas validas, 2-5 fuentes por ficha, sin colision de IDs con los catalogos presentes. Comparacion contra la entrega anterior: se preservan orden, IDs, regiones, paises, month/day, canonizaciones, patronazgos y citas. No se ejecutan Gradle ni tests para este cambio exclusivamente editorial.


## Decisión de Jose · Santa Narcisa en ambas fechas

Jose autoriza mostrar la misma ficha `w_narcisa_de_jesus_martillo` en «También hoy» los días **8 y 9 de diciembre**, explicando la salvedad. El día 8 corresponde al Martirologio Romano y coincide con la solemnidad de la Inmaculada Concepción, que conserva su precedencia; el día 9 corresponde a la celebración local documentada en Nobol, sin afirmar que sea memoria universal ni que esté confirmada en el calendario nacional de Ecuador.

Se actualiza `observance` en ES/EN/PT-BR para expresar ambas fechas y la precedencia litúrgica. Se mantiene una sola ficha, un solo ID, las 31 entradas y `month=12, day=8` conforme al contrato actual.

**Para Codex y el coordinador (integración SAINTS-WORLD-UI):** el contrato actual permite una sola pareja month/day. La selección de «También hoy» debe incluir también la fecha adicional (12, 9) para esta misma clave, sin duplicar el objeto en la galería ni alterar el santo del día del calendario general. Si se generalizan las fechas adicionales en el modelo, coordinar el cambio de esquema y validador antes de modificar los JSON. La fila debe abrir la misma ficha ambos días y mostrar allí la observancia trilingüe completa. Pruebas de aceptación: 8 dic, Narcisa aparece una vez debajo de la Inmaculada; 9 dic, aparece una vez debajo del santo general correspondiente; otras fechas no la incluyen; la búsqueda y el catálogo mantienen una sola ficha. No se cambia el calendario litúrgico universal.

La interfaz pertenece al encargo de Codex (ext/saints-world-ui) y aún no está integrada en la base oficial 4f80886c. Este commit entrega el texto y la decisión de producto, no la implementación del filtro de fechas de Inicio. Validación editorial: 31 entradas, 0 errores, 14 avisos conocidos.
