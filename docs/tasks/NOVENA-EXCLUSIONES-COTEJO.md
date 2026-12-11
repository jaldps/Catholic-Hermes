# Cotejo de fuentes: novenas 012, 262, 263, 267, 268, 269, 271, 276 (es/en/pt)

Fecha: 2026-12-11. Solo lectura. Cuerpos leídos de `origin/CatholicGPT:app/src/main/assets/novenas/NNN.json`.
Procedencia: está en `provenance/new-c.json` (262, 263, 267, 268), `new-d.json` (269, 271, 276) y `p1.json` (012). No existen `provenance/NNN.json`.
Metodo: descarga de la fuente (curl/WebFetch no hizo falta; HTML/PDF/OCR obtenidos por curl) y comparacion palabra a palabra con difflib (normalizado: minusculas, sin puntuacion ni guiones de renglon). Textos de trabajo en `.../scratchpad/src/` y `.../scratchpad/b/`.
Leyenda: CE = cotejo_exacto; CDM = cotejo_con_diferencias_menores; DEF = defecto; FNA = fuente_no_accesible; FNI = fuente_no_identificada.

## Resumen

| ID | Novena | es | en | pt | Notas clave |
|---|---|---|---|---|---|
| 012 | Virgen de la Revelacion | FNI/traduccion no declarada | CDM (vs. fuente intermedia) | traduccion no declarada | EN calcado de catholicnovenaapp.com (© Intercede); origen primario probable mdrevelation.org; `meditation` = `prayer` duplicado |
| 262 | Pilar | CE | CE (muestra) | CE (muestra) | omision pastoral declarada (obsequio dia 9) |
| 263 | San Ramon Nonato | CDM | CDM | CDM | antifona/colecta latina: ES es traduccion no declarada como tal |
| 267 | Aparecida | DEF (oracion Espiritu Santo) | DEF | DEF | PT: dia 4 "tmepo" (fuente "tempo"); oracion al Espiritu Santo reemplazada |
| 268 | Lujan | CE | CE (muestra) | CE (muestra) | omisiones declaradas; sin reserva de derechos en el PDF |
| 269 | Coromoto | CE | CE (muestra) | CDM ("alumbreis") | © EWTN en pagina |
| 271 | Senor de los Milagros | CE | CE (muestra) | CE (muestra) | © EWTN en pagina |
| 276 | Jose Gregorio Hernandez | DEF menor | DEF menor | DEF menor | dia 1 sin cierre "Te lo pedimos... Amen"; rubrica sin "Gloria" en dias 2-9 |

---

## 012 Maria, Virgen de la Revelacion (Tre Fontane)

Procedencia registrada (p1.json): "Novena moderna de autor desconocido; basada en las apariciones de 1947". Fuentes listadas: solo Vicariato, DDF, CEC. No registra edicion ni traduccion.
Estructura del JSON: 9 dias, `theme` "Dia N", `scripture` vacio, `meditation` **identico** a `prayer` en los tres idiomas (campo duplicado; el contenido completo -- invocacion, meditacion, ensenanza de la Iglesia, suplica -- esta en ambos).

Candidatos de fuente (con URL):
1. https://catholicnovenaapp.com/novenas/mary-the-virgin-of-revelation-novena/ -- pie de pagina "© 2017-2026 Intercede - The Catholic Novena App" (cna.txt linea 396). Es el mismo dominio que el `imageUrl` de las novenas del indice (`catholicnovenaapp.com/assets/images/...`).
2. Origen primario probable: Missionaries of Divine Revelation (Roma), https://www.mdrevelation.org/nine-days-with-mary-virgin-of-revelation/ (indice) y paginas por dia, p. ej. https://www.mdrevelation.org/day-1-never-stop-saying-the-holy-rosary-i-am-always-with-you-to-help-you/ . Las paginas llevan "Nihil obstat + Bishop Ilario"; no encontre aviso de derechos en el HTML extraido (no es prueba de ausencia).
Autoria: no la decido; la evidencia indica que el EN del JSON es copia de (1), y (1) reproduce con retoques el texto de (2).

| Idioma | Estado | Evidencia | Accion propuesta |
|---|---|---|---|
| en | cotejo_con_diferencias_menores (vs. fuente 1: exacto) | Los 9 dias del JSON EN cubren 100% de las palabras de catholicnovenaapp.com (coverage 1.0 dias 1-7 y 9; 0.98 dia 8, donde el JSON sustituye la cita del CEC por el enlace oficial vatican.va). Respecto a mdrevelation.org hay retoques: dia 2 "CCC 969" (MDR: "696"), "they/the", "marvelously/marvellously"; dia 4 "invitation" (MDR "invite"); dia 5 "Haurietis" (MDR "Harietis"); dia 8 "insurmountable which" (MDR "surmountable and therefore this"). La suplica del JSON ("so close to the Divine Trinity... even from this valley of tears") coincide con (1) y no con la pagina del dia de MDR ("you who are in the Divine Trinity... by this soil of Sin" en ?p=1723). | Declarar en `origin`/`sources`: texto tomado de catholicnovenaapp.com (cuyo aviso es © Intercede), derivado de mdrevelation.org; **decision de derechos pendiente del propietario** (no hay licencia abierta verificada). |
| es | fuente_no_identificada | Busque la meditacion en ES ("Como toda buena Madre", "recen el Rosario") y no hay edicion en español localizable. El ES lee como traduccion fiel del EN (dia 2 y 5 comparados: "Un manto puede proteger... tormentas furiosas", "El Sagrado Corazon de Jesus arde de amor por los hombres", cf. CEC 969). | Declarar "ES: traduccion propia fiel del ingles". |
| pt | fuente_no_identificada | Igual que ES; dia 2 y 5 fieles al EN. Mezcla de registro (pt-pt "criancinhas", "sublinhar", "pormenores" con pt-br "nos convida"). | Declarar traduccion propia; unificar registro (revision linguistica menor). |

Defectos / observaciones:
- `meditation` duplica `prayer` (3 idiomas, 9 dias): revisar como lo pinta la app; propuesta: dejar `meditation` vacio o limitarlo al parrafo de "Meditacion".
- Se pierden dos elementos de la fuente primaria: la frase de la Virgen que titula cada dia ("Never stop saying the Holy Rosary...", etc.) y la cita biblica (p. ej. Lc 18,1). `theme` y `scripture` quedan vacios. Propuesta: restituirlos desde MDR (decision editorial; son parte de la fuente).
- Aparece "Nihil obstat / Bishop Ilario" copiado de la fuente; no se verifico quien es ni la vigencia. Mantenerlo como "segun la fuente" o retirarlo.
- Duplicado tipografico: dias 1-9 abren con "En el nombre del Padre... Amen." y cierran igual (fiel a la fuente).

---

## 262 Virgen del Pilar

Fuente declarada: *Devota novena di Nostra Signora del Pilar di Saragozza*, Napoles, G. Nobile, 1855, pp. 19-52 (italiano/latin, dominio publico). URL: https://archive.org/details/bub_gb_VN7wZpxiFH0C ; texto OCR obtenido de https://archive.org/download/bub_gb_VN7wZpxiFH0C/bub_gb_VN7wZpxiFH0C_djvu.txt . ES/EN/PT = traducciones propias declaradas.

| Idioma | Estado | Evidencia | Accion |
|---|---|---|---|
| es | cotejo_exacto (traduccion fiel) | 9 dias presentes y en orden (PRIMO..NONO GIORNO; el OCR localiza "SECONDO GIORNO" l.727 ... "NONO GIORNO" l.1459). Dia 1: it. "per quella potenza colla quale faceste recare dagli Angeli in Saragozza la colonna prodigiosa" = es "por aquel poder con el cual hiciste llevar por los angeles a Zaragoza la columna prodigiosa"; dia 9: it. "inebriate verso di me il vostro pietosissimo cuore versando su di me le vostre dolci influenze" = es "embriaga en mi favor tu piadosisimo corazon, derramando sobre mi tus dulces influencias". Obsequios dias 1-8 coinciden uno a uno con "OSSEQUIO" del impreso (limosna "parte del vitto ordinario", "mortificazione della vista... proporzionato alla persona", etc.). | Sin accion. |
| es (omision) | conforme | Obsequio del dia 9 del impreso: "Mortificate il senso del tatto con una disciplina, ancorche per breve tempo, o con altra proporzionata mortificazione corporale". El JSON dia 9 deja `intentionGuidance` vacio: omision correcta y declarada en `origin` (p. 49). | Verificar que `pastoralNote` este presente (esta en la procedencia). |
| en | cotejo_exacto (muestra dias 1 y 9; traduccion fiel de ES) | Dia 1: "Consider the most holy Virgin as higher than the choir of angels"; "Offering: in honor of Mary most holy... pray the Hail Mary whenever the clock strikes." | Sin accion. |
| pt | cotejo_exacto (muestra dia 1) | "Considera-se a santissima Virgem superior ao coro dos anjos"; "Obsequio: ... rezar a Ave-Maria sempre que o relogio tocar". | Sin accion. |

Notas: el dia 2 anade, fiel al impreso, "Quien no sabe leer podra hacer la novena rezando las oraciones particulares que su prudente confesor crea convenientes". Letanias y antifona "Sub tuum praesidium" presentes. Sin aviso de derechos (dominio publico, edicion de 1855).

---

## 263 San Ramon Nonato

Fuente declarada: *Novena del glorioso San Ramon No Nacido*, Mexico, Herederos de Joseph de Jauregui, 1780. Wellcome b29296043, Public Domain Mark. https://archive.org/details/b29296043 (OCR: https://archive.org/download/b29296043/b29296043_djvu.txt). ES = transcripcion normalizada; EN/PT = traducciones propias.

| Idioma | Estado | Evidencia | Accion |
|---|---|---|---|
| es | cotejo_con_diferencias_menores | 9 dias en orden. Dia 1 "Dios, y Senor mio: Yo os doy infinitas gracias..." identico al OCR (l.206 ss.). Dias 2-9 (oraciones propias) coinciden con el OCR salvo ruido del OCR: p. ej. dia 4 OCR "confejo de mis Padres espirituales" (singular) vs JSON "consejos de mis Padres espirituales" (plural); dia 8 "a mi possible" = OCR "i pofiible". La "Oracion para todos los dias", gozos ("Veinte y quatro mil... Milagros solo en dos anos") y rubricas estan en la fuente. | Verificar contra la imagen la variante "consejo/consejos" (dia 4). |
| es (antifona y colecta) | DEF menor de declaracion | En el impreso de 1780 la Antifona ("O beatum Raymundum...") y la colecta ("Deus qui in liberandis fidelibus tuis...") van en **latin** (OCR l.410-433). El ES del JSON es una traduccion espanola moderna ("Oh bienaventurado Ramon, que amo a Cristo con todas sus entranas...") pero `origin` dice "ES: transcripcion ... EN/PT: traducciones ... incluido el cierre latino". | Declarar que el cierre ES tambien es traduccion propia (o conservar el latin en ES). |
| es (estructura) | conforme | Las "Oraciones para todos los dias" y los gozos se repiten en cada dia donde el impreso solo remite ("y lo demas como el primer dia"); expansion de rubrica, sin texto anadido. Meditacion = 4a advertencia ("Leer algun Capitulo...") declarada. | Sin accion. |
| en | cotejo_con_diferencias_menores | Muestra dias 4 y 9, antifona: fieles ("grant me perfect and complete obedience"; "Eternal and almighty God... today is the last day"). | Sin accion. |
| pt | cotejo_con_diferencias_menores | Dias 4, 9 y antifona fieles ("Deus e Senhor meu, ofereco-vos os meritos da santa obediencia"). | Sin accion. |

Nota pastoral: en el dia 9 y en los gozos se conservan "martyrios, palos, azotes" y los "24 mil milagros"; declarado en `origin`. La advertencia del impreso que menciona "ayunar" no se reproduce (no esta en el cuerpo).

---

## 267 Nuestra Senora Aparecida

Fuente declarada: PDF "Novena a Nossa Senhora Aparecida", Quem Reza Se Salva (oct. 2022): https://quemrezasesalva.com.br/wp-content/uploads/2022/10/NOVENA-A-NOSSA-SENHORA-APARECIDA.pdf (texto extraido con pdftotext). PT = transcripcion; ES/EN = traduccion propia.
Derechos: el PDF no trae aviso de copyright; solo publicidad del "Devocionario Quem Reza Se Salva" (https://www.salvemariasalvejose.com.br/devocionario-quem-reza-se-salva). Fuente comercial sin licencia explicita.

| Idioma | Estado | Evidencia | Accion |
|---|---|---|---|
| pt | defecto | (a) Los 9 dias, la "Oracao para todos os dias" y la jaculatoria coinciden con el PDF (difflib por dia: ratio 1.0 en dias 1,2,5,6,7; diferencias solo por la rubrica "Pai Nosso, Ave-Maria, Gloria" movida al final). (b) **Dia 4: "ao mesmo tmepo"** en el JSON; el PDF dice "ao mesmo tempo" (l.74). Contradice la declaracion "conserva las erratas impresas" (la errata no existe en la fuente). (c) **Oracion al Espiritu Santo reemplazada:** el JSON (`days[0].prayer.pt`) trae "Vinde Espirito Santo, enchei os coracoes dos vossos fieis... Oremos: O Deus que instruistes..." (Veni Sancte Spiritus estandar). El PDF trae otra: "O Espirito Santo, Espirito de amor e de verdade, autor da santificacao das nossas almas, eu Vos adoro como o principio de minha felicidade eterna..." No coincide, y la fuente declarada no contiene la oracion del JSON. (d) El rotulo "Jaculatoria (ao final todos os dias)" no existe en la fuente (el PDF lo titula "ORACAO FINAL"). | Corregir "tmepo"->"tempo". Sustituir la oracion al Espiritu Santo por la del PDF (o declarar su origen y fuente). Rotulo: usar "Oracao final" (o declarar). |
| es | defecto | Misma oracion al Espiritu Santo sustituida ("Ven, Espiritu Santo, llena los corazones de tus fieles..."). Dias 1 y 5 fieles al PT ("Aqui estoy a tus santisimos pies, oh Virgen Inmaculada"; "luna resplandeciente de pureza"). | Alinear con la correccion del PT. |
| en | defecto | Igual; dias 1 y 5 fieles al PT. | Alinear. |

Nota: la errata "Imaculada Conceicao causasse..." (dia 6) y "tradicoes" (dia 3) estan conservadas como en el PDF; las fieles a la fuente.

---

## 268 Nuestra Senora de Lujan

Fuente declarada: IVE, *Sagrada novena de la Purisima Concepcion de Nuestra Senora de Lujan*, nuestrocarisma.org, 29-IV-2021, pp. 7-29: https://nuestrocarisma.org/wp-content/uploads/2021/04/APRIL-29-Novena-a-la-Virgen-de-Lujan-compressed.pdf (pdftotext). Texto de Maqueda 1812; ES = transcripcion; EN/PT = traducciones.
Derechos: no hay aviso de copyright ni "derechos reservados" en el PDF (busque "derechos", "(c)", "copyright", "reserv"). Coincide con la procedencia (sin linea "Derechos").

| Idioma | Estado | Evidencia | Accion |
|---|---|---|---|
| es | cotejo_exacto | Los 9 dias (DIA PRIMERO..NOVENO, l.129-750) en orden. Parrafos propios de cada dia (oracion del dia y "Oracion") cobertura >= 0.97 en los 9 (la diferencia son numeros de nota y numeracion de pagina). Oracion comun, Acto de contricion y Oracion a la Virgen (l.76-128): cobertura 1.0. Letanias lauretanas, antifona y oracion final: cobertura 1.0 en dias 1 y 9. Dia 1: "Inmaculada Virgen Maria, espejo cristalino que nunca pudo empanar la antigua serpiente..." identico. Intenciones (`intentionGuidance`) = encabezado de intencion del IVE ("Por la santificacion de todos los miembros del Instituto del Verbo Encarnado"). Omisiones declaradas: citas de Constituciones/Directorios y notas; letanias alternativas. Rubrica "Aqui se reza un Padre nuestro..." expandida en dias 2-9 (en la fuente "Aqui se reza un Padre nuestro, un Ave Maria y un Gloria..."), declarado. | Sin accion. |
| en | cotejo_exacto (muestra dias 5 y 9) | `theme` "Tower of David", "Morning star"; intenciones y rubrica fieles. | Sin accion. |
| pt | cotejo_exacto (muestra dias 5 y 9) | "Torre de Davi", "Estrela da manha"; rubrica fiel. | Sin accion. |

Observacion: el JSON ES incluye el bloque comun (acto de contricion y oracion a la Virgen) dentro de cada dia (en la fuente es un bloque unico "para todos los dias"); no es defecto, pero es redundancia deliberada.

---

## 269 Nuestra Senora de Coromoto

Fuente declarada: EWTN https://www.ewtn.com/es/oracion/novena-a-nuestra-senora-de-coromoto . HTML obtenido por curl (200, 336 KB; el texto de la novena viene en el HTML estatico, no requiere JS). Pagina: "Escrito por Desconocido".
Derechos en la pagina: "© 2026 EWTN Inc. Todos los derechos reservados." (plantilla de sitio; no hay aviso especifico de la oracion). La procedencia ya declara esa linea.

| Idioma | Estado | Evidencia | Accion |
|---|---|---|---|
| es | cotejo_exacto | 9 dias; cada dia del JSON empareja con su bloque "Dia N" de la pagina (SequenceMatcher: 0.998-0.999 con el bloque correcto, 0.73-0.83 con los demas; dia 9: 0.97 por el recorte de ventana); cobertura global 1.0 en los 9. Erratas de la fuente conservadas: "Acto de Contición", "de nuestro enemigos", "malas ocasione". `meditation`, `theme`, `scripture` vacios (declarado). | Sin accion. |
| en | cotejo_exacto (muestra dia 3) | "Conclude with a crown of twelve Hail Marys to the Divine Queen who appeared on earth..." = "Termina con una corona de doce Ave Marias...". | Sin accion. |
| pt | cotejo_con_diferencias_menores | Dia 3: "suplicando-vos fortaleçais a nossa memória ..., alumbreis o nosso entendimento": **"alumbreis"** no es portugues (calco del es "alumbres"); deberia ser "alumieis"/"ilumineis". Resto fiel. | Corregir "alumbreis" (y revisar el resto de dias por calcos similares). |

---

## 271 Senor de los Milagros

Fuente declarada: EWTN https://www.ewtn.com/es/oracion/novena-al-senor-de-los-milagros (HTML estatico, 343 KB). Derechos en la pagina: "© 2026 EWTN Inc. Todos los derechos reservados." (ya declarado).

| Idioma | Estado | Evidencia | Accion |
|---|---|---|---|
| es | cotejo_exacto | 9 dias, cada uno empareja con su bloque (0.999 con el correcto; 0.65-0.76 con los otros); cobertura 1.0; dia 5 incluye "Medítese y pídase lo que se desea... 5 Padrenuestros... cinco Llagas" y "Aplaca Señor tu ira, Tu justicia y tu rigor, Por tu Santísima Madre, ¡Misericordia Señor!" tal cual. | Sin accion. |
| en | cotejo_exacto (muestra dia 5) | "Meditate and ask for what you wish to obtain... five Wounds of the Lord"; "Appease, O Lord, your anger..." | Sin accion. |
| pt | cotejo_exacto (muestra dia 5) | "Medite-se e peça-se...", "Aplaca, Senhor, a tua ira... tende misericórdia, Senhor!" (mezcla leve tu/vos, estilistico). | Sin accion. |

---

## 276 San Jose Gregorio Hernandez

Fuente declarada: https://www.josegregorio.org/el-hombre-de-dios/novena-y-oraciones (Google Sites). La procedencia dice "pagina cargada con JavaScript, transcrita desde el navegador". Con curl el HTML (190 KB) **ya contiene el texto completo** de la novena (seccion "NOVENA PARA OBTENER FAVORES POR INTERCESION DEL SIERVO DE DIOS", "ORACION PARA TODOS LOS DIAS", "DIA PRIMERO..NOVENO"), de modo que el cotejo fue posible. Derechos: no hay aviso de copyright ni "derechos" en la pagina.

| Idioma | Estado | Evidencia | Accion |
|---|---|---|---|
| es | defecto menor | 9 dias y orden correctos; cada dia = oracion comun + oracion del dia, ratio 0.984-0.996. Diferencias reales: (1) **Dia 1 omite el cierre** "Te lo pedimos por los meritos de Jesucristo Nuestro Senor. Amen." que la fuente trae al final de la oracion del dia 1 (justo antes de la rubrica); en los dias 2-9 si esta. (2) **Rubrica final:** fuente "(Padre Nuestro, Ave Maria y Gloria)" en dias 2-9; el JSON dice "(Padre Nuestro y Ave Maria)" (sin "Gloria") en todos; la fuente del dia 1 solo trae "(Padre Nuestro y Ave Maria)". Titulos "Siervo de Dios" conservados. Omisiones declaradas (otras oraciones, entronizacion, poemas) correctas. | Anadir el cierre del dia 1; restituir "Gloria" en la rubrica de los dias 2-9. |
| en | defecto menor (hereda) | Muestra dia 4: "We ask this through the merits of Jesus Christ our Lord." Fiel; falta el "Gloria" en la rubrica igual que el ES. | Alinear. |
| pt | defecto menor (hereda) | Muestra dia 4: "Vo-lo pedimos pelos meritos de Jesus Cristo Nosso Senhor." Fiel. | Alinear. |

---

## Hallazgos transversales
1. Derechos: las unicas reservas expresas halladas son EWTN (269, 271: "© 2026 EWTN Inc. Todos los derechos reservados.", ya recogidas en procedencia) y catholicnovenaapp.com (012: "© 2017-2026 Intercede - The Catholic Novena App", **no recogida**). 267 es de un sitio comercial sin aviso (PDF); 268 y 276 sin aviso; 262/263 dominio publico.
2. 012 es el unico caso donde el texto no esta declarado como copia de una edicion identificable; el EN coincide palabra por palabra con catholicnovenaapp.com.
3. No se intento verificar la imagen de los facsimiles (262, 263): el cotejo de 263 usa el OCR de archive.org (ruido de "s larga"); las coincidencias se juzgaron sobre el OCR, no sobre el escaneo.
4. Limite: traducciones EN/PT solo con muestra (dias indicados); no se comparo cada dia.
