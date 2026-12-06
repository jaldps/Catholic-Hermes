# Crítica de contenido 2: remates de la revisión 1

Rama revisada: `integ/fixes2` (`45c3fdc2`), comparada con `origin/CatholicGPT`. No ejecuté Gradle ni edité nada.

Cotejé palabra por palabra con vatican.va, descargado hoy:
- el Compendio, apéndice A, en ES y PT;
- el Catecismo 2697 en ES, EN y PT.

Los hashes de `012.json` y `222.json` coinciden con `novena-body-hashes.json`.

## Veredictos

| Entrega | Veredicto |
|---|---|
| 1 · Codex, `ext/fix-remates-codex` | APROBADO CON CAMBIOS (todos L) |
| 2 · Chaty, `ext/fix-b2` | APROBADO |
| 3 · Coordinador, novena 012, día 8 | APROBADO CON CAMBIOS (1 M, 2 L) |

## 1 · Codex

**5. Salve ES: RESUELTO.** `PrayerAndNovenaData.kt:576` coincide literalmente con el Compendio ES, desde «Dios te salve, Reina y Madre…» hasta «¡Oh, clementísima, oh piadosa, oh dulce Virgen María!».
- **NUEVO, L.** El título ES sigue siendo «Salve, Reina del Cielo» (`:573`). Choca con el texto y con el Regina Caeli, que se titula «Reina del Cielo» (`:564`). Propuesta: «Salve» o «La Salve».
- **L.** `details-a.json` (`salve_regina.source`) no cita el Compendio, que es la edición que ahora se sigue.

**6. Ángel de Dios ES: RESUELTO.** `:690` coincide literalmente con el Compendio («pues la bondad divina me ha encomendado a ti… defiéndeme y gobiérname»), y la fuente declarada es el Compendio.

**7. Divina Misericordia, `provenance/p1.json`: RESUELTO.**
- `:130-132`: el `approval` abre con la canonización y «revelación privada… no obligan a creer (CEC 67)». Las siglas son correctas por idioma: CCC 67 en EN y CIC 67 en PT.
- `:152-154`: repuesto «Dios no queda obligado por una fórmula».
- La fuente del decreto aparece una sola vez (`:170`), y se unificó «iglesia u oratorio».
- No hay promesas añadidas.

**8. Regina Caeli ES: RESUELTO.** `:567` usa la colecta y las versículas del Compendio, y corrige la errata del original («gozos eterno» → «eternos»).
- **L.** `details-a.json` (`regina_caeli.source`) dice solo «Liturgia de las Horas, Completas». La oración colecta no forma parte de Completas. Hay que añadir «Compendio, apéndice A».

**9. Credo: RESUELTO en lo pedido.** `:887`: EN dice «begotten, not made»; PT dice «Creio», «consubstancial ao Pai» y «padeceu e foi sepultado».
- **L (preexistente).** El PT sigue siendo un texto híbrido, que no coincide ni con el Compendio ni con el Missal brasileño:
  - «Confesso um só batismo» (la fuente dice «Professo»);
  - «vida do mundo futuro» (la fuente dice «que há de vir»);
  - «por quem tudo foi feito» (la fuente dice «Por Ele todas as coisas foram feitas»).
  - Aun así, `details-a.json` lo declara «Missal Romano / texto conciliar».
- **L (preexistente).** El ES difiere del Compendio en dos puntos: «de todo lo visible e invisible» (debe ser «y lo invisible») y «Confieso un solo Bautismo» (debe ser «Confieso que hay un solo Bautismo»).

**10. Teresita: RESUELTO a medias, L.**
- `chaplets/teresita-24-glorias.json:68`: `notes` ya nombra las 24 invocaciones como parte del formulario y anota el voseo.
- `:77-78`: corregida la atribución de la traducción.
- **Problema.** `ChapletCatalog.kt` no lee `notes`, así que el usuario no ve que el lector omite las invocaciones. Hay que llevar ese aviso, en los tres idiomas, a `historicalNote` o a otro campo visible.

**11. Aguinaldos: RESUELTO.** Los 9 días de `222.json` en EN dicen «Songs of Joy», y la entrada 222 de `index.json` tiene título, patrono y descripción en EN y PT.
- **L.** El patrono ES sigue siendo «Santo patrón de Navidad», que no es un santo. EN dice «Christmas» y PT «Natal». Propuesta: «Navidad».
- **L, opcional.** El PT conserva «Gozos». Se entiende (por «mistérios gozosos»), pero rompe la paridad con EN; podría ser «Alegrias».

**20. Diario 796: RESUELTO.** `MercyPracticeGuide.kt:89-91` lo sitúa en el bloque de la Coronilla, como novena de coronillas del Viernes Santo al sábado anterior a la Fiesta, y lo identifica como revelación privada.
- **NUEVO, L.** En `:58-60`, «Puedes añadir la Coronilla (Diario 1209–1229)» atribuye a esos números la recomendación de la Coronilla, y no está ahí. Propuesta: poner la referencia tras «reza la novena», o citar el Diario 796 para la Coronilla.

**21. Indulgencia: RESUELTO.** «iglesia u oratorio» figura en `:102-104` y en `p1.json`. Las dos formas para quien tiene causa justa (`:107-109`) siguen el decreto de 2002: ante una imagen de Jesús misericordioso o, si no es posible, unión de intención y ofrecimiento de oración y sufrimientos, con el propósito de cumplir las condiciones.

**22. Ayuno: RESUELTO.** `FridayPenance.kt:23-25` dice «desde los 18 años cumplidos hasta cumplir 59», menciona salud, necesidad y dispensa, y cita «CIC 1245, 1252» en ES, «Cann.» en EN y «Cân.» en PT. Es correcto.

**16–19. Santos AAO: RESUELTOS.**
- 16: la fuente de Alfonsa enlaza a su propia ficha (`:82`).
- 17: To Rot «asesinado en prisión con una inyección letal» en los tres idiomas (`:405-407`).
- 18: Allamano «adonde envió a sus primeros misioneros» (`:806-808`). La biografía aclara que actuó desde Italia y que en 1902 envió a los primeros misioneros a Kenia. La región `africa` queda justificada en el REPORT.
- 19: Villeneuve, «llegó a Gabón en 1849» (`:1037-1039`), coherente con el envío del año anterior. Baouardy: 26 de agosto en Belén y 25 en el calendario OCD (`:855-857`), con fuentes.

**Pendiente fuera de esta entrega (13, L).** «CIC» por el Catecismo en ES sigue en varios sitios:
- `DoctrineAndSpiritualData.kt:191` («CIC 2351»);
- `confession/guide.json`, campo `basis` («CIC 1454…»);
- 42 fuentes «CIC n» en `novenas/provenance/*.json`, entre ellas «CIC 67» en la entrada de Tre Fontane, que el coordinador acaba de tocar.

Está asignado a Codex en el bloque de interfaz. No es una regresión.

## 2 · Chaty: preciosa_sangre y Santísimo Nombre

**12. RESUELTO.** En `devotions/christ-new.json`:
- `:15-18`: sede «Basílica de la Santa Sangre (Brujas, Bélgica)», con país coherente.
- San Gennaro desaparece de los tres idiomas y `miracles` queda en `null`. `RawDevotionNew.miracles` es nulable y la pantalla oculta la tarjeta si está vacía. El validador lo admite (`validate_devotions.py:106`).
- No se afirma la autenticidad de la reliquia.

**14. RESUELTO.** `:240-243` dice «Iglesia del Gesù (Santísimo Nombre de Jesús, Roma)», no «basílica». La fuente usa el nombre oficial: «Chiesa del Santissimo Nome di Gesù all'Argentina».

Las fuentes sin URL cumplen la regla del validador. No hay regresiones en el resto del archivo; solo cambian esas dos fichas.

## 3 · Coordinador: novena 012, día 8

La cita se conserva, como decidió el dueño. Las referencias por idioma son correctas: «CEC 2697», «CCC 2697» y «CIC 2697», cada una con el enlace de vatican.va de su idioma. Los mismos tres enlaces están en `p1.json:740-743`. `PrayerReadingText` solo convierte en enlace las URL oficiales del Catecismo.

**M. El PT no es el texto oficial, aunque se presenta como cita con enlace.**

| | Texto |
|---|---|
| App | «Nós, porém, esquecemo-nos d'Aquele que é a nossa Vida e o nosso Tudo… na tradição do Deuteronômio… frequente despertar da “memória do coração”: “É preciso lembrar-se de Deus mais vezes do que se respira”.» |
| Oficial | «Mas acontece que nos esquecemos d'Aquele que é a nossa vida e o nosso tudo. É por isso que os Padres espirituais, na sequência do Deuteronómio e dos profetas, insistem na oração como «lembrança de Deus», frequente despertador da «memória do coração». «Devemos lembrar-nos de Deus com mais frequência do que respiramos».» |

Corrección: sustituir por el texto oficial literal. El original dice «despertador»; hay que reproducirlo tal cual o marcarlo con [sic].

**L. EN: falta la comilla de cierre.** La app termina en «“We must remember God more often than we draw breath.» El oficial termina en «…draw breath."». Hay que añadir «”».

**L. ES: tres desviaciones menores frente al oficial.**
- «Por eso los Padres» (el oficial lleva coma: «Por eso, los Padres»).
- «un frecuente despertar de la “memoria…”» (el oficial no lleva «de»: «despertar la «memoria del corazón»»).
- Comillas “ ” en lugar de « ».

Ninguna versión menciona a san Gregorio Nacianceno, a quien el Catecismo atribuye la frase. Es opcional añadirlo.

**L. Redacción de `origin` en `p1.json:690-692`.** Suena a registro de cambios («la cita… se conserva»). Mejor algo descriptivo: «El día 8 cita el Catecismo, n.º 2697 (CEC 2697)».

**L. URL visible en el texto de lectura.** La URL completa aparece en la superficie de lectura y TalkBack la leería entera. Sugerencia: mostrar «CEC 2697» como texto del enlace. Es una decisión de interfaz.

## Resumen de cambios pedidos

- **Codex:**
  - título ES de la Salve;
  - fuente del Compendio en `salve_regina` y `regina_caeli`;
  - aviso visible sobre las 24 invocaciones de Teresita;
  - patrono ES de la 222;
  - referencia 1209–1229 junto a la Coronilla (`MercyPracticeGuide.kt:58-60`);
  - opcional: Credo PT y ES literales y «Gozos» en PT.
- **Coordinador:**
  - 2697 en PT con el texto oficial (M);
  - comilla de cierre en EN;
  - retoques en ES;
  - texto de `origin`.
