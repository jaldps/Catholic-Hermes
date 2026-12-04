# Chaty · Oraciones de las estampas (4 de diciembre de 2026)

Petición directa del usuario. Rama ext/prayers-estampas-20261204 desde origin/CatholicGPT 27926353 (Catholic1 2.5.13). T-071e ya integrado; no se reabre el lote de diseño.

## Contenido

Cuatro entradas nuevas en app/src/main/assets/prayers/extra.json, con identificadores estables, títulos, cuerpo, ocasión de rezo, historia, instrucciones y fuente en ES/EN/PT:

| ID | Categoría | Fuente |
| --- | --- | --- |
| immaculate_conception_supplication | MARIAN | Estampa Oração à Imaculada Conceição |
| miraculous_medal_supplication | MARIAN | Estampa Súplica a Nossa Senhora + Oração final |
| conversation_with_jesus_christ | INTERCESSION | Estampa Conversa com Jesus Cristo (ajudadivina.com.br) |
| saint_expeditus_urgent_causes | INTERCESSION | Estampa Oração a Santo Expedito (Editora Santo Expedito) |

Se transcribió el portugués de las fotografías y se hicieron traducciones propias al español y al inglés. La súplica a la Inmaculada no sustituye la invocación breve existente (immaculate_conception). Se conserva la secuencia de la Medalla Milagrosa, incluidas las tres Ave-Marías, la invocación en cada una y la oración final. Se mantienen las indicaciones de rezos finales de las otras estampas.

Conforme a EDITORIAL-RULES-1.8.md, se omiten el compromiso de imprimir/distribuir de Conversa com Jesus Cristo y los añadidos promocionales/testimoniales y anuncios de Santo Expedito; se documenta la omisión en las propias entradas. La introducción de cada estampa se refleja en las indicaciones de uso. No se atribuyen autores, aprobaciones, indulgencias ni promesas sin documentación. Las fechas de devoción de Santo Expedito se indican como datos de la estampa, no como declaración del calendario litúrgico. Las fuentes identifican las fotografías suministradas por el usuario; no se ha comprobado una edición independiente ni la titularidad de derechos.

## Integración y validación

- El catálogo existente PrayerDetailsCatalog carga extra.json y CatholicDataRepository.mergeInto incorpora las entradas en las categorías habituales de Orar. No se modifica código de producción, diseño, datos persistidos, versiones ni firma.
- JSON validado en PowerShell: 25 entradas anteriores intactas + 4 nuevas = 29; esquema completo, ES/EN/PT presentes, IDs únicos y sin colisión con las oraciones base. git diff --check correcto.
- El script validate_prayers.py no se pudo ejecutar porque Python no está instalado en el host Windows; se aplicó la comprobación equivalente de esquema, idiomas, categorías, IDs y preservación de entradas mediante PowerShell.
- :app:assembleDebug correcto (7m 58s, 39 tareas: 26 ejecutadas, 13 actualizadas; salida 0). No se ejecutó suite general ni se comprobó en teléfono físico.
