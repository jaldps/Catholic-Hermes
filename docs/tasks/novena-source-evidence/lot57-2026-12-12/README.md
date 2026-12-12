# Lote 57 — Guardas exactas de ciclos complejos y duraciones especiales

Base sincronizada: `1b3ed3164c1f483f723752abf0e8a4e95f290882`. Rama exclusiva `ext/novena-restoration-r2`.

## Implementación y alcance

`GenerateExtendedBodies.ps1` contrasta cada jornada con `reviewed-specs.csv` y reproduce el fichero Kotlin `NovenaExtendedReviewedBodies.kt` y las 549 filas de `ritual-bodies.csv`. El contador exige la huella normalizada del cuerpo íntegro en cada par ID/idioma antes de ejecutar reglas existentes. No hay expansiones nuevas ni modificaciones de activos, procedencia, fixture, matriz o cola. Los marcadores cuentan solamente las combinaciones que pasaron pruebas ejecutadas; 210 PT y 238 EN/PT permanecen reservados.

| Archivo | Idiomas | Jornadas por idioma | Regla preservada |
|---|---|---:|---|
| 043 | ES/EN/PT | 9 | Tres AM ES/EN; PN y tres AM PT; variante local y dos días sin petición adicional |
| 143 | ES/EN/PT | 9 | Quince pares PN/AM y oraciones propias |
| 210 | ES/EN | 9 | ES seis fórmulas escritas alternas, sin duplicar; EN tres ciclos PN/AM/Gloria |
| 222 | ES | 9 | Tres Glorias, nueve AM y PN/AM/Gloria; texto acompañante preservado |
| 226 | ES/EN/PT | 46 | Triple invocación y cuatro PN, uno por cada ángel nombrado |
| 235 | ES/EN/PT | 26 | Quince repeticiones de la oración local; signos e instrucción conservados |
| 239 | ES/EN/PT | 54 | Tres AM iniciales y cinco decenas: 53 AM, PN/Gloria iniciales escritos y Fátima local |
| 240 | ES/EN/PT | 30 | Ocho grupos de tres Glorias, propósito inicial preservado |

Nueve pares ordinarios (81 jornadas): ocho guardas legacy y una escrita. Doce pares especiales (468 jornadas): guardas legacy, inventario independiente. No se suman estos doce al denominador de novenas ordinarias. No se reabre Calungsod ni Chiquinquirá.

## Ejecución y reproducción

21627 exit 0: generación en la base indicada (`-Write -Base <base>`; no repetir escritura sobre destinos existentes). Sin `-Write`, compara archivos generados con los existentes. Sesión 66481 exit 0, `assembleDebug` y 33/33 métodos dirigidos de diez clases, 10m38s, mutex `Global\CatholicHermesGradle`, diez XML originales y 21 marcadores; cero fallos, errores u omitidos. Avisos de deprecación y nullabilidad preexistentes, sin corrección ajena. El test comprueba orden completo de narración, fórmulas escritas, meditación, identidad, restauración, independencia, límites, alteraciones y otros idiomas/IDs. No hay cambio visual en este lote ni prueba física.

`RunTargetedTests.ps1` usa una carpeta de evidencia nueva por ejecución y conserva XML sin modificar antes de liberar el mutex. `VerifyLot57.ps1 -Apply` construye ambos inventarios a partir del XML y las filas auditadas; sin `-Apply`, comprueba los inventarios existentes y ejecuta la verificación acumulada. Sesión 74343 exit 0: 256 activos no excluidos, 264 entradas fixture, 792 filas matriz, ocho flags protegidos, siete modificaciones ajenas, cola 18+14, 511/513 ordinarias (502+9), 12/12 especiales, sin duplicidades. No certifica integridad textual ni constituye un porcentaje de fase.

SHA-256:

- Kotlin generado: `efb3770802a1437769868d62e324b01ff3c765007c36bb26a79ad8f6f8b9740c`
- Evidencia de cuerpos: `7abf7b4a800ca3011f912875ea973535a3171da487ff7e30293e278696fdaf99`
- Inventario ordinario: `2380dd9635cf759f6e38ed5cee91cd67031d44a4dbd98086021164fb58d0b2d9`
- Inventario especial: `d2f140a0bc00287cd6fa4f94b1143c2b9d8dfdca7fbfecede24c66b791c3e1d8`
- Matriz vigente lote 56: `4532921c64a1906567507d1685eba4cdba92e381fe31114d78f43c410deb96bf`
- Cola vigente lote 56: `2805a86be24aabcf1ae754129fc1ec36899eb2c98c80aa2e78b9c6b3c890bff0`

## Cotejo exploratorio de 161 (sin adopción)

12-XII-2026: [Mariereine, 11-IV-2007](https://www.mariereine.com/les-candidats-a-lelection-presidentielle-en-france-ontils-la-foi/), sección «Neuvaine avec Sainte Geneviève», cita una antigua página GeoCities y declara adaptación familiar de oraciones. Corrobora la súplica por hogares cristianos y almas consagradas, pero no reproduce literalmente el comienzo ni la parte final de la familia local. [Aleteia, 3-I-2018, actualización 2-I-2023](https://fr.aleteia.org/2018/01/03/priere-sainte-genevieve-paris/), incluye súplica por París, patria, hogares cristianos y almas consagradas, además de variante sobre la capital; confirma parentesco, no identidad de edición. [Radio Silence, PDF en carpeta 2017](https://www.radio-silence.org/Sons/2017/PLF/TextesPDF/SAINTE-GENEVIEVE/plf-SAINTE-GENEVIEVE-006.pdf): extracción textual accesible, intento de captura p.1 fallido; contiene variante afín y línea duplicada, no facsímil visual acreditado. Ninguno identifica autor, edición original ni autorización de traducción/reutilización. No se adopta pasaje ni se cambia estado de 161. Los tres idiomas mantienen su bloqueo; estos testimonios son pistas adicionales, no resolución de la matriz ni de la cola.

## Siguiente trabajo identificable

El cribado de líneas cortas con vocabulario de repetición/recitación en pares aún no inventariados identifica, entre otros, 005 ES/EN/PT, 208 ES/PT, 189 ES, 212 ES, 231 y las letanía responsoriales 147/216. Deben contrastarse todos los días, no inferir cantidades de frases retóricas ni duplicar fórmulas ya escritas. 002 exige distinguir la coronilla integrada de las opciones EN/PT; 009 EN conserva la reserva del lote 48 de orden no fijado. Cribado, no cobertura nueva. Seis fases abiertas; permisos individuales, crítica independiente, hardware, integración oficial y publicación pendientes.
