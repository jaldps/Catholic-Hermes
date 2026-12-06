# Novenas en los tres idiomas (Hermes)

**Regla de Jose (6-dic):** si una novena solo está disponible en un idioma, se traduce para que esté en ES, EN y PT. Ninguna novena se queda en un solo idioma.

## Estado (revisión del coordinador del 6-dic, sobre las 262 novenas)

| Novena | Archivo | Falta | Quién |
|---|---|---|---|
| Novena de Aguinaldos | `222.json` | EN, PT | Codex, ya hecho en `ext/fix-a-content` |
| Novena de Navidad de San Andrés | `235.json` | PT | Codex, ya hecho en `ext/fix-a-content` |
| **Novena al Santo Niño de Atocha** | `215.json` | **EN, PT** (y el tema PT de cada día dice «Day N») | **Hermes** |

Cuando FIX-1 entre en `CatholicGPT`, el coordinador repetirá la comprobación. Si aparece otra novena incompleta, se añade a esta tabla para Hermes.

## Qué hacer: Niño de Atocha (`215.json`)

Rama `ext/novena-translations` en tu fork, desde `origin/CatholicGPT`. Codex no toca `215.json`, así que no hay choque.

1. **Traducción fiel del texto ES** al inglés y al portugués de Brasil:
   - mismo orden, párrafos y estructura en los 9 días;
   - en `meditation`, `prayer` e `intentionGuidance`;
   - el tema de cada día: EN «Day N» y PT «Dia N».
2. **No se compone nada.** Se traduce lo que hay, sin añadir, quitar ni «mejorar» el contenido.
   - **Barroquismos:** se conservan en un registro devocional natural.
   - **Erratas del texto ES:** si ves alguna (por ejemplo «conñado» por «confiado»), **no la cambies en ES**. Anótala en el REPORT con día y frase; el coordinador decide.
3. **Oraciones comunes:** Padre Nuestro, Ave María, Gloria, Credo, Señal de la cruz y Salve se escriben **con el texto oficial que ya usa la app** en cada idioma, no con una traducción nueva. Están en `PrayerAndNovenaData.kt`; copia esos textos tal cual.
4. **Entrega por partes:** días 1–3, 4–6 y 7–9, un push cada vez.
5. **En el REPORT:**
   - la nota «EN y PT: traducción propia y fiel del texto español de la edición cotejada»;
   - la lista de erratas encontradas en ES;
   - cualquier frase que no supieras traducir con seguridad.

   El coordinador actualiza la procedencia (`provenance/p4.json`) y el hash del cuerpo.

## Comprobación

- `python3 -c` sencillo o `jq`: los 9 días tienen ES, EN y PT no vacíos y distintos entre sí.
- Que el texto EN no contenga frases en español, ni el PT en inglés.
- Sin suite larga. El coordinador pasa los tests de novenas y el crítico revisa una muestra de la traducción.
