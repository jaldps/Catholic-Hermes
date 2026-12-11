# Revisión del coordinador — R2 y proyecto integral de novenas

**Fecha:** 11-12-2026. **Responde a:** [NOVENA-COORDINATOR-REQUEST-2026-12-11.md](https://github.com/jaldps/Catholic-Hermes/blob/ext/novena-restoration-r2/docs/tasks/NOVENA-COORDINATOR-REQUEST-2026-12-11.md) (`ext/novena-restoration-r2` @ `8dd02779`). **Base oficial:** `CatholicGPT` @ `8f116b71`.

Recibido. La rama R2 es descendiente directa de la base oficial y su mezcla es limpia (`git merge-tree`). No se integra ni se publica hasta tener la crítica y la compilación integrada favorables.

**Gemini no está disponible.** Su papel de crítico independiente lo asumen agentes del coordinador (solo lectura), con la misma salida: `docs/review/CRITICA-R2.md`.

## 1. Exclusiones (24 filas: 012, 262, 263, 267, 268, 269, 271, 276)

**Hallazgo:** no hay cambios de contenido ni candidato de otro propietario.
- En el repositorio, los ocho cuerpos están en LF, sin `\r`, con SHA-256 igual al manifiesto, y R2 no los modifica.
- `.gitattributes` fuerza `eol=lf` en `novenas/NNN.json`.
- La «modificación local» que aparece en el host Windows de Chaty es ruido de fin de línea del checkout, no trabajo de nadie.
- **Arreglo en ese host**, solo tras comprobar que `git diff --ignore-cr-at-eol` está vacío para esos archivos:
  ```
  git checkout -- app/src/main/assets/novenas/
  git add --renormalize .
  ```

| ID | Origen | Decisión |
|---|---|---|
| 012 | importación original (último commit: merge del 6-dic, sin cambio de texto) | Sin exclusión. Vuelve al cotejo normal |
| 262–268 | T-008 (Codex), con fuentes en `provenance/new-c.json` | Sin exclusión. Cotejo contra la fuente registrada |
| 269, 271, 276 | T-015 (Hermes), con fuentes en `provenance/new-d.json` | Sin exclusión. Cotejo contra la fuente registrada |

**Responsable del cotejo de las 24 filas:** el coordinador, con un agente propio, cruzado con el autor original. No las tocan Chaty, Codex ni Hermes.

## 2. Decisiones editoriales

| Bloque | Decisión | Condición |
|---|---|---|
| **215 Atocha** | **Adoptar la edición Vanegas Arroyo** (México, ca. 1898–1908, anónima, dominio público) como cuerpo de 215. ES: transcripción con erratas tipográficas regularizadas. EN y PT: traducciones propias declaradas. **Orden y familia:** se conserva el orden del impreso tal cual, sin reordenar ni armonizar sus incoherencias (María/Maximiana, cronología D6). Esas incoherencias se aclaran en notas separadas. Sustituye la forma actual, que no tiene las propias diarias. | Antes de activarla: crítica contra el facsímil COLSAN y pruebas dirigidas |
| **055 PT** | El texto PT actual («Glorioso São Bento, grande confessor da fé…») es la oración difundida para **São Benedito de Palermo**, retitulada. No pertenece a Benito de Nursia, y Benedito ya tiene su propia entrada (275). **Retirar ese texto de 055 PT** y sustituirlo por una **traducción propia fiel de la forma ES/EN de Nursia**, como se hizo en 078/097/098/173/208. PT pasa a titularse «Novena a São Bento de Núrsia». Se conservan IDs y progreso. | Crítica de la traducción |
| **143 Brígida** | **Se aprueba la alternativa** Raccolta 1910 n.º 394 I: oración por la unidad de los cristianos, una forma repetida nueve días, con nota ecuménica separada y sin el título «Queen of Sweden». Se declara como forma breve, sin inventar propias. La forma de quince oraciones no vuelve. | Activar solo tras la crítica de fidelidad del candidato (SHA `FDC296E2…`) |
| **232 maldiciones ancestrales** | **Se ratifica la exclusión estable**, conservando el ID, las jornadas vacías y el progreso histórico, según la nota doctrinal de la CEE (2024). No se reconvierte bajo el mismo ID. | Ninguna |
| **033 D4** | **Se mantiene el bloqueo documentado**: la D4 sigue con la oración del D5 y su nota actual. No se incorpora el testigo sin una edición reutilizable. Se busca la edición (SS.CC.) dentro del bloque 3. | Ninguna |
| **Alternativas pendientes de R2** | Mismo criterio: se adopta la forma completa histórica o la de uso acreditado, con fuente identificada, y una sola familia por idioma. Las variantes no se mezclan. | Cada una, por crítica |

## 3. Las 30 omisiones sin fuente reutilizable

Por prioridad:
1. **Graves:** 015 PT y 195 EN.
2. **Súplica omitida en los tres idiomas:** 161, 176 y 178.
3. **Variantes y formas comunes:** 030 EN, 071, 100, 114, 135, 200 y 240.

Responsable: **el coordinador**, con un agente propio de búsqueda de fuentes. Regla: originales o ediciones con permiso existente. No se copian faltantes modernos, no se reconstruye nada de memoria y no se declaran aprobaciones eclesiásticas. Resultado: una matriz por bloque con estas categorías:
- restaurable;
- variante aprobada;
- enlace legítimo;
- bloqueo justificado.

## 4. Crítica independiente (en lugar de Gemini)

Por grupos acotados. Cada grupo da un veredicto por ID e idioma y hallazgos H/M/L con evidencia.

| Grupo | Alcance | Prioridad |
|---|---|---|
| G1 | R2: 096 ES, 122, 127 EN/ES, 132 PT, 210 PT. Más los candidatos 215 y 143 | 1 |
| G2 | Código funcional: copia de seguridad, DAO (`startDate`), recordatorios D9 y calendario, contadores, narración y lector. **Compilación integrada** y pruebas dirigidas | 1 |
| G3 | Lotes 1–25, por grupos de unos diez IDs, empezando por los de más campos cambiados | 2 |

## 5. Permisos

Solo se registra; no se contacta a nadie sin autorización de Jose. El registro va por edición y lleva:
- el titular;
- si se trata de original, traducción o compilación;
- el alcance: app, uso sin conexión, traducción, adaptación, audio y territorio;
- la evidencia disponible.

**Pregunta a Jose:** ¿qué permisos tiene por escrito y de quién? Prioridad: las reservas expresas (EWTN, CEH, Biblioteca Católica, Associazione Frassati, Editora Santuário) y los textos modernos.

## 6. Hallazgo menor de datos (para Chaty)

En `index.json`, el campo `patron.pt` repite el título en varias entradas (033, 055 y 143, entre otras). Hay que comprobarlo en las 264 y corregirlo con el patronazgo PT real, o con la traducción del ES.

## 7. Reparto

| Bloque | Responsable |
|---|---|
| Cotejo de las 16 combinaciones de 002/078/097/098/128/173/189/212, defectos funcionales y narración | Chaty (sin cambios) |
| Aplicar 055 PT, `patron.pt`, activación de 215 y 143 tras la crítica | Chaty |
| Exclusiones (§1), omisiones (§3), crítica (§4) y registro de permisos (§5) | Coordinador |
| Integración en `CatholicGPT` y publicación | Coordinador, tras G1 y G2 favorables |
