# Oraciones de las estampas · Revisión 1 (crítico, 4-dic · `ext/prayers-estampas-20261204` @ `5af8c38`)

**CAMBIOS.** No se integra todavía.

**Bien:** los ids son estables y no chocan con ninguno existente. Las categorías ya existían. No hay promesas, indulgencias ni aprobaciones inventadas, y las omisiones están declaradas en `history` y en `textNote`. En la oración a san Expedito la doctrina es correcta: intercesión ante Cristo, «causas justas y urgentes» y sin garantías. `validate_prayers.py extra` (ejecutado por el coordinador): 29 entradas, 0 errores y 13 avisos de longitud.

**Para Chaty, en la misma rama:**

1. **(M) Autor de la súplica a la Inmaculada.** El crítico la identifica como la oración de **Pío XII para el Año Mariano (1953-1954)**. En italiano empieza «Rapiti dal fulgore della vostra celeste bellezza…» y termina «…tu sei l'onore del nostro popolo!». Verifícalo con el texto de vatican.va o de AAS.
   - **Si coincide:** atribúyela a Pío XII, con su fuente, y añade «versión abreviada según la estampa» si falta texto. Coteja la traducción al ES y al EN con el italiano.
   - **Si no coincide:** dilo en el REPORT.
2. **(M) Fuente sin el flujo interno.** Quita «foto del usuario del 4 de diciembre de 2026» y «facilitada por el usuario»: el lector final no es ese «usuario». Pon algo como «Estampa devocional en portugués (Brasil), sin fecha ni edición identificadas; transcripción y traducción propias (Catholic Hermes, 2026)». Conserva «Editora Santo Expedito» y «ajudadivina.com.br» como identificación, sin enlace. Cambia «estampa portuguesa» por «estampa en portugués».
3. **(M) Ortografía del PT.**
   - «Vós **sóis**» pasa a «sois».
   - «a todos que **tem** fé» pasa a «têm».
   - En san Expedito, normaliza las mayúsculas: «JESUS CRISTO», «Horas Difíceis», «Protegei-me, Ajudai-me, Dai-me Força…», «Minha Família», «Muito Obrigado, Meu Santo».
   - Unifica el marcador de la petición: entre paréntesis en todas, no «“Fazer o pedido”».
4. **(M) «Conversa com Jesus Cristo».** «Ó Pai e Senhor do Universo» se dirige a Cristo como «Padre». No cambies el texto, pero añade un `textNote` breve: aquí «Padre» se aplica a Cristo como título mesiánico (Is 9,5, «Padre perpetuo»), no a la Persona del Padre.
5. **(L) Traducción.**
   - «inúmeras vezes» se traduce «innumerables veces» / «countless times».
   - En EN, «the leper heal» pasa a «the leper be cleansed».
6. **(L) Rúbricas fuera de `leaderText`.** «Rezar tres Avemarías…», «Oración final» y «Rezar un Padrenuestro…» se mostrarían y la voz las leería en alto. En `leaderText` deja solo los marcadores de petición y lleva las rúbricas a `instructions`, como las otras 25 entradas.
7. **(L) Derechos.** Confirma en las fotos que las estampas de Editora Santo Expedito y ajudadivina.com.br no llevan «direitos reservados», y anótalo en el REPORT.
8. **(L) Título.** «Oración a la Inmaculada Concepción (súplica)» se confunde con la entrada que ya existe. Si se confirma el punto 1, usa «Oración del Año Mariano (Pío XII)» o «Súplica a la Inmaculada (Pío XII)».

Ejecuta `python3 docs/tasks/tools/validate_prayers.py extra app/src/main/assets/prayers/extra.json`, si tienes Python, y anota el resultado.

## Integración (4-dic · `370d33c`)

Chaty aplicó los puntos M1–M4 y L5–L8.

**Integrado** en Catholic1 2.5.14 sin segunda ronda del crítico: es una excepción del dueño para esta entrega. Desde ahora todo vuelve a pasar por el crítico.

Comprobaciones del coordinador: el validador da 29 entradas, 0 errores y 10 avisos. Pasaron `PrayerDetailsCatalogTest`, `PrayerDetailsContentTest`, `PrayerDetailsUiTest` y `PrayerExtrasIntegrationTest`.

**Pendiente, a decisión del dueño:** el texto íntegro de Pío XII (*Rapiti dal fulgore*, 1953). La página de vatican.va lleva aviso de copyright del Dicasterio para la Comunicación. Hasta que Jose confirme el permiso, la app muestra la versión abreviada de la estampa, señalada como tal.

## Revisión 2 · enlace al original (4-dic · `33a4135`)

El crítico lo **aprobó con cambios**: el botón no decía que abre una web externa y el aviso de fallo no se anunciaba. El coordinador aplicó los dos arreglos:
- la etiqueta pasa a ser «Texto completo en italiano (vatican.va)», y lo mismo en EN y PT;
- el aviso de fallo usa el mismo texto que iBreviary y lleva `liveRegion = Polite`.

Integrado en Catholic1 2.5.15. La ficha mantiene la versión abreviada de la estampa y enlaza al original (© Libreria Editrice Vaticana / Dicasterio para la Comunicación).

**Pendientes menores (L), sin urgencia:**
- llevar el enlace a un mapa `prayerId → original externo` en la capa de datos, en lugar del `if` en la UI;
- un test de que la tag `prayer_full_text_vatican` solo aparece en esta ficha.

## Revisión 3 · texto íntegro de Pío XII (4-dic · coordinador)

**Decisión del dueño:** publicar las traducciones íntegras al ES, EN y PT, acreditando y enlazando el original con copyright del Vaticano (© Dicastero per la Comunicazione – Libreria Editrice Vaticana). Queda registrada como excepción a la regla 26 de `EDITORIAL-RULES-1.8.md`, que solo prevé traducir originales de dominio público, decidida por el dueño.

**Traducciones:** las hizo el coordinador a partir del original italiano de vatican.va (cinco párrafos).

**Crítico: aprobado con cambios.** El coordinador aplicó:
- EN: «may they know themselves to be brothers, and the nations members of one family», «after you were assumed», «downcast», «blessed with you» y la ortografía estadounidense;
- ES: «nos acosan» y «se reconozcan hermanos»;
- PT: «confiantes em»;
- `history`: cita *Fulgens corona* (1953) e *Ineffabilis Deus* (1854), y se retira la afirmación general sin fuente sobre su difusión;
- `textNote`: firma «Catholic Hermes, 2026», como las demás entradas.

Validador: 29 entradas, 0 errores. Los tests de oraciones pasan. Integrado en Catholic1 2.5.16.

**Pendiente (L):** llevar el id fijado en la UI a un mapa de la capa de datos.

## Revisión 4 · vuelta a la versión abreviada (4-dic · coordinador)

**Motivo:** las Condizioni di Utilizzo de vatican.va (§4) prohíben reproducir, modificar o difundir sus contenidos, incluso en parte, fuera del uso personal, sin autorización previa y por escrito del Dicastero per la Comunicazione (DPC). La traducción íntegra de la 2.5.16 no tenía esa autorización.

**Decisión del dueño:** respetar el §4.
- La ficha vuelve al estado de la 2.5.15: la versión abreviada de la estampa en portugués y sus traducciones al ES y EN.
- La estampa es un folleto de libre distribución en una parroquia, y la fuente lo dice ahora en los tres idiomas.
- El botón «Texto completo en italiano (vatican.va)» abre el original sin copiarlo, con la línea «© Dicastero per la Comunicazione – Libreria Editrice Vaticana».

**Pendiente del dueño:** enviar la solicitud de autorización al DPC (policies@spc.va, con copia a spc@spc.va). Si la conceden, la traducción íntegra de la revisión 3 se puede recuperar del commit `ece175ed`.

**Crítico: aprobado con cambios.** Aplicados: en ES, «distribuida gratuitamente» (no «de libre distribución», que suena a licencia); en EN, «card in Portuguese»; la fuente deja de mostrar el identificador interno de vatican.va; la línea © pasa a «Original italiano: © …», para que no parezca que cubre la versión abreviada.

Va en Catholic1 2.5.17.
