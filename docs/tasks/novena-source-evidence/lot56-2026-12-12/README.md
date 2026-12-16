# Lote 56 — Gianna: contexto previo y dos Glorias; testigos documentales

Base 08970d867959fa4e61d8c2c35cff3b468a105aa1, rama ext/novena-restoration-r2. Sin delegación, contacto externo, integración oficial, firma ni publicación.

## Fases 1–4

- 164: en las nueve jornadas de ES/EN/PT, nota previa a lectura/audio que distingue la decisión personal de santa Gianna de un deber universal de renunciar a la vida o al cuidado médico. La biografía oficial vaticana acredita cirugía e intentos de salvar a madre e hija; CEC 2274–2275 y 2288 fundamentan cuidado y discernimiento. Se conserva la devoción, sin imponer una decisión médica ni prometer resultados. Enlaces trilingües exactos en ContextAndWitnesses.ps1, matriz y procedencia. No se atribuye aprobación de la aplicación a dichos documentos.
- 164: folleto inglés del santuario, PDF p. 3 inspeccionado visualmente, corrobora tres doxologías en las posiciones correspondientes; contiene variantes de fórmula y una AM final frente a las tres locales. La otra publicación del santuario de Yorkville es testigo de uso. No se importa redacción ni número de AM de otra recensión, ni se atribuye permiso de reutilización. La aprobación declarada en el impreso no es aprobación de la app.
- 033 D4: Theological Studies 17 (1956), p. 628 impresa / p. 46 PDF, inspección del facsímil bibliográfico, identifica la edición Larkin, Catechetical Guild Educational Society, 384 pp.; NEC ofrece edición de bolsillo de 275 pp., código ESH. No se ha inspeccionado el cuerpo D4 de estos impresos; no se identifica una licencia.
- 195 EN: folleto de la parroquia St Therese Catholic Church, Sioux Falls, p. 1 inspeccionada visualmente, distingue oración de las rosas y oración de fiesta, corrobora apertura ausente e intención silenciosa en la segunda, gardens/garden según oración. Reproducción de 29-IX-2019 acredita Little Flower como fuente. Corroboración parcial de uso, no titularidad ni autorización.
- 189 PT D5: PASCOM São Pedro e São Paulo, 18-V-2012, corrobora súplica vocacional y cierre común, con diez AM y disposición distinta; santuario de Londrina corrobora súplica con otro cierre. No mezclar recensiones.
- 122 D8: nuevas búsquedas de facsímil de 2012 y álbum institucional no proporcionan texto original reutilizable. Resultado indexado secundario de DevotionsCatholic muestra variante «your joy» pero la consulta directa no permitió inspección; otra transcripción en Scribd tiene tema distinto, sin equivalencia acreditada. No se añade testigo no inspeccionado a la matriz ni se restaura texto.
- 200 EN, 053 PT y 113 EN D8: correcciones anteriores comprobadas, no se vuelven a aplicar ni a contar. 213: contexto diario previo ya presente en los tres idiomas; la cuestión terminológica específica de D4 PT («Corredentora/Medianeira») sigue reservada a decisión editorial/doctrinal, sin alterar cuerpos.

ContextAndWitnesses.ps1: 99630 falló por apóstrofo tipográfico interpretado como delimitador de PowerShell en la nota EN; se sustituyó por apóstrofo escapado, ensayo 83110 y aplicación 7085 exit 0. Reversión semántica de los nuevos campos de 164; 27 hashes de prayer, meditation e intentionGuidance; único registro de procedencia afectado (otros registros comparados semánticamente), fixture y ocho filas de matriz. Cinco filas de cola enriquecidas, sin nueva restitución textual ni permiso. 18 omisiones +14 enlaces, todos no_inspeccionado. Matriz 792 filas no_certificado/no_inspeccionado.

## Fase 5

Gianna ES: Gloria escrito en 4–6, abreviados 10 y 13, triple AM en 18; EN/PT: Gloria escrito en 4, abreviados 8 y 11, triple AM en 16. Índices desde cero. Guarda completa por ID/idioma y SHA-256 normalizado. No hay caída a la antigua regla de tres AM si el cuerpo varía. Dos bloques de un Gloria (reutilizan fórmula local escrita) y uno de tres AM; tres Glorias totales, no cuatro, y tres AM. El Amén de la rúbrica final queda realizado en las fórmulas; signo y Amén finales intactos. Los cuerpos y el historial no se modifican.

Prueba exacta de 27 jornadas, orden completo, mutaciones de cuerpos y fórmulas, duplicaciones, límites, rechazo ID/idioma/día/estructura, 16 combinaciones de estado por jornada; rechazo del estado antiguo de un solo bloque. NovenaGiannaRitualUiTest: 320dp/130%, Catholic1 claro, contexto previo al audio, rango desplazable y final alcanzable, acción visible, callback exacto sin nota, tres contadores independientes, restauración, límites, deshacer, cambio de día y no completar automáticamente.

19964 exit 0, BUILD SUCCESSFUL en 11m7s, assembleDebug y 24/24 métodos en ocho clases dirigidas, cero fallos/errores/omitidos, ocho XML originales y tres marcadores GIANNA_RITUAL. Avisos preexistentes de deprecación y nullabilidad; no se alteran otras pantallas. Dos capturas de ventana real del diálogo en Robolectric, no de dispositivo físico. Inspección: marfil/navy, título y botón fijos legibles, texto inicial continúa bajo el límite desplazable; al final aparecen completas la advertencia médica y referencias. No se requiere modificación visual de producción.

- captures/gianna-context-d1-es-130.png: 1e547ebdb317a94d541e44b72c91d8d77b1931b129db41be62ce16eadfbef0f4
- captures/gianna-context-d1-es-130-end.png: 8a3875bd2c649750e9721713a23aa64c0883df9f60045d2371d28de059a90e78

## Reproducción e integridad

RunTargetedTests.ps1 usa Global\CatholicHermesGradle, assembleDebug y las clases especificadas, conserva XML byte a byte antes de liberar el mutex. Para otra ejecución utilizar -Run con identificador nuevo. VerifyLot56.ps1 -Apply reconstruye inventario (sin -Apply compara); ContextAndWitnesses.ps1 es transformación histórica solo desde base original, no reaplicar sobre estado vigente.

48903 exit 0: verificación acumulada, 256 activos no excluidos, 264 fixture, 792 matriz, 27 contextos con cuerpos intactos, 27 jornadas rituales, 502/504 pares (499 +3 ampliaciones legacy, dos reservas 238 EN/PT). No es inventario exhaustivo ni porcentaje de cierre. Ocho flags H y siete cambios ajenos intactos, 232 no alterada.

- 164 SHA anterior a5d0a05eb9aa23ab1eb681837b2a50e2c5499a77a8c50c3928638282ed3e4794; nuevo 475ebdee799fa0798e2a25bb4e8254c52cb23011d1a2a46c20d540d1a46745b8.
- Matriz 4532921c64a1906567507d1685eba4cdba92e381fe31114d78f43c410deb96bf.
- Cola acciones-32.csv 2805a86be24aabcf1ae754129fc1ec36899eb2c98c80aa2e78b9c6b3c890bff0.
- gianna-body-evidence.csv 9d53f13083d0da63fbf0d848f796d3e09b87368872e8cbfbd136e3a802d32df6.
- runtime-coverage.csv d38cbe4984e5ab04946fb87dbbaea2cf21da88d9d3d0279119373e36b8f48fb6.

Las seis fases abiertas. Cotejos y decisiones editoriales restantes, permiso individual, crítica independiente, validación física e integración/publicación oficiales pendientes. No se declara certificación del corpus.
