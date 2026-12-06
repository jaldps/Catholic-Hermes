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

## 2. PDF “Novena de Nossa Senhora Aparecida”: sin Wayback; sustituido por copia en vivo

**Acción.** No existía copia archivada de la URL exacta en el Wayback, así que no había enlace archivado que añadir. Sustituí el enlace muerto por una copia en vivo del mismo formulario tradicional en `app/src/main/assets/novenas/provenance/new-c.json`:

- Antes: CEPAR / Missionários Xaverianos, PDF: `https://ceparms.xaverianos.org/images/PDF/Novena-de-Nossa-Senhora-aparecida.pdf`
- Ahora: Quem Reza Salva, *Novena a Nossa Senhora Aparecida*, PDF, 2022: `https://quemrezasesalva.com.br/wp-content/uploads/2022/10/NOVENA-A-NOSSA-SENHORA-APARECIDA.pdf` — “cópia online do mesmo formulário tradicional; a edição CEPAR / Missionários Xaverianos original está indisponível e não tem cópia no Wayback”.

**Verificación.**

- La URL viva responde 200, 30.961 bytes, SHA-256 `9bd29833b405bf2c203506d67c8808d6eff0b35dc7b0e64304e0caf3533cba80`.
- El PDF contiene la oración inicial, la oración final y las nueve novenas. Las nueve oraciones diarias de `app/src/main/assets/novenas/267.json` (pt) coinciden con el texto de esa copia en los tramos clave comprobados.
- La original CEPAR sigue sin resolver DNS, la ruta directa en Wayback devuelve 404 y el CDX del dominio no contiene esa PDF (ni variantes con mayúsculas/espacios). Se deja constancia de la original en el texto de la fuente, sin dejarla como enlace activo.

**Commit/push.** `021732f1` — `FIX-3: replace dead Aparecida PDF source with live mirror`
`git push fork HEAD:ext/fix-d-mechanical` → `61d6b6a1..021732f1` en `fork/ext/fix-d-mechanical`.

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
| 2. PDF Aparecida | Corregido (sustitución) | Fuente viva Quem Reza Salva; original CEPAR sin Wayback |
| 3. Espacio doble | Corregido | Formato en `en/es/pt` con un solo espacio |
| 4. Rosary | Verificado | 60/60 URLs 200 |

Commits: `9ab170cb`, `37cc1e8a`, `021732f1`. Rama publicada en `fork/ext/fix-d-mechanical`.