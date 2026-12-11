# 143 Santa Brígida — argumento para reactivar el texto suspendido

**Fecha:** 11-12-2026. **Postura de Jose:** suspender una novena por su lenguaje es un juicio de valor; la de Santa Brígida es fidedigna y no debe suspenderse. La exclusión doctrinal de 232 se mantiene. El proyecto de novenas lo dirige Chaty: esto es una recomendación del coordinador para ejecutar esa postura, no una orden.

## Qué se suspendió

El cuerpo anterior a la suspensión (`427316a9^:app/src/main/assets/novenas/143.json`) recoge las **Quince oraciones de Santa Brígida** (*Quindecim orationes*, «¡Oh Jesucristo! Dulzura eterna de los que te aman…»):
- son las quince oraciones completas cada día, durante 9 días, en ES/EN/PT;
- el texto es el mismo en todos los días.

El cuerpo **no contiene promesas**: hay 0 menciones en los tres idiomas.

Lo que motivó la suspensión es la expresión «cuando los judíos clavaron tus sagradas manos y pies a la Cruz», que aparece en ese mismo pasaje, en los tres idiomas, todos los días.

## Por qué no procede la suspensión

1. **Es un texto fidedigno y de tradición larga.** Las *Quindecim orationes* son una devoción medieval. Circularon en los libros de horas desde finales del siglo XV y se han reimpreso durante siglos en devocionarios católicos. La traducción de la app es fiel. Suprimirlas no corrige un error de transmisión: retira una devoción auténtica.
2. **La advertencia de la Iglesia se refiere a las promesas, no a las oraciones.** El *monitum* del Santo Oficio del 28-01-1954 (AAS 46, p. 64) previene sobre las promesas atribuidas a la santa. La app no las reproduce. Esa advertencia no es motivo para retirar las oraciones.
3. **El lenguaje se trata con nota separada, no suprimiendo el texto.** Así lo fija la regla de fidelidad de Jose (EDITORIAL-RULES-1.8 §2, 10-12-2026): cuerpo histórico íntegro, aclaraciones pastorales aparte. El catálogo ya lo aplica en casos equivalentes:
   - 275 conserva el contraste racial histórico, con nota;
   - 053, 113, 126 y 139 conservan formulaciones históricas, con notas;
   - la candidata 271 conserva el D9 íntegro.

   Suspender 143 por la misma clase de expresión sería incoherente con esos casos.
4. **La nota resuelve la preocupación doctrinal sin tocar el texto.** Puede decir:
   - que, conforme a *Nostra aetate* 4 y al CEC 597–598, la Pasión no puede imputarse indistintamente a todos los judíos de entonces ni a los de hoy;
   - que el CEC 598 recuerda que los pecadores somos autores de la Pasión de Cristo;
   - que la expresión pertenece al lenguaje de la época, como el «los judíos» del Evangelio de Juan.

   Ese es el mismo recurso que el CEC aplica a los textos evangélicos.
5. **La duración es una cuestión de presentación.** La práctica tradicional es rezarlas a diario durante un año; la app las ofrece como novena de nueve días. Basta con mencionarlo en la ficha. No justifica suspender el texto.

## Propuesta concreta

1. **Cuerpo de 143.** Restaurar el cuerpo exacto previo a la suspensión, sin editarlo, y regenerar su hash.
2. **Nota editorial.** En `editorialNote` (ES/EN/PT), al menos en D1, incluir:
   - lo dicho en el punto 4;
   - que la app no reproduce las promesas atribuidas, por el *monitum* de 1954;
   - la indicación sobre la práctica anual tradicional.
3. **Procedencia.** En `provenance/p3.json`, retirar el estado de suspensión y declarar la fuente y la fidelidad.
4. **Alternativa de la Raccolta.** La alternativa de la Raccolta 1910 n.º 394 I (oración por la unidad de los cristianos) ya no sustituye a 143. Puede conservarse como devoción adicional con ID propio, si Chaty lo decide.
5. **Pruebas.** Retirar 143 de `PastoralSuspensionTest`: solo queda suspendida 232. Recuentos de suspendidas: 1.
