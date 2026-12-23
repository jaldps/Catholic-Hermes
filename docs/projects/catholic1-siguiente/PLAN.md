# Catholic1 · Plan para la siguiente gran versión (borrador)

> Borrador para Jose, 22 de diciembre de 2026. Base: Catholic1 2.7.2 (código 101). Decisiones aprobadas el 23 de diciembre. Lo hecho está en [AVANCE.md](AVANCE.md).

## Qué se revisó

- Las tres listas completas: 219 repositorios distintos y 85 enlaces web. Se abrieron 218 repositorios; `matossoaresbibliaapi` no se pudo clonar.
- De cada repositorio: licencia, última actividad, archivos y descripción. En los candidatos, además, muestras de los datos reales.
- La clasificación de cada uno está en [REPOSITORIOS.md](REPOSITORIOS.md).

## Conclusión

La app ya cubre lo que ofrece la mayoría de las listas. Lo que le falta es **unir lo que tiene**: del Evangelio al lugar, al cuadro, al canto y a la persona por la que se reza. Se proponen siete piezas y se usan datos o código de cuatro repositorios.

## Lo que propongo incorporar

| Pieza | Qué hay hoy | Qué cambia | Dónde vive | Fuente | Tamaño | Qué hay que resolver |
|---|---|---|---|---|---|---|
| Hoy en la Iglesia | Ya existe la sección, con el santo del día | Se añaden la antífona propia y el martirologio. Sigue debajo de «Mis prácticas» y «Oración del momento» | Inicio | Nuestros textos y Divinum Officium (MIT) | Medio | El martirologio es el tradicional: etiquetarlo, acreditar la traducción y corregir erratas («Diocieciano»). El portugués es europeo |
| Temas de la Biblia | Búsqueda y referencias cruzadas | 20 a 30 temas cerrados, con pasajes elegidos uno a uno | Leer → Estudio | Selección propia. bible-data (CC BY 4.0) solo sugiere | Medio | La fuente no trae deuterocanónicos y mezcla temas ajenos a la fe católica |
| Mirar para rezar | Las 20 pinturas de los misterios, como fondo | Recorrer sus detalles junto al pasaje | Leer → Estudio | Las pinturas que ya llevamos | Medio | Escribir y revisar las guías |
| Atlas bíblico | Nada parecido | Lugares con su pasaje y tres grados de certeza. Solo los viajes de Pablo llevan ruta | Leer → Estudio | bible-data y Natural Earth | Grande | De 1.247 lugares, 194 son seguros, 493 probables, 396 discutidos y 164 regiones. Usar los nombres de nuestra Biblia y añadir los deuterocanónicos |
| Ramillete espiritual | Diario y hábitos | Oraciones y obras por una persona, con tarjeta para enviar | Mi camino | Diseño propio | Medio | Decidir si entra en la copia de seguridad |
| Canto con partitura | Salve Regina y Tantum ergo, con letra leída por voz sintética | Notación, melodía guía y más piezas | Mi camino → Prácticas | exsurge-ts (MIT y OFL) y melodías de Divinum Officium | Grande | Es JavaScript: vista web o dibujo propio. Aclarar los derechos de los signos rítmicos de Solesmes |
| Latín al lado | Ya está en las oraciones de la noche | Las oraciones principales y el Rosario | Orar | Una edición latina identificada y libre, por elegir | Pequeño | prayer-collection tiene licencia propia con restricciones: sirve solo de cotejo |

Mejoras menores:
- **Confesión:** pantalla encendida e ir tachando lo ya dicho, solo en memoria.
- **Catecismo:** pequeño glosario propio.
- **Brasil:** decir la diócesis de cada municipio (Ecclesia Atlas, MIT). Faltan 244 municipios.
- **Santuarios:** enlace a la visita virtual de San Pedro.

## Primero, exactitud

1. **Biblia en portugués.** Hay 142 puntos sospechosos dentro de una frase, como «Melca. mulher» en Génesis 24, 15. La edición «corregida» de la lista tiene el mismo texto en los 35.791 versículos comparados, así que no lo arregla. Hay que cotejarlos con una edición impresa.
2. **Calendario.** El contraste de 2027 con LitCal ya se hizo (`vida-catolica/informes/C04V.md`): una sola diferencia de rango, y nuestra app acierta. Falta 2026, una segunda fuente y revisar las 123 filas sin correspondencia.

## Orden propuesto

| Fase | Contenido | Se cierra cuando |
|---|---|---|
| 0. Exactitud | Biblia PT y lo que falta del contraste del calendario | Cada diferencia está corregida o explicada |
| 1. El día | Hoy en la Iglesia y Latín al lado | Los textos tienen fuente en ES, EN y PT |
| 2. La Palabra | Temas y Mirar para rezar; después, Atlas | Cada pasaje abre en la Biblia elegida, sin conexión |
| 3. Oración y caridad | Ramillete, Confesión y Canto | Privacidad y melodías comprobadas |
| 4. Reordenar | Explorar por grupos y retoques de Santos e Historia | Cada destino aparece una sola vez por pantalla |
| 5. Grandes apuestas | Misal de 1962, Oficio, reloj de pulsera, biblioteca de los Padres | Solo con decisión de Jose |

Cada fase pasa por capturas y por un crítico independiente, y se publica solo con el sí de Jose.

## Lo que no conviene

- **Asistentes de IA y personajes bíblicos que conversan.** Ya se decidió no tenerlos, y pueden inventar doctrina.
- **Textos con derechos:** NABRE, Ave Maria, Catecismo completo, Derecho Canónico, *Camino* y el manual de Ott. Que estén en GitHub no da permiso.
- **Muro público de intenciones.** Exige servidor, moderación y proteger datos muy personales.
- **Juego diario de adivinar el libro (Bibdle).** Es un juego concreto de otra persona y no convertimos la oración en competición.
- **Lista de papas en CC0.** No tiene fechas y nuestra Historia ya cuenta más.
- **CMDDR.** Muy buen índice de documentos papales, pero su licencia no permite adaptarlo. Sirve de consulta.

## Las webs

- **Hallow, Catholic Daily y Holy Habits:** ideas de recorridos, widgets y hábitos, siempre con diseño propio.
- **Wikitólica:** enciclopedia católica en español, CC BY-SA. Buena para enlazar.
- **GCatholic y Catholic Hierarchy:** consulta de diócesis y obispos.
- **Exposición de apariciones de Carlo Acutis y visita virtual de San Pedro:** enlaces desde María y Jesús y desde Santuarios.
- **Webs de horarios de Misa:** no vi datos abiertos en misas.org, horariosmissas.pt ni orarimesse. Seguimos con lo que ya tiene Parroquias.
- **ParishSOFT, Ministry Brands y similares:** programas de gestión para parroquias. No los necesitamos.
- **mountoliveacademy.org:** hoy es una web de apuestas. No hay que enlazarla.

## Decisiones de Jose (23-dic: sí a las cuatro)

1. **¿Se admiten mapas y piezas nuevas?** El plan anterior los excluía, y `05-verificacion.md` pide que un mapa sea de dominio público o CC0. El atlas usa datos CC BY 4.0. Recomiendo admitir esa excepción, con los créditos de Christian Pure y OpenBible.info a la vista.
2. **¿Cuánta forma tradicional?** El martirologio disponible sigue el calendario antiguo. Recomiendo mostrarlo con esa etiqueta y dejar el Misal de 1962 y el Oficio para después.
3. **¿Se reordena Explorar?** Se mantienen las cinco pestañas y todos los destinos. «Conocer la fe»: Catecismo, Doctrina, 101 preguntas y Planes de lectura. «Vida de la Iglesia»: Santos, María y Jesús, Historia, y Órdenes y oficios. Después, «Iglesia cerca de ti» (Parroquias, Calendario y santuarios, Noticias) y Ajustes, como hoy. Los accesos restantes conservan su sitio.
4. **¿Por dónde empezar?** Recomiendo la fase 0 y «Hoy en la Iglesia».

## Límites

- Las pantallas son maquetas, no la app funcionando.
- La licencia de un repositorio no acredita por sí sola los textos que contiene. Cada traducción y partitura se comprueba antes de incluirla.
- Las webs se revisaron por su portada o su ficha. No se usaron las apps móviles, y algunas webs no respondieron.
- No hay maquetas en inglés, portugués, horizontal ni con letra grande.

## Crítica independiente

Un crítico de solo lectura encontró 19 puntos en la primera versión. Lo principal, ya corregido: Inicio quitaba «Mis prácticas» de arriba, la licencia del latín estaba mal, el atlas inventaba un recorrido, los números tapaban el cuadro, Temas necesitaba más filtro y el martirologio no llevaba su etiqueta. También se corrigieron los controles del ramillete, la partitura de noche, los tamaños, la barra inferior y las piezas que se presentaban como nuevas sin serlo del todo. La versión corregida no ha pasado una segunda crítica. Las maquetas están en `renders/`.
