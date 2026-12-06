# Crítica de contenido 4 · Chaty, «Santos del mundo · América y Brasil» (31 fichas)

Revisión de solo lectura de `sa/saints-world-americas.json` y `sa/REPORT.md`, contrastados con `docs/tasks/SAINTS-WORLD-PLAN.md`. No ejecuté Gradle ni edité nada.

Fuentes descargadas hoy (6-dic-2026):
- las 19 fichas de causesanti.va de las entradas nuevas (memoria litúrgica, canonización, elogio);
- las 67 URL citadas en las entradas 11 a 31: 64 responden 200;
- el calendario propio de EE. UU. de la USCCB, con los rangos según la tipografía;
- el calendario propio de Brasil de la CNBB;
- como contraste secundario, los calendarios nacionales de gcatholic.org (EC, PE, GT, MX, AR, BR, CA, CL).

## Veredicto: APROBADO CON CAMBIOS (2 M, 12 L)

## 1 · Hallazgos de la ronda 3: todos resueltos

- **Hernández y Troncatti.** RESUELTO. El `observance` dice «Celebración en Venezuela / Ecuador … (fecha del Dicasterio); no es memoria universal», en los tres idiomas.
- **Rendiles, Mama Antula y Hurtado.** RESUELTO. Los tres llevan «no es memoria universal» en ES, EN y PT.
- **Enlace de cec.org.co.** RESUELTO. `https://www.cec.org.co/…` responde 200; ya no queda `mail.`.
- **Fuentes de Mama Antula.** RESUELTO.
  - La homilía es ahora `www.vatican.va/content/francesco/it/homilies/2024/…` y responde 200.
  - Quilmes está retirado, y no queda ningún `press.vatican.va` en esa ficha.
- **Fuente de Hurtado para el 18 de agosto.** RESUELTO. Añade `iglesia.cl/795-calendario-propio-de-chile.htm`, que responde 200.
- **Biografía de Hernández.** RESUELTO.
  - Dice «En 1908 ingresó en la Cartuja de Farneta… nueve meses después regresó… por motivos de salud», en ES, EN y PT.
  - Ya no está la frase de EN y PT «ability to pay»: los tres cierres son paralelos.

## 2 · Comprobaciones globales de las 21 fichas nuevas, todas correctas

- **Canonización: papa y fecha correctos en las 21, contrastados con causesanti.va.** Mariana de Paredes (Pío XII, 9-7-1950), Narcisa (Benedicto XVI, 12-10-2008), Febres Cordero (Juan Pablo II, 21-10-1984), Macías (Pablo VI, 28-9-1975), **Solano (Benedicto XIII, 27-12-1726)**, Betancur (Juan Pablo II, 30-7-2002), Romero (Francisco, 14-10-2018), Dulce (Francisco, 13-10-2019), Galvão (Benedicto XVI, 11-5-2007), Paulina (Juan Pablo II, 19-5-2002), Cunhaú y Uruaçu (Francisco, 15-10-2017), Sánchez del Río (Francisco, 16-10-2016), Guízar (Benedicto XVI, 15-10-2006), Yermo (Juan Pablo II, 21-5-2000), Roque y compañeros (Juan Pablo II, 16-5-1988), Kateri y Cope (Benedicto XVI, 21-10-2012), Seton (Pablo VI, 14-9-1975), Serra (Francisco, 23-9-2015), Damián (Benedicto XVI, 11-10-2009).
  - **Anchieta: Francisco, 3-4-2014, canonización equipolente.** El boletín de la Sala de Prensa de esa fecha lo confirma.
- **Fechas del Dicasterio citadas en `observance`.** Las nueve coinciden con causesanti.va: Macías 16 sep, Betancur 25 abr, Galvão 23 dic, Sánchez del Río 20 nov, Guízar 6 jun, Yermo 20 sep, Kateri 17 abr, Serra 28 ago, Damián 15 abr, Cope 9 ago.
- **USCCB: fechas y rangos correctos.**
  - Seton (4 ene) y Kateri (14 jul) son memorias obligatorias, en letra redonda.
  - Serra (1 jul), Damián (10 may) y Cope (23 ene) son memorias facultativas, en cursiva.
- **CNBB: las fechas brasileñas coinciden.** Anchieta 9 jun, Paulina 9 jul, Dulce 13 ago, Cunhaú y Uruaçu 3 oct, Galvão 25 oct, Roque y compañeros 19 nov.
- **Contraste con gcatholic, secundario.**
  - Macías, 18 sep en Perú.
  - Sánchez del Río, 10 feb en México.
  - Yermo, 19 sep en México.
  - Roque, 15 nov en Paraguay (homilía del nuncio de 2026).
- **Biografías.** Fechas, lugares, congregaciones y hechos clave contrastados con el Dicasterio. No encontré errores de hecho.
  - Macías figura como hermano cooperador, y es correcto. El elogio de causesanti.va dice «Sacerdote domenicano», pero el error es de la página del Dicasterio: la ficha hace bien.
- **Citas, patronazgos y milagros.** `quote: null` y patronazgos vacíos en las 31 fichas. No hay milagros ni promesas.
- **Duplicados.** Ninguna ficha repite un santo del CRG de `saints-q1..q4`: comprobé Solano, Kateri, Seton, Serra, Damián, Macías, Betancur, Roque, Galvão, Anchieta y Romero. Tampoco repite ninguno del lote AAO.
  - Sánchez del Río no pertenece al grupo de Cristóbal Magallanes, que es de 2000; él fue beatificado en 2005.
  - Juan Diego queda excluido, como debe.
  - Pedro Claver ya está en q3 y no se repite.
  - Luis Beltrán no está en ningún lote. No es un problema.
- **Contrato de datos.**
  - Las 12 claves están en el orden del contrato en las 31 fichas.
  - Todas tienen entre 2 y 5 fuentes, y ninguna usa Wikipedia.
  - Solano no tiene la bula en vatican.va. Uso causesanti.va, «canonizzazioni/1726»: es una excepción aceptable y declarada.
  - El `source` de Anchieta está en press.vatican.va. Es aceptable, porque es la única publicación oficial de la canonización equipolente.

## 3 · Hallazgos por ficha

**M1 · `w_mariana_de_jesus_paredes.observance` y `w_oscar_romero.observance`.** Repiten el patrón que la ronda 3 corrigió en Hernández y Troncatti.
- Mariana: «Fecha del Dicasterio: 26 de mayo, en Quito (Ecuador)». «En Quito» viene del elogio del Martirologio («A Quito in Ecuador, santa Marianna…»), que indica el lugar de su muerte. No dice dónde se celebra.
- Romero: «aniversario de su martirio en El Salvador». Se lee como el lugar del martirio, no como el lugar de la celebración.
- Propuesta para Mariana: «Fiesta en Ecuador el 26 de mayo (también en el Martirologio Romano); no es memoria universal», con la fuente del calendario ecuatoriano. Según gcatholic, en Ecuador es fiesta.
- Propuesta para Romero: «Celebración en El Salvador el 24 de marzo (fecha del Dicasterio); no es memoria universal».

**M2 · `w_narcisa_de_jesus_martillo`, `month/day` 12/8 y `observance`.** El 8 de diciembre es la solemnidad de la Inmaculada Concepción.
- La ficha no dice dónde se celebra a la santa.
- Según ACI Prensa, en Ecuador se la celebra el 9 de diciembre. No encontré el calendario oficial de la CEE.
- Mínimo: «Martirologio Romano: 8 de diciembre, coincide con la solemnidad de la Inmaculada; no es memoria universal».
- Si se localiza una fuente de la CEE, usar el 9 de diciembre con «Celebración en Ecuador».
- **Decisión de producto (Jose):** en el bloque «También hoy», que Narcisa aparezca o no bajo la Inmaculada.

**L1 · `w_francisco_solano.observance`.** «Conmemoración franciscana» sugiere un rango menor y omite los países donde se le celebra.
- Según gcatholic, es fiesta en Perú el 14 de julio y memoria en Argentina el 24 de julio.
- El Dicasterio lo declara patrono de Argentina, Bolivia, Chile, Paraguay y Perú. Ese patronazgo está documentado: se puede añadir o dejar vacío.
- Propuesta: «Celebración el 14 de julio en Perú y en la familia franciscana (Martirologio Romano); no es memoria universal».

**L2 · `w_pedro_de_san_jose_betancur.observance`.** Atribuye el 24 de abril solo a la diócesis de Sololá-Chimaltenango, pero esa misma fuente dice «Hoy celebramos al Santo Hermano Pedro en Guatemala». Según gcatholic, es fiesta nacional. Propuesta: «Fiesta en Guatemala el 24 de abril».

**L3 · `w_miguel_febres_cordero.observance`.** Solo menciona a los lasallistas. Según gcatholic, en Ecuador es memoria el 9 de febrero. Conviene añadir Ecuador.

**L4 · `w_kateri_tekakwitha.observance`.** `country` incluye a Canadá, pero no se dice que allí es memoria el 17 de abril (gcatholic CA). Propuesta: «…; en Canadá, memoria el 17 de abril».

**L5 · `w_kateri_tekakwitha.sources[4]`.** `https://www.usccb.org/prayer-and-worship/liturgical-year` da 404 con curl y 403 con WebFetch. Además es genérica: hay que retirarla.
- Las otras URL de USCCB que daban 403 con curl se cargan con WebFetch (us-saints-and-blesseds) o son un bloqueo antibot.
- `…/saint-marianne-cope`, en Cope, no se pudo verificar.

**L6 · `w_dulce_dos_pobres.bio.pt`.** Paridad: el PT añade al final «sustentada pela colaboração de pessoas de diferentes origens», que no está en ES ni EN. Hay que quitarlo o añadirlo en los tres.

**L7 · `w_roque_gonzalez_y_companeros`, `bio.es/en/pt`.** Usa «Alonso Rodríguez» en los tres idiomas.
- La homilía de canonización dice «Alfonso Rodríguez».
- La CNBB dice «Afonso Rodríguez».
- En PT, al menos, conviene seguir a la CNBB.

**L8 · `w_jose_de_anchieta.name.en`.** «Joseph of Anchieta» no es el uso de vatican.va: la homilía en inglés de 2014 dice «Saint José de Anchieta». Propuesta: «José de Anchieta».

**L9 · `observance` de `w_dulce_dos_pobres`, `w_madre_paulina`, `w_jose_de_anchieta` y `w_martires_cunhau_uruacu`.** Solo dicen «Celebración incluida en el calendario propio de Brasil (CNBB)», sin fecha.
- Galvão y Roque sí la dan.
- Para que sean coherentes: «Celebración en Brasil el 13 de agosto (calendario propio, CNBB); no es memoria universal». No hace falta inventar el rango.

**L10 · `w_jose_maria_yermo_y_parres.bio`.** «Una enfermedad le llevó a asumir un ministerio más sencillo» simplifica demasiado.
- Según el Dicasterio, renunció a algunos cargos por enfermedad. Después, el nuevo obispo le confió dos iglesitas en la periferia (El Calvario y Santo Niño), y aquello fue «un duro colpo».
- Propuesta: «Tras dejar algunos cargos por enfermedad, el obispo le confió dos pequeñas iglesias de la periferia».

**L11 · `w_martires_cunhau_uruacu.bio`.** «Sufrieron persecución» es vago.
- El elogio dice que los mataron dentro de la iglesia, durante la misa: en Cunhaú el 16-7-1645 y en Uruaçu el 3-10-1645.
- Basta añadir «fueron asesinados durante la misa en Cunhaú (julio) y en Uruaçu (3 de octubre de 1645)». Así se explica también la fecha del 3 de octubre.

**L12 · `w_mariana_de_jesus_paredes.bio`, paridad menor.**
- El ES cierra con «vivir la consagración a Dios en medio del mundo», y EN y PT con «seek holiness amid ordinary society» / «buscar a santidade». Hay que unificar.
- Opcional: el Martirologio la sitúa sin matiz en la Tercera Orden franciscana. «La tradición franciscana la reconoce» es prudente, pero se podría afirmar.

**Informativo, sin cambio obligatorio.**
- Guízar: el `observance` describe con exactitud la fiesta patronal de Xalapa, que tiene fuente arquidiocesana. gcatholic MX sitúa además el 24 de octubre en el calendario mexicano; conviene confirmarlo si se quiere decir «México».
- Brochero, Teresa de los Andes y Laura Montoya: no llevan la coletilla «no es memoria universal». Nombran un calendario nacional, así que es aceptable, aunque sería más coherente añadirla.

## 4 · Cambios que pido a Chaty

- **M:** `observance` de Mariana de Paredes, Romero y Narcisa. Hay que nombrar dónde se celebra o etiquetarlo como Martirologio. En Narcisa, señalar además que coincide con la Inmaculada.
- **L:**
  - `observance` de Solano, Betancur, Febres Cordero, Kateri y las cuatro fichas brasileñas sin fecha;
  - quitar la URL 404 de Kateri;
  - paridad del PT de Dulce y del cierre de Mariana;
  - nombre de Afonso o Alfonso Rodríguez;
  - EN de Anchieta;
  - matiz de Yermo;
  - circunstancia del martirio de Cunhaú.
- **Para Jose:** si Narcisa debe aparecer en «También hoy» el 8 de diciembre, bajo la solemnidad, o el 9 si se documenta la fecha ecuatoriana.
