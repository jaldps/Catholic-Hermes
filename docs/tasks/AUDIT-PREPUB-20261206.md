# Auditoría previa a la publicación · 6-dic-2026

Jose quiere revisar toda la app antes de publicarla: contenido y su exactitud, contenido que falta y aspecto visual. El diseño horizontal queda fuera por ahora.

## Reparto

| Parte | Quién | Rama | Informe |
|---|---|---|---|
| **A · Oración y liturgia:** exactitud del contenido | **Codex** | `ext/audit-a-codex` (origin) | `docs/tasks/AUDIT-A-REPORT.md` |
| **B · Estudio y vida interior:** exactitud y contenido que falta | **Chaty** | `ext/audit-b-chaty` (fork) | `docs/tasks/AUDIT-B-REPORT.md` |
| **C · Visual y experiencia:** pantalla por pantalla, desde Inicio, en ES/EN/PT, Día y Noche, al 130 % | Coordinador y críticos Opus | — | informe consolidado para Jose |

## Reglas para A y B

1. **Solo auditar, no corregir.** No toques código ni contenido. La única excepción es tu informe; las correcciones se deciden después, al consolidar.
2. **Evidencia siempre:**
   - para cada hallazgo de exactitud, la fuente que lo demuestra: URL de vatican.va, Catecismo, Misal, Martirologio, web oficial del santuario o la orden, edición impresa con página;
   - sin fuente, se marca como «duda» y no como error.
3. **Regla de la casa:** nunca se proponen textos de oración inventados. Si un texto no coincide con su fuente, se cita el texto correcto de la fuente.
4. **Muestreo mínimo,** indicado en cada parte. Si encuentras un tipo de error repetido, búscalo en todo el conjunto.
5. **Los tres idiomas:** comprueba que ES/EN/PT digan lo mismo, que sean naturales (PT de Brasil) y que no falten ni queden textos en otro idioma.
6. **Formato de cada hallazgo** (tabla en el informe):

   | id | Gravedad | Archivo y clave | Problema | Evidencia | Propuesta |
   |---|---|---|---|---|---|

   Gravedad:
   - **A:** error doctrinal o de hecho, texto de oración alterado, atribución o promesa falsa, problema de derechos o privacidad;
   - **M:** dato dudoso, fuente débil, traducción infiel, contenido incompleto que se nota;
   - **L:** estilo, erratas, coherencia.
7. **Al final del informe:**
   - un resumen con recuentos por gravedad;
   - qué revisaste entero y qué por muestreo;
   - lo que no pudiste verificar.
8. Un push por avance a tu rama. Sin suite larga: si ejecutas algo, que sean solo los validadores de `docs/tasks/tools/` o tests dirigidos.

## Parte A · Codex · Oración y liturgia

1. **Calendario litúrgico** (`data/liturgy/LiturgicalCalendar.kt`, `GeneralRomanSanctoral.kt`, `LectionaryData.kt`):
   - fechas móviles de 2026, 2027 y 2028: Ceniza, Pascua, Ascensión (jueves y domingo), Pentecostés, Corpus, Sagrado Corazón, Cristo Rey, I de Adviento, Bautismo del Señor;
   - precedencias: solemnidades que caen en domingo de Adviento, Cuaresma o Pascua, y el 8-XII de 2025, 2026 y 2031;
   - ciclos dominical (A/B/C) y ferial (I/II);
   - colores litúrgicos, incluidos los domingos Gaudete y Laetare.
2. **Días de precepto** (`ObligationDays`, `data/notices/NoticeSelector.kt`): que las opciones y sus nombres sean correctos en ES/EN/PT, sin suponer la ley de ningún país.
3. **Lecturas de la Misa:**
   - que las fuentes (Vatican News, Lecturas del Día, Ave, Liturgia Diária) se atribuyan bien y que el comentario pontificio se atribuya correctamente;
   - muestreo: 5 fechas variadas, entre ellas una solemnidad y un día con traslado.
4. **Oraciones:**
   - `data/repository/PrayerAndNovenaData.kt` y `assets/prayers/*`;
   - todas las oraciones básicas (Padre Nuestro, Ave María, Gloria, Credo de los Apóstoles y Niceno, Salve, Ángelus, Regina Caeli, Acto de contrición, Ángel de la guarda, San Miguel) frente al texto oficial en cada idioma;
   - después, un muestreo de 20 oraciones más, incluidas las de las estampas (`extra.json`);
   - historia, instrucciones y promesas: que ninguna promesa ni indulgencia se presente sin fuente.
5. **Rosario y coronillas:**
   - misterios y su día;
   - Coronilla de la Divina Misericordia (Diario 476);
   - 15 de las 55 coronillas de `assets/chaplets/` (estructura y textos frente a la fuente citada).
6. **Novenas:**
   - `assets/novenas/index.json` y los cuerpos;
   - 25 novenas por muestreo, priorizando las más populares (Divina Misericordia, Espíritu Santo, Inmaculada, Navidad, San Judas, Guadalupe, Perpetuo Socorro, San José): textos frente a fuente, días completos, procedencia, promesas;
   - las fechas de inicio sugeridas, cuando existan.
7. **Noche** (Completas, Examen) y avisos (`assets/notices/notices.json`): exactitud litúrgica.

## Parte B · Chaty · Estudio, vida interior y contenido que falta

1. **Santos** (`assets/saints/saints-q1..q4.json`, 215):
   - muestreo de 40 repartidos en el año, incluidos todos los doctores de la Iglesia del muestreo;
   - fechas, rango (solemnidad, fiesta, memoria), años, patronazgos y citas (`quote` con obra y lugar exactos);
   - que cada imagen sea del santo correcto.
2. **Devociones** (`assets/devotions/*`, 93 en total):
   - muestreo de 20;
   - reconocimiento eclesial con documento y año, según las Normas del DDF de 2024;
   - milagros solo si están reconocidos;
   - imagen correcta o rotulada «referencial».
3. **Órdenes y cargos** (`assets/orders/*`, 97 órdenes y 34 cargos):
   - muestreo de 20 órdenes (fundador, año, aprobación, carisma, emblema correcto);
   - todos los cargos (`offices-new.json`), según el CIC y *Praedicate Evangelium*.
4. **101 preguntas** (`data/repository/CatholicQuestionsData*.kt` y `assets/questions/deeper-*.json`):
   - muestreo de 20;
   - doctrina exacta y números del Catecismo que dicen lo que se cita;
   - citas de los Padres y del Magisterio comprobables.
5. **Catecismo:** índice (`assets/catechism/structure.json`) y una muestra de 10 párrafos del texto (`CatechismFullData*.kt`) frente a vatican.va en ES/EN/PT.
6. **Cursos bíblicos** (`assets/courses/*`, más los 4 originales en `CatholicBibleCourseData.kt`): muestreo de 6 lecciones; referencias bíblicas y del Catecismo correctas.
7. **Confesión** (`assets/confession/*`): todo el examen, por tono pastoral, exactitud y discreción; actos de contrición con su fuente.
8. **Planes de lectura** (`assets/plans/*`): que se puedan cumplir en un año y que estén completos.
9. **Bienvenida, hábitos, tentaciones y Mi camino:** textos de la app (`TemptationGuide`, hábitos), con exactitud doctrinal y tono pastoral, sin diagnósticos clínicos.
10. **Contenido que falta:**
    - pantallas o secciones vacías;
    - entradas sin imagen, sin historia o sin fuente;
    - santos populares o devociones muy conocidas en Latinoamérica, Brasil y Filipinas que no estén;
    - textos que quedaron en un solo idioma.

    Haz una lista priorizada, sin rellenar nada.
