# 055 - CHANGES (candidato frente a R2)

Archivos: `055-candidate.json`, `055-r2-original.json`, `055-apply.py`, `build_055.py`, `build_055_data.py`, `evidence/`.

## Cuerpo (055.json)
- Antes: mismo cuerpo de 2.949 caracteres ES en los 9 dias (ACI/EWTN 2022 + Intercede + traduccion PT propia); sin oraciones propias del dia.
- Ahora: 9 dias distintos. Cada dia = senal de la cruz, rubrica, Acto de contricion, oracion de san Placido, oracion propia del dia (patriarcas, profetas, apostoles, martires, pontifices, doctores, confesores, virgenes, anacoretas), 3 PN/3 AM/1 Gloria, "Glorioso padre..." (para todos los dias), pausa con marcador de peticion, oracion a San Benito (Esteban III), tres antifonas latinas con traduccion propia, senal de la cruz. Dia 1 anade las cinco gracias, las Advertencias y la cita de santa Gertrudis (rotulada "no verificada"). Dia 9 anade himno, gozos y antifona final.
- Tema: "Dia N: <santos>". `meditation` = `prayer` (convencion R2). `editorialNote` ES/EN/PT nuevo (PT antepuesto, identidad Sao Bento de Nursia). `editorialSourceUrls` = Google Libros 1850 (BIDICAM en la nota).
- Conservado del vigente: senal de la cruz, PN, AM, Gloria, marcador de peticion. Sustituido: oraciones preparatoria/final ACI/EWTN, oracion de Intercede, jaculatorias (siguen en el historial de R2).

## Pendiente para Chaty (no hecho aqui)
Actualizar fila de la matriz y provenance 055 (propuesta de campos): estado `restauracion_historica_candidata`; fuente Barcelona 1850 + Cuenca 1842; derechos: "1842 BIDICAM CC BY 4.0 con atribucion; 1850 Google Libros, ficha sin licencia, condiciones de uso de Google no revisadas; monasterio: sin aviso visible, no usado"; critica independiente y revision competente pendientes. `index.json` no necesita cambio.
