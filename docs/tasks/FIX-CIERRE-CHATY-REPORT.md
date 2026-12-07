# Cierre doctrinal · 7-dic-2026

Rama: `ext/fix-cierre-chaty`, desde `5d2b1d6c` (Catholic1 2.6.1).
Alcance: los cinco puntos «Abiertos · doctrina (Chaty)» de
[AUDIT-CIERRE-20261207.md](../review/AUDIT-CIERRE-20261207.md).

## Cambios

1. **Jueves Santo.** `notices.json`, `holy_thursday_evening.day.body`:
   Cristo se hace presente bajo las especies del pan y del vino, en ES/EN/PT.
   Se conserva el destino del aviso. Fuente: [CEC 1373–1377](https://www.vatican.va/archive/catechism_sp/p2s2c1a3_sp.html).
2. **Lector y acólito.** `office_lector`: el lectorado precede al acolitado
   en el itinerario histórico hacia el Orden; se conserva el carácter laical
   estable del ministerio. Fuentes: [Ministeria quaedam](https://www.vatican.va/content/paul-vi/es/motu_proprio/documents/hf_p-vi_motu-proprio_19720815_ministeria-quaedam.html),
   [CIC 230](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro2_cann224-231_sp.html)
   y [CIC 1035](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro4_cann1033-1039_sp.html).
3. **Sexto mandamiento.** Nueve ejemplos iguales en ES/EN/PT, de acuerdo
   con [CEC 2351–2356 y 2380–2391](https://www.vatican.va/archive/catechism_sp/p3s2c2a6_sp.html).
   Se enumeran actos, no se atribuye culpabilidad a víctimas de violencia;
   no es una lista exhaustiva.
4. **Consagrados.** Reformuladas exclusivamente las cinco preguntas
   `c4[3]`, `c5[1–2]`, `c7[0]`, `c8[0]` en los tres idiomas.
   No presuponen convivencia comunitaria ni superiores religiosos. Se
   conserva el perfil y los 244 identificadores de preguntas, así como
   su aviso de aplicabilidad según la vocación. Fuente:
   [CIC 603–604](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro2_cann573-606_sp.html).
5. **Primeros viernes y sábados.** M1: cautelas diferenciadas y
   atribuidas al [Directorio 171 y 174](https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20020513_vers-direttorio_sp.html):
   vana credulidad, primacía del domingo y signo temporal en viernes;
   signo temporal y contexto eucarístico en sábados. El consolidado
   menciona textos exactos del informe C, pero ese informe separado no
   se localizó en los documentos versionados; se emplean paráfrasis
   fieles de la fuente primaria, no citas literales inventadas.
   L3: icono y «Seguimiento mensual» en ambas fichas de devoción.
   L5: rótulos EN sin marca (EN) para los enlaces ingleses de viernes,
   textos inicial, serie interrumpida y cambio de día conforme al cierre.
   No se alteran las acciones ni las series ni los puntos M2/L1/L2/L4
   encomendados a Codex.

## Validación

- Validador de avisos: 0 errores, 0 avisos.
- Validador de confesión: 5 perfiles, 60 secciones, 244 preguntas;
  8 pasos, 3 actos de contrición y 9 FAQ; 0 errores y 0 avisos.
- Añadida `DoctrineClosureTest` (cinco regresiones de contenido)
  y dos aserciones de textos en `FirstFridaysScreenTest`.
- Ampliada la captura de detalle de `STUDY_MARY_JESUS` para
  mostrar el acceso mensual de Fátima y Sagrado Corazón.
- Primera ejecución dirigida (commit 4744b351): assembleDebug correcto,
  50/51 tests aprobados, 1 fallo. Las cinco regresiones nuevas y las
  cinco pruebas de FirstFridaysScreenTest pasaron. El único fallo,
  ReligiousOrdersDataTest.ordersCoverMenAndWomen, esperaba OC; la base
  oficial 5d2b1d6c ya contiene O.Carm. (auditoría cerrada). Se actualiza
  únicamente la expectativa del test; no se cambia el catálogo.
  Repetición pendiente. No se ejecuta la suite completa.
- Lámina `_contact.png`: pendiente de generar y revisar sobre esta rama.

## Revisión

Trabajo propio de Chaty: queda en su rama, sin autoaprobación ni
integración. El contenido de Hermes y las correcciones de interfaz de
Codex se mantienen fuera del alcance de este diff.
