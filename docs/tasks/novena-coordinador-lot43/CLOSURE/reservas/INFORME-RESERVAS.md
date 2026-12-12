# Conciliacion de las 32 reservas historicas (12-12-2026)

Base: R2 lot 71 (base 5eae56ef), cola `lot56-2026-12-12/acciones-32.csv` (identica en claves de lot47 a lot56; lots 57-71 declaran "Cola 18+14 intacta"). Sha de los 32 archivos de la cola = sha de R2; cuerpos sin cambios.

## Totales
- 32 filas = 18 omisiones + 14 enlaces; 15 IDs.
- Disposicion: RESTITUIBLE_YA 12 | VARIANTE 9 | BLOQUEO 11.
  - RESTITUIBLE_YA: 033 x3, 077 ES, 096 ES (condicion publica NC + cita), 122 x3 (riesgo de titularidad), 189 EN/PT, 195 EN, 210 PT (riesgo).
  - VARIANTE: 077 EN/PT, 104 ES, 161 x3, 176 x3.
  - BLOQUEO: 015 PT, 025 x3, 132 PT, 151 x3, 178 x3.
- "Restituible ya" significa: candidato materializado, sin reserva expresa visible, identidad verificada; falta la aceptacion del dueno. No es dominio publico ni permiso.
- Jornadas afectadas: 033 = D4 (1 dia x3 idiomas); 077/096/122/195 = 9 dias; 189 EN D4/D8/D9, PT D5; resto segun CSV.

## Conciliacion con R2
- R2 reconocio P1 pero no integro ningun candidato de las 32 (solo guarda 161, 176, 015, 132, 096 sin activar). 0/792 permisos individuales inspeccionados.
- Rebase necesario: 077, 122, 195 (R2 cambio solo notas/URLs; cuerpos iguales).
- 122 D8: R2 lot56/70 lo da pendiente; P1 y hoy muestran cierre con punto (sin perdida).
- 033 D4: R2 lo da pendiente; Crusade lo trae completo. Corroboracion parroquial (lot66) no es derecho.
- 189: R2 dice "sin fuente suficiente"; existen E1/E2 y P1/P2, con la coma de D9 como desviacion no declarada.
- Correccion a R2: ToS de Intercede (ejecutado hoy) no contiene clausula de copyright ni de reproduccion; solo el pie (c) 2017-2026. No equivale a licencia.
- 161: el cuerpo local no es traduccion linea a linea del frances: es VARIANTE.
- Cola salida previa: 071, 100, 114, 135, 200, 240, 030 EN (restitucion local por decision del dueno sobre el pie SMC).

## Pruebas ejecutadas hoy (12-12-2026)
1. Crusade (novena Reina de la Paz, Gabriel, home): HTTP 200; 0 aciertos de (c)/copyright/all rights/reproduc/permission/terms/licen*; D4 y peticion Gabriel confirmados.
2. Intercede /tos/: HTTP 200; sin clausula de copyright; pie (c) 2017-2026.
3. novenaprayer.com 161: "All Rights Reserved"; hozana.org sainte-genevieve: sin aviso.
4. DevotionsCatholic 122: HTTP 200, 47066 B, sha 6e3a31b8, Last-Modified 22-3-2020; 0 (c); D8 con punto.
5. 189 EN E1 PDF (sha 925a1a4f): D4/D8 verbatim; D9 sin coma en la fuente.
6. 189 PT PDF (sha 4f260ff0, 19 pp): D5 presente; "DEUS" mayuscula; recension no Intercede.
7. 195 Roscrea (sha a367f62e): lineas coinciden; "heavenly gardens", rubrica en silencio.
8. 077 ES boletin 526 y parroquiasanmartin: parrafo presente; imprimatur; 0 (c).
9. devocionario.com acerca.html (permiso publico NC + cita), bosco_2.html, oremus.com.br: sin (c).
10. Comparacion de cuerpos candidato vs R2 (`lot43c/work/cmp.py`).
No ejecutado hoy (evidencia P1 citada): PDF SMC Calungsod (URL adivinada devolvio 404, no reintentada), CNP Termos 5.5, Heraldos 2022, EWTN, Catholic.net, 132 Pocket Terco, bibliografia 015/161/176/178.

## Reglas aplicadas
Solo reserva expresa descalifica; ausencia de aviso se registra como "sin aviso de derechos visible en X (fecha)". Copia que declara fuente reservada (132) no es limpia. Copia sin atribucion que coincide con texto reservado (122, 210, 195) = restituible con riesgo registrado. No se aplico nada a R2, ni 212/215/238/265/046; 143 activa, 232 suspendida; Calungsod y Chiquinquira no reabiertos.

## RESULT
CSV de 32 filas y este informe; sin contacto con terceros.
## CHANGES
Solo ficheros en `out/reservas/` y `work/`; nada en el checkout ni en R2.
## VALIDATION
Python -I, descargas tratadas como no confiables; sin Gradle ni suite.
## BLOCKERS
11 filas BLOQUEO por falta de testigo no reservado o permiso documentado; 9 VARIANTE requieren decision del dueno; riesgos de titularidad en 122, 210, 195; rebase de notas en 077/122/195; D9 de 189 EN; rubrica de 096.
