# Remates de la revisión 1 · Codex

Base `48515453` de `CatholicGPT`. Entrega en `ext/fix-remates-codex`.

## Revisión 1 · Oraciones (5–11)

- Salve y Ángel de Dios en español siguen el Compendio, apéndice A. El Regina Caeli sigue la misma edición y corrige la errata «gozos eterno» a «gozos eternos». [Compendio ES](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_sp.html#A).
- El Credo niceno conserva su versión devocional propia en inglés con «begotten, not made». En portugués se corrigieron la primera persona singular y las frases «consubstancial ao Pai» y «padeceu e foi sepultado», siguiendo el Compendio. [Compendio PT](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_po.html).
- La ficha de la Divina Misericordia vuelve a mencionar la canonización, la naturaleza de la revelación privada (§67) y que Dios no queda obligado por una fórmula. Conserva una referencia al decreto de 2002. [Homilía de canonización](https://www.vatican.va/content/john-paul-ii/es/homilies/2000/documents/hf_jp-ii_hom_20000430_faustina.html) · [Catecismo, §§65–67](https://www.vatican.va/archive/catechism_sp/p1s1c2a1_sp.html).
- Teresita identifica las 24 invocaciones como parte del formulario completo del tríptico, corrige la atribución de la traducción y anota el voseo en español. El lector incluye los 24 Glorias y la súplica final. [Tríptico, pág. 2](https://santafaz.org.ar/wp-content/uploads/2022/07/Trii%CC%80ptico-Santa-Teresita-5.pdf).
- Aguinaldos muestra «Songs of Joy» en los nueve días en inglés, y tiene título, patrono y descripción localizados en el índice. La comprobación de los JSON confirmó las nueve entradas y una sola referencia al decreto en la ficha de la Misericordia. El validador de coronillas verificó la ficha de Teresita y su imagen.

## Revisión 1 · FIX-4, contenido (20–22)

- El §796 se presenta en la guía de la Coronilla como promesa relativa a la novena de coronillas, del Viernes Santo al sábado anterior a la Fiesta. Las nueve intenciones conservan sus referencias a los §§1209–1229 y tienen su propio encabezado accesible. [Diario, §796](https://www.faustyna.pl/zmbm/konkordancja-do-dzienniczka-sw-siostry-faustyny/?diary=796).
- La ficha y la guía usan «iglesia u oratorio». La guía recoge las dos formas previstas para quienes tienen justa causa para no acudir, y su enlace abre el decreto con un icono de enlace externo. [Penitenciaría Apostólica, 29 de junio de 2002](https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_sp.html).
- La edad del ayuno se expresa hasta cumplir 59, y el aviso distingue las circunstancias de salud o necesidad y la posibilidad de dispensa. El validador de avisos terminó con `0 errores · 0 avisos`. [CIC, cc. 1245 y 1252](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann1244-1253_en.html) · [USCCB, condiciones de salud](https://www.usccb.org/prayer-and-worship/liturgical-year-and-calendar/lent/catholic-information-on-lenten-fast-and-abstinence).

## Revisión 1 · Santos AAO (16–19)

- La tercera fuente de Alfonsa apunta a su propia ficha. La biografía de Pedro To Rot especifica en los tres idiomas que fue asesinado en prisión con una inyección letal. [Alfonsa](https://www.causesanti.va/it/santi-e-beati/alfonsa-dell-immacolata-concezione.html) · [Pedro To Rot](https://www.causesanti.va/it/santi-e-beati/pietro-to-rot.html).
- Allamano y Villeneuve conservan la clasificación africana por las misiones a las que enviaron personalmente a sus institutos en vida. La biografía explica el vínculo regional y dónde vivió cada fundador. Para las hermanas de Castres se usa la llegada a Gabón en 1849, documentada por sus sucesoras allí. El resumen del Dicasterio habla del envío al año siguiente del de 1847. La ficha se refiere ahora a la llegada y evita confundir las dos fechas. [Allamano](https://www.causesanti.va/it/santi-e-beati/giuseppe-allamano.html) · [Villeneuve](https://www.causesanti.va/it/santi-e-beati/jeanne-emilie-de-villeneuve.html) · [Congregación en Gabón](https://cosmag.ga/histoire/).
- Baouardy conserva el 26 de agosto como fiesta local de Belén e identifica por separado el 25 del calendario propio de los Carmelitas Descalzos. [Patriarcado Latino de Jerusalén](https://www.lpj.org/index.php/en/news/feast-of-st-mary-of-jesus-crucified-bethlehem-2026) · [Calendario carmelita](https://ocdfriarsvocation.org/about-us/discalced-carmelite-proper-calendar/august/).
- El validador de Santos del mundo devolvió `25 entries, 0 errors, 1 warnings`. El aviso compara el título religioso de Alfonsa con la solemnidad de la Inmaculada Concepción. Son dos entradas distintas.

## Revisión 1 · Interfaz A y B

- A1. «CEC» identifica el Catecismo en español. «CIC» se reserva para el Código de Derecho Canónico. Los encabezados y las referencias compartidas del Catecismo usan CEC, CCC y CIC según el idioma. Se actualizaron los textos y los validadores de Confesión y Profundizar. Las búsquedas del Catecismo conservan sus formas de entrada anteriores.
- A2, A3, A6 y A7. Confesión comparte el selector y las tres secciones entre orientaciones. La acción «Terminar y borrar» queda fija cuando hay una lista o notas y el diálogo confirma con «Borrar lista». El estado vacío aparece antes de la tarjeta de privacidad. Las cabeceras de Confesión, Recordatorios, Primeros pasos y Santos usan el nivel de pantalla hija. Santos abre en el mes en curso. Al empezar a buscar se muestran coincidencias de todo el calendario.
- A4 y A5. El diálogo de copia de seguridad usa `SecureWindow`. Las dos fuentes de Primeros pasos usan el mismo botón de enlace, y el Código indica «(PDF)» en portugués.
- A8–A12. Rosario y Coronilla usan formato 16:9 cuando Orar va en una columna. Las pruebas de navegación abren Misa con la fila actual de Inicio. Planes acompaña a Santos en «Descubre» cuando el número de fichas es impar. En Versiones de noche, la edición activa usa la superficie `sunken`. Explorar muestra «Tu perfil», «Your profile» y «Seu perfil».
- B1. El dock usa el mismo tamaño para todas las etiquetas, con un mínimo de 11 sp. Por indicación de Jose, las etiquetas permanecen en una sola línea, con «Path» y «Rota». Cuando se alcanza el mínimo se reparte el ancho según el texto y se mantiene el área táctil. Si una combinación extrema de ancho y escala supera incluso ese espacio, se usa elipsis visual con la etiqueta accesible completa.
- B2–B6. Los viernes se eligen mediante tres botones de opción, con «Sin aviso los viernes». La Misa identifica en inglés el calendario del país y avisa si la API cae y se usan lecturas de Vatican News. Las guías de Misericordia incorporan el título de intenciones y el enlace con icono externo. Inicio recibe de MainApp la práctica local del viernes.
- Los validadores de Confesión, las 101 preguntas y los 34 detalles de oraciones terminaron con cero errores y cero avisos. El catálogo de oraciones adicionales tiene cero errores y diez avisos preexistentes de longitudes o textos latinos compartidos.

## Comprobación final

- Kotlin de producción y de tests compiló. Pasaron 54 pruebas dirigidas contando la repetición del caso corregido de copia de seguridad. Incluyen Confesión en horizontal a 891 × 411 dp, el estado vacío a 360 dp y 130 %, las radios de los viernes, la caída de la API de Misa y el recorrido de navegación Catholic1. La hoja de copia de seguridad usa `SecureWindow` y declara su propia política de ventana segura. La prueba comprobó `FLAG_SECURE` en el diálogo abierto.
- La matriz del dock verificó 18 configuraciones. En todos los casos, las cinco etiquetas completas caben en una línea, usan el mismo tamaño y respetan el mínimo de 11 sp. La lámina muestra cinco vistas a 360 dp y 130 % en ES, EN y PT, dos de ellas con «Explorar» seleccionada. Las capturas y la verificación de interfaz se hicieron en el arnés de Android. [Lámina del dock](fix-remates-shots/dock-360.webp).

## Revisión 2 · Contenido

- «Salve» usa el título breve. La Salve y el Regina Caeli citan en español el apéndice A. El Credo sigue las fórmulas indicadas para español y portugués, con adaptación devocional declarada en portugués. [Compendio ES](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_sp.html) · [Compendio PT](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_po.html).
- La hoja de información de Teresita ya muestra la nota del tríptico en español, inglés y portugués. Aguinaldos muestra «Navidad» en el patrono español y «Alegrias» en los nueve días en portugués.
- La referencia al Diario §§1209–1229 acompaña la novena de intenciones. La promesa del §796 sigue identificada con la novena de coronillas. [Diario, §1209](https://www.faustyna.pl/zmbm/konkordancja-do-dzienniczka-sw-siostry-faustyny/?diary=1209).
- Tras integrar CatholicGPT, se conservaron la restauración del día 8 de la novena 012 y sus enlaces de referencia. Se actualizaron las huellas de 012 y 222 por sus cambios editoriales. Los validadores de detalles de oraciones y de Teresita (incluida su imagen) dieron cero errores.

## Revisión 2 · Interfaz

- El icono externo mide 18 dp y deja 8 dp respecto a la etiqueta. El enlace del decreto anuncia «Se abre en el navegador» mediante su semántica accesible, localizada en los tres idiomas. Una prueba comprueba el anuncio en la hoja de la novena.
- El dock reserva 8 dp a cada lado de la etiqueta y reparte espacio entre pestañas cuando hace falta. La matriz de 18 configuraciones verifica un tamaño uniforme de al menos 11 sp, una línea completa y margen a ambos lados. Conserva «Path» y «Rota» por indicación de Jose. [Capturas del dock a 360 dp y 130 %](fix-remates-shots/dock-r2.webp).
- En Orar, el velo sigue la altura del título y del subtítulo de cada tarjeta guiada. La captura a 360 dp y 130 % deja el título de la Coronilla sobre una superficie oscura aun donde la pintura es clara. [Captura de Orar](fix-remates-shots/orar-r2.webp).
- Compilar Kotlin y las comprobaciones dirigidas de referencias, avisos, integridad de las 262 novenas, guía de la Misericordia, dock y Orar pasaron en el arnés de Android.
