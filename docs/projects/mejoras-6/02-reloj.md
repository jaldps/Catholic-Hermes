# Mejora 2 · Reloj con abstinencia, precepto y novena

## Qué se hizo

- El widget «Reloj y hábitos» muestra ahora lo mismo que «Reloj y preceptos»: los avisos de hoy (ayuno y
  abstinencia, abstinencia de carne, penitencia del viernes, Misa dominical, Misa de precepto o «Consulta el
  precepto local») y, debajo, la novena en curso: «Novena · San José · día 3 de 9». Una novena empezada con texto
  libre en Recordatorios sale sin nombre («Novena · día 3 de 9»), con la misma regla de privacidad que los avisos y
  que «Mi camino».
- Orden y espacio: primero los avisos, luego la novena.
  - Alto (≥ 186 dp): oración del momento y la píldora de avisos con hasta 3 líneas.
  - Estándar (148–185 dp): si hay alguna línea, la píldora de avisos (hasta 2 líneas) ocupa el lugar de la oración;
    si no hay nada, la oración del momento como antes.
  - Pequeño (< 148 dp): la píldora estrecha junto a la hora, con hasta 2 líneas. Mientras se ve, se oculta la marca
    de Catholic1 de la esquina para que la hora y la fecha no se corten.
- Ya no hay píldora aparte de «Misa hoy»: el domingo y los días de precepto lo dice la píldora de avisos, así no
  sale dos veces. Se quitó del diseño y se borró la cadena `widget_clock_mass`.
- Toque en la píldora: si la primera línea es un aviso, abre su destino como antes (Misa → Leer, penitencia →
  Inicio, precepto local → Recordatorios); si solo está la novena, abre «Mi camino». TalkBack lee todas las líneas.
- «Reloj y preceptos» (`ObservancesClockWidget`) se conserva para que los widgets ya puestos sigan funcionando; ahora
  dibuja lo mismo que el reloj normal. No cambian los tamaños mínimos de ningún widget.
- La novena se lee una vez por actualización con `NoticeProgress.load`; si falla, solo se oculta esa línea. El reloj
  se redibuja al marcar días de novena porque `AppWidgets.observe` ya lo vigila.
- Descripciones del selector de widgets actualizadas en ES, EN y PT.

## Archivos

- `app/src/main/java/com/example/widget/ClockWidget.kt`
- `app/src/main/java/com/example/widget/WidgetContent.kt` (nuevo `novenaLine`, compartido con «Mi camino»)
- `app/src/main/res/layout/widget_clock.xml`
- `app/src/main/res/values/widget_strings.xml`, `values-es/`, `values-pt/`
- Pruebas: `ClockWidgetObservancesTest` (nueva), `ClockWidgetReviewTest` y `screenshots/WidgetShotTest` (ajustadas).

## A tener en cuenta

- La abstinencia de los viernes **fuera de Cuaresma** depende del ajuste «Penitencia del viernes» (Recordatorios →
  aviso de ayuno y abstinencia → «En mi país, los viernes fuera de Cuaresma…»). Por defecto, «Sin aviso los viernes»:
  no sale nada; «Abstinencia de carne»: abstinencia; «Otra penitencia u obra de caridad»: «Hoy · Penitencia del
  viernes». Miércoles de Ceniza, Viernes Santo y los viernes de Cuaresma salen siempre.
- La Misa de precepto entre semana depende de los días de precepto configurados en Recordatorios. Sin configurar,
  esos días sale «Consulta el precepto local».

## Qué comprobar en el teléfono

1. Poner «Reloj y hábitos» en tamaño estándar un domingo: la píldora dice «Hoy · Misa dominical · …» y no aparece
   otra píldora de Misa.
2. Con una novena en curso (marcar un día en Orar → Novenas), el reloj muestra «Novena · … · día X de 9» en unos
   segundos; al tocarla abre «Mi camino».
3. Un viernes de Cuaresma (o, con «Abstinencia de carne» elegido para los viernes, un viernes cualquiera): «Hoy · Abstinencia de
   carne». Con novena en curso, las dos líneas a la vez.
4. Achicar el widget al mínimo de alto: la píldora estrecha junto a la hora no tapa la hora ni la fecha.
5. Agrandarlo: la oración del momento vuelve y la píldora de avisos queda debajo, con texto entero a letra grande.
6. Cambiar el idioma de la app a EN y PT y revisar los textos.
