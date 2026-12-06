# FIX-3 (Hermes) — informe

Fecha: 6 de diciembre de 2026  
Rama: `ext/fix-d-mechanical` (fork `joselanzd-hash/Catholic-Hermes`)  
Base: `origin/CatholicGPT` en `08736a60`

## 1. Vedruna: enlace muerto

**Acción.** Se sustituyó el enlace muerto por la web institucional viva:

- Antes: `http://www.vedruna.org/fr/index.htm`
- Ahora: `https://vedruna.org/`

**Archivo.** `app/src/main/assets/orders/credits.json`  
(El enlace está ahí, no en `novenas/provenance/new-c.json`, que no contiene este crédito.)

**Verificación.** `https://vedruna.org/` responde 200 y es la web oficial de las Carmelitas de la Caridad Vedruna (título “Vedruna”; la misma congregación del crédito).

**Commit/push.** `9ab170cb` — `FIX-3: link Vedruna to live institutional site`  
Rama nueva creada en `fork/ext/fix-d-mechanical` en `9ab170cb` (`git push fork HEAD:ext/fix-d-mechanical`).

## 2. PDF “Novena de Nossa Senhora Aparecida”: sin copia en Wayback

**Acción.** No se aplicó cambio: no existe copia archivada de la URL exacta en el Wayback, así que no hay enlace archivado que añadir junto al original.

**Comprobado.**

- La URL original ya no resuelve: `ceparms.xaverianos.org` falla en DNS desde este entorno (no hay HTTP/HTTPS).
- Wayback CDX para el dominio `ceparms.xaverianos.org` no contiene capturas de `images/PDF/Novena-de-Nossa-Senhora-aparecida.pdf` (ni variantes con mayúsculas/espacios). El prefijo `/images/PDF/` solo devuelve otros cuatro PDF.
- La ruta directa en `web.archive.org` devuelve 404.
- La página `/oracoes` tampoco tiene captura en el Wayback.

**Consecuencia.** Se deja intacto el enlace original y la lista de fuentes de `app/src/main/assets/novenas/provenance/new-c.json`. No se sustituye ni se borra nada. Si aparece una copia en Wayback de esa misma URL, se puede añadir como enlace adicional sin borrar el original.

## 3. Doble espacio en el formato del reloj

**Acción.** Se eliminó el espacio doble en `widget_clock_temperature` en los tres idiomas:

- Antes: `%1$s  %2$d%3$s`
- Ahora: `%1$s %2$d%3$s`

**Archivos.**

- `app/src/main/res/values/widget_strings.xml`
- `app/src/main/res/values-es/widget_strings.xml`
- `app/src/main/res/values-pt/widget_strings.xml`

**Captura.** La captura existente `docs/tasks/WIDGETS-CLOCK-HABITS-20261205-shots/clock_light_es.png` muestra `19°C` en el widget; no se ve un doble espacio en esa captura. El cambio es únicamente en el formato del texto, no en los datos ni en la maqueta. No se generó una captura posterior separada porque la prueba de captura no incluye esta string; el cambio es de un carácter y no altera longitud significativa.

**Verificación.** `./gradlew :app:compileDebugKotlin :app:compileDebugUnitTestKotlin` → `BUILD SUCCESSFUL` (2m 17s).

**Commit/push.** `37cc1e8a` — `FIX-3: remove double space in clock widget temperature format`  
`git push fork HEAD:ext/fix-d-mechanical` → `9ab170cb..37cc1e8a` en `fork/ext/fix-d-mechanical`.

## 4. Rutas de las reflexiones del rosario

**Acción.** Sin cambios: las 20 rutas `sourcePath` únicas de `RosaryMysteryReflections.kt` son válidas.

**Verificación.** Se comprobaron 20 rutas × 3 idiomas (`en`, `es`, `pt`) = 60 URLs con `HEAD`/`GET` y `allow_redirects`. Resultado: **60/60 HTTP 200**. No se encontraron rutas rotas ni cambios necesarios.

## Resumen

| Punto | Estado | Cambio |
|---|---|---|
| 1. Vedruna | Corregido | `orders/credits.json` → `https://vedruna.org/` |
| 2. PDF Aparecida | Sin cambio | No hay copia en Wayback; enlace original intacto |
| 3. Espacio doble | Corregido | Formato en `en/es/pt` con un solo espacio |
| 4. Rosary | Verificado | 60/60 URLs 200 |

Commits: `9ab170cb`, `37cc1e8a`. Rama publicada en `fork/ext/fix-d-mechanical`.