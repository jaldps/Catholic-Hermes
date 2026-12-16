# Entrega consolidada R2 — revisión e integración

Mandato rector del 10-XII-2026: [NOVENA-EXCELLENCE-PROJECT.md](../../NOVENA-EXCELLENCE-PROJECT.md). Rama única de entrega ext/novena-restoration-r2. Esta entrega no es crítica independiente, integración oficial, certificación eclesiástica ni autorización de publicación.

## Estado verificable por fase

| Fase | Material disponible | Requisito de cierre que subsiste |
|---|---|---|
| I — prioridades | Expedientes 096 ES, 122 ES/EN/PT, 127 EN/ES, 132 PT y 210 PT; alternativas y variantes identificadas; 215 candidato histórico separado | 096 propios y rúbrica; 122 folio D8 y derechos; 127 decisión de familia Deeter/BR y derechos; 132 y 210 edición concordante reutilizable; 215 orden y aprobación de familia. Revisión e integración de las decisiones |
| II — fuentes y omisiones | Matriz 792 filas; 256 activos no excluidos; 264 huellas fixture; 32 reservas (18 omisiones, 14 enlaces), con identidad y acción por par | Resolver cada omisión o excepción con fuente utilizable; cotejar edición, identidad y autorización cuando proceda. No promover una fila por un test estructural |
| III — lingüística | Cotejos y correcciones históricas, incluidas 272 y 002/192/199; variantes válidas y otras lenguas preservadas | Cotejo semántico de discrepancias restantes; 212 candidato de erratas a ratificar. No traducir cuerpos distintos por analogía |
| IV — pastoral | Notas previas, incluida protección de 182/198 (54 correspondencias); 143 activo por decisión anterior, alternativa histórica separada; 232 suspendido con 144 jornadas e historial | Crítica competente de ambigüedades materiales y notas; ratificación explícita de excepciones; no convertir devoción, promesa o sufrimiento en obligación o garantía |
| V — funcional | Contadores/guardas, lector, navegación, progreso, calendario, recordatorios, copias y narración comprobados por lotes; corrección de solapamiento a 320dp/130% y 180% | Validación física y audible, accesibilidad real, variantes rituales reservadas; 024 Rosario segmentado requiere diseño que preserve meditación, 265 cierre cantado no debe darse por ejecutado |
| VI — entrega | Repositorio de trabajo, informes y cadena de verificación; cambios propios selectivos | Crítica independiente, integración autorizada en CatholicGPT, decisión sobre 264 entradas, versionado autorizado, APK firmado, publicado y verificado |

Las seis fases permanecen abiertas según sus criterios originales. Ninguna de las 792 filas adquiere certificación integral ni permiso individual inspeccionado por este lote.

## Conciliación (sin sumar magnitudes de naturaleza distinta)

| Clase | Pares | Jornadas acreditadas |
|---|---:|---:|
| Ordinarios de nueve días | 587 acreditados de 587 | 5283 |
| Especiales, incluidos triduo y duraciones extendidas | 18 acreditados de 20 | 1302 |
| Reserva especial 238 EN/PT | 2 de los 20 | 0 (550 reservadas) |
| Total inventario ritual | 605 de 607 | 6585 |
| Fuera del inventario ritual | 161 | No se contabilizan como acreditadas |
| Universo no excluido | 768 | — |
| Excluidos | 24 filas (8 activos) | — |

016 EN/PT son dos enlaces contextuales (18 jornadas), incluidos en los 161 fuera del inventario. Las 54 notas de 182/198 tampoco añaden cobertura ritual. Los 163 pares del cribado residual son 161 + 2 reservas especiales; 2871 cuerpos día/idioma son evidencia de cribado, no cobertura acreditada. No se presupone que todo par fuera de inventario necesite contador.

## Expedientes y decisiones por identidad

- [Matriz de fuentes](../../NOVENA-PHASE2-SOURCE-MATRIX.csv), [cola histórica de 32](../lot56-2026-12-12/acciones-32.csv), [reservas documentales](documentary-reservations.csv): cada fila conserva fuente, estado, permiso, acción pendiente e identidad.
- [Testigos nuevos](documentary-followup.md): 033 D4 distinto de D5 en folleto parroquial de 2021, atribución de adaptación a Larkin, sin licencia ni prueba de literalidad original; 210 PT serie completa de junio de 2020 anterior a CNP 2021, con variantes; 096 ES oración inicial salesiana, no los propios. 122 D8, 195 EN, 189 EN/PT y 161 no tienen aún testigo íntegro de la recensión local reutilizable. No importar texto de otra familia.
- [Inventario residual](residual-pairs.csv), [huellas por jornada](residual-day-hashes.csv) y [revisión de anclas](residual-review.md): distinguir falsos positivos, instrucciones facultativas, Rosario segmentado, secuencias ambiguas y devoción cantada.
- [Lote 65 duración](../lot65-2026-12-12/duration-coverage.csv), [fuera de inventario](../lot65-2026-12-12/outside-counter-inventory.csv). Los CSV históricos no se reescriben por la reclasificación de 238.
- [Correspondencias pastorales](pastoral-loci.csv), [reconstrucción de cambios](body-evidence.csv), [notas y fuentes](context.json).

## Procedimiento para quien revise

1. Verificar referencia remota y commit, no cambiar los ocho activos protegidos (012, 262, 263, 267, 268, 269, 271, 276). Los siete cambios ajenos de 262–276 son preexistentes; no forman parte de la entrega. No usar add global, reset, clean ni checkout destructivo.
2. Ejecutar desde raíz el verificador UTF-8 indicado en [README](README.md). Reconstruye la transición 66 y cadena 51–65 con invariantes acumuladas, XML originales, marcadores, matriz, fixture, exclusiones, permisos y certificaciones. No requiere repetir pruebas ya acreditadas.
3. Examinar los fallos originales first, las correcciones y retry. 71 métodos finales de 17 clases, 22 XML entre intentos, seis marcadores pastorales. Inspeccionar capturas originales de lector, no una maqueta. Si se necesita nuevo Gradle, usar RunTargetedTests.ps1 con intento distinto y mutex global; evitar suite general.
4. Revisión independiente de textos y notas (especialmente 182 D2/D8 y 198 D9), autoría y derechos, decisiones rectoras y recensión de los candidatos. Revisar el comportamiento del lector en rutas G1/G2, pantallas reducidas, orientación, escalas, modo claro/oscuro, accesibilidad del sistema, gestos, regreso, restauración, calendario, recordatorios y backup, y audio realmente audible en dispositivo autorizado. La prueba de callback no acredita reproducción física. Revisar recuadro de arte no cargado en la captura de completar PT, sin asumir defecto de producción.
5. Informar al coordinador de GO/NO GO por caso; ninguna integración oficial, firma, publicación ni cambio de versión sin autorización. Conservar las 264 decisiones individualizadas y las excepciones expresas.

## Huellas de transición y expedientes

| Evidencia | SHA-256 |
|---|---|
| 182.json | d2bda0aa799c9b449e2ace06f9666fbb984dbca6c18d169e239fad604a98a4bb |
| 198.json | 44f4ff6b09fcf13f73f68834e81bcf77c3a7582239c5a7ae056b513fd12352ff |
| provenance/p3.json | c579fd6c49c1befedd1c7dcd6b3998dfb8e622d030d66909fdd7031589e4e603 |
| provenance/p4.json | f25a073e2ba8ae01285559db77bbbfbc548e4acaa743021fb6cea48df1143480 |
| fixture | 1d752c1cbe3403a2ed28aca5d8be1cd1477952e6f796ca7700f7886049b201ad |
| matriz | d0cfcede8934a0223bf1b00b40c3ab66278aee20903ac62e7e42809c6c740111 |
| body-evidence | a48581ff3f8946603dad31fc7bd47692c8b60042dd2a3209f5409a57506e616f |
| pastoral-loci | ac04a2d31aadeefa5dd79cb973e83ab5f1f19ac79a4e21fe7d3587dbcbd2398a |
| documentary-reservations | 3991ffa944759167772c48c6f1410fdda1ba1eba843a36a4e71c85d43d409c85 |
| residual-pairs | 1c0299d34168241412a2dd4d27400e4dc1b8df3bdd61ee86361f9a1632704d95 |
| residual-day-hashes | ec63fc732ddee6e573c9407e1b6891ea58527c0019e41ad56568a2d02c927bdb |
| duración efectiva 65 | 31d2e8db029ed6d80059ad6facf7bc501d06c6fe8b29f49815d8628995fd610d |
| fuera inventario 65 | 69f22476781bcb06617c6d74f624547266a19033181ebfa91bfd8c509ad0e213 |

Verificación acumulada sesión 4413, exit 0. La revisión interna de código y evidencias no sustituye la revisión independiente. El alcance de esta entrega no habilita operaciones en dispositivos ni contactos con titulares.
