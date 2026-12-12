# HIST — Restitución histórica y crítica (encargo R2-HISTORICAL-COMPLETION)

Base R2: `d25b3fea`. Nada de esto toca el repo de la app: son candidatos separados, no activados, con script reversible (`apply`/`revert` verificados byte a byte contra el cuerpo R2). Chaty decide la adopción. Sin Gradle, sin capturas, sin revisión humana ni eclesiástica.

## Candidatos (9 días, ES/EN/PT; traducciones propias declaradas)
| ID | Contenido | SHA-256 candidato | Reserva/abierto |
|---|---|---|---|
| 015 | Noronha 1747 (purl.pt/39662) | f2c9cb92… | cotejo imagen solo días 1, 5, 9 |
| 025 | Félix SJ, Sodalist's Friend 1861 | 2bbfe2c3… | día 10 aparte; retitular índice; OCR no cotejado entero |
| 033 | R2 + día 4 Picpus 1899; notas d7/d8 | 25808b5c… | días 2/5/6/9 sin fuente histórica; escaneo Google Books uso no comercial |
| 055 | Barcelona 1850 (+Cuenca 1842 CC BY) | 7391c42c… | Claret no es autor (aviso de indulgencias); Smithsonian ref466 403 |
| 096 | PDF Caballeros de la Virgen 2025 | a91dc2dc… | sin aviso ni permiso; Smithsonian ref589 403 |
| 122 | comunes/cierre SMC Honolulu + 9 peticiones de Jose | f3128afe… | mismo texto que la Basílica «All Rights Reserved»; sin permiso |
| 151 | novenario histórico Miles Christi 2020 / Apostolado 2018 | 0a168c0b… | autoría sin identificar; sin impreso original |
| 189 | D4/D8/D9 EN, D5/D8 PT, coma corregida | c973ae9f… | marco ES/PT sin testigo sin reserva (Intercede ©) |

Cada carpeta: `<id>-candidate.json`, original R2, script, informes (RESULT/CHANGES/VALIDATION/BLOCKERS o INFORME).

## Frente 2 — `critica/`
`CAMBIOS-PROPUESTOS.csv` (127 filas, «antes» literal en R2), informes 132/210/215/127/122/238, reservas 046/212/222/265, 270/272/274, residuales 143/232, `PATRON-ETIQUETA.csv`. Bloqueos: 272 (EWTN ©), 274 (Biblioteca Católica reserva), 127 D2 (403).

## Pendiente (frente 3)
Dossier fases I–VI, 18 omisiones/14 enlaces, transiciones 264/792/256/768.

## Frente 3 — `expediente/`
`INFORME-EXPEDIENTE.md` + 12 CSV + scripts (`run_all.sh`, `SHA256SUMS.txt`). 32 claves omisiones/enlaces (18+14) sin doble conteo con la cola lot47 (solo 13 coinciden; unión 51). 27 filas abiertas; 16 con candidato HIST (no acredita derechos); sin candidato: 178×3 y 195 EN (Codex). 074 y 274 con candidato listo (Lasance 1914; Paredes 1869); 272 bloqueado (EWTN ©). Cifras 264/3224/792/768/609/611/6621/550 recalculadas coinciden; «256 activos» = 255 activas + 232 suspendida; 8 pares con crédito lot68 obsoleto (122×3, 132 PT, 210 PT, 212 EN, 222 EN/PT). 16 criterios formales abiertos.
