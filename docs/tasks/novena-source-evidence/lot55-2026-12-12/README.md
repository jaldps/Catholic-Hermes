# Lote 55 — guardas completas de reglas existentes

Base sincronizada: 9b77ff7c3eebd87e3b7bd054d294b485812bcecf. Rama ext/novena-restoration-r2.

## Alcance

37 combinaciones distintas, 333 jornadas: 27 guardas legacy abreviadas y 10 de fórmulas escritas. No son nuevas expansiones. El CSV reviewed-specs identifica ID, idioma, tamaños, anclas, secuencias (F=PN, H=AM, G=Gloria, I=invocación), posiciones escritas y relación oración/meditación. 270 Suyapa conserva meditación vacía. 055 PT permanece reservado; 195 EN no se adopta. No se modifica ningún activo, atribución, permiso, fecha, ID ni historial. Se añade una guarda exacta de cuerpo normalizado antes del despacho legacy, sólo para los pares enumerados.

## Reproducción

Desde la raíz, PowerShell UTF-8:
- Ejecutar GenerateRemainingBodies.ps1 sin -Write para comparar evidencia y fuente generada; -Write es exclusivamente para la base original sin destino existente.
- RunTargetedTests.ps1 usa el mutex Global\CatholicHermesGradle, assembleDebug y 11 clases específicas; conserva originales antes de soltar el mutex. No sobrescribir directorios de evidencia.
- VerifyLot55.ps1 valida el acumulado y los XML, y reconstruye el inventario con -Apply (sin él compara el inventario existente).

Sesión 72596 exit 0: BUILD SUCCESSFUL, 41/41 métodos, 11 XML originales y 37 marcadores, sin omitidos. Pruebas de las nueve jornadas por combinación: orden exacto de audio, fórmulas locales escritas y grupos independientes, mutaciones, rechazo cruzado ID/idioma, límites y restauración de contador por identidad, día y estructura. No hay cambio visual ni validación física nueva. Las regresiones incluyen Rosario como guía, Suyapa y las reglas escritas anteriores.

Sesión 66754 exit 0: verificación acumulada, 256 activos no excluidos, 264 fixture, 792 filas, cola 18+14, ocho flags H y siete cambios ajenos. Inventario 499/501 (462+37, dos reservas 238 EN/PT); no exhaustivo ni porcentaje de conclusión.
- Fuente generada: af2136050348352f5fbf887bac21039450789271181bdb2ec62894e1de669097
- ritual-bodies.csv: 8ef6bbc0972e03cab5cec130a999bfae9ec2dd4028a5377831671568acf015bf
- runtime-coverage.csv: c5d09cc27b4a02ec4cecc49baa91ea6fca03f48326d34e60a1d52c5c32995205
- Matriz: 713440fb840bd599a2d2b2d7c0ccff3d87af30bc15c00dcc9111b73e8a9759d7
- Cola vigente lote 53: ba1f6236c7763d5f5f71ae1699f4c3eb9175fa09835c0102699be67c1f167de8

Fases abiertas. Sin nuevo permiso, certificación integral, crítica independiente, integración oficial, firma ni publicación. Próximo candidato: 164 Gianna, dos Glorias abreviados y contexto pastoral previo; 033 documentación bibliográfica adicional sin restitución.

Staging 63409: Git detectó CRLF de XML originales como whitespace; 36545 comprobó cr-at-eol sin modificar bytes. Se conserva la evidencia original.
