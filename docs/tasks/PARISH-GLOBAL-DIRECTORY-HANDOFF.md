# Directorio mundial de parroquias · entrega al coordinador

## Decisión vigente de Jose: 2.6.7 para evaluación

Jose confirmó que la implementación de parroquias de Codex en 2.6.5/2.6.6 no debe reutilizarse y pidió publicar la APK para evaluarla. El commit 7e3cb853 restaura nuestra implementación global: frente a v2.6.4, los únicos seis archivos diferentes bajo app son ParishDirectory.kt, ParishFinder.kt, ParishFinderScreen.kt y sus tres clases de prueba. Se conservan reloj, preceptos, Biblia y oraciones de v2.6.4. Se eliminan el mapa raster, el directorio específico de Canoas y los cambios de navegador de Codex. Los mapas externos se abren solo por acción explícita para obtener indicaciones. Las etiquetas previas no se mueven. Nueva versión 2.6.7, código 88, mismo paquete y firma Hermes Preview.

La sesión 41050 compiló correctamente el intento de integración anterior (29/29 pruebas), pero ese resultado no certifica el árbol restaurado. El crítico aprobó la restauración selectiva en lectura. La entrega se publicó por solicitud expresa de Jose para evaluación. El apartado histórico de revisión del mapa queda supersedido por la eliminación de ese mapa.

## Publicación confirmada · 9 de diciembre de 2026

- Release: [v2.6.7](https://github.com/jaldps/Catholic-Hermes/releases/tag/v2.6.7), publicada a las 17:28:58 BRT (20:28:58 UTC).
- Commit oficial y etiqueta: `faf2f0fec343fc35f9bbc7892bc60b4d8b4428dc`. Rama `CatholicGPT`, actualizada sin reescribir historial. Las etiquetas 2.6.5 y 2.6.6 permanecen intactas.
- [Workflow 48396960139](https://github.com/jaldps/Catholic-Hermes/actions/runs/48396960139): `completed`, `success`, mismo commit.
- [Catholic1-2.6.7.apk](https://github.com/jaldps/Catholic-Hermes/releases/download/v2.6.7/Catholic1-2.6.7.apk): 156293310 bytes; versión 2.6.7, código 88, paquete `com.aistudio.sanctafides.qvmrpx.hermespreview`.
- SHA-256 APK: `29196677a206d2d9944be872c7cfecd9d33a578a3398016a32c47105fd004e3d`.
- SHA-256 certificado: `b634b6b8a98206f9f5a7251b892103e5ddc504ef38a7cc84a0330e4e612c83d9`.
- Evidencia: metadatos de GitHub Releases, digest del asset, resultado del workflow oficial y referencias remotas comprobados. No se ha descargado y vuelto a verificar independientemente el binario ni probado en teléfono físico.

## Validación definitiva

Gradle 9.3.1, Java 21, SDK Android 36.1, mutex compartido `Global\\CatholicHermesGradle`. Sesión 50347 sobre `faf2f0fe`: BUILD SUCCESSFUL en 8m 15s, 15/15 pruebas, cero fallos, errores o saltos. XML archivados en `%TEMP%\\chaty-parish-267` del host. No se ejecutó la suite completa.

| Clase | Resultado |
|---|---:|
| ParishDirectoryTest | 6/6 |
| ParishDirectoryUiTest | 2/2 |
| ParishFinderTest | 3/3 |
| ParishScheduleTextTest | 4/4 |

Estas pruebas cubren selección de ciudad, zona horaria de la parroquia, recurrencias simples, excepción de Celebración de la Palabra, respaldo de OSM, caché, errores de red, búsqueda y resultados nativos sin navegador. La aprobación estática del crítico no equivale a inspección visual de la APK; la captura de Robolectric había fallado por tiempo de espera de redibujado y fue separada del test funcional.

## Encargo vigente para Claude

1. Tomar `origin/CatholicGPT` y `v2.6.7` como base; consultar primero las referencias y el último release. No reintegrar las ramas de parroquias de Codex ni recuperar sus mapas o fuentes locales codificadas. No repetir las traducciones de novenas o las correcciones ya integradas.
2. Recoger la evaluación de Jose en teléfono: ciudad manual y homónimos, horarios de Misa del día, ubicación aproximada opcional, direcciones externas, ausencia de datos y reintento. Comprobar visualmente ES/EN/PT, día/noche, 100/130/200% de fuente. Si desea volver a tener un mapa general interno, tratarlo como mejora separada; 2.6.7 lo sustituye por lista nativa.
3. Mantener las fuentes y sus atribuciones, horarios publicados literales, distinción entre Misa y culto genérico, zonas horarias y estado de verificación. Investigar cobertura incompleta, alias regionales/abreviaturas y cancelación ante búsquedas rápidas; no inventar horarios de solemnidades o parroquias. No asumir que la disponibilidad de una API pública garantiza cobertura total o estabilidad permanente.
4. MassTimes.org queda pendiente de autorización escrita y clave legítima protegida fuera del APK; no usar claves de ejemplo. Antes de cualquier incorporación, comprobar también condiciones de uso de todos los proveedores.
5. Conservar firma y paquete. Cualquier corrección futura debe usar número y código nuevos comprobados, pruebas dirigidas bajo mutex y revisión independiente. Registrar resultados reales y no afirmar prueba física hasta obtenerla. Jose pidió esta publicación para evaluar; no es una certificación exhaustiva de calidad.

## Fuentes

- GeoNames vía Open-Meteo: búsqueda explícita por ciudad, candidatos con país y región, sin pedir permiso de ubicación para búsquedas manuales.
- [Ember](https://ember.dpgu.me/developers/api/): consulta pública de iglesias y horarios estructurados. Enlazar cada iglesia con su página de origen, mostrar fecha de verificación cuando existe. Solo recurrencias diarias/semanales sencillas sin excepciones producen horarios habituales de hoy, según la zona horaria de la iglesia; no atribuir a Misa la Celebración de la Palabra. Los textos publicados permanecen literales.
- OpenStreetMap/Overpass: respaldo si Ember falla o no encuentra resultados, y consulta adicional explícita. Denominación católica identificada por etiquetas; horarios genéricos de culto no son horarios confirmados de Misa.
- Directorio global nativo, sin directorio local codificado ni mapa raster de Codex. Direcciones externas por acción explícita sobre la ficha de una iglesia; no se abre navegador incrustado para buscar.
- [MassTimes.org](https://apiv4.updateparishdata.org/Default.htm): API v4 requiere clave. [Condiciones de Mass Times Trust](https://masstimes.org/about) requieren permiso escrito para reutilizar datos. No usar la clave de ejemplo ni extraer datos de esa API sin autorización. Se podrá añadir mediante un proveedor autorizado, con la clave protegida fuera de la APK.

## Evidencia y límites

Consultas reales a Ember antes de integrar el mapa: Canoas, São Paulo, Madrid, Ciudad de México, Nairobi y Tokio devolvieron iglesias; los cuatro últimos devolvieron diez iglesias en una muestra de diez, con 10/9/10/9 horarios estructurados de Misa respectivamente. No son cifras de cobertura total. Primera compilación local: 15/15 pruebas. Segunda compilación (base 2.6.3, con revisión): 37/38, único fallo en captura de pantalla de Robolectric después de las aserciones funcionales. Se retiró la captura incompatible del test funcional. Ninguna de esas dos ejecuciones verifica el merge final.

## Revisión histórica del merge fb39b7df (supersedida)

El crítico comprobó el diff de ambos padres y no identificó incompatibilidad inequívoca de compilación, pero condicionó la publicación a cerrar los siguientes puntos:

- Mantener la intención de abrir el mapa al buscar o solicitar ubicación desde el propio diálogo; reabrir tras seleccionar ciudad homónima. Probar búsqueda, selección de marcador y ficha. Ajustar el texto del buscador del mapa a ciudad (no prometer direcciones).
- Recuperar una alternativa explícita para Canoas RS si falla la geocodificación, sin elegir automáticamente un homónimo. Mostrar resultados de la fuente oficial sin esperar una fuente global lenta; renovar los horarios locales al cambiar el día; respetar formato 12/24 h en fichas y mapa. Revisar deduplicación por nombre y coordenadas, evitando asociar iglesias distintas.
- Conservar alias católicos explícitos de la 2.6.6 (incluidos `católica`, `catholic_roman` y `syro_malabar_catholic`), `service_times:mass` y fuentes de horarios sin convertir el culto genérico en Misa.
- Revisar mapa ES/EN/PT, día/noche, texto ampliado, pan/zoom, errores de teselas y marcadores. No confundir pruebas de lista con validación visual del mapa.

La sesión 41050 para fb39b7df terminó con 29/29 pruebas. Ese intento fue descartado por decisión de Jose; no procede cerrar los hallazgos propios del mapa eliminado ni usar ese resultado como validación del código publicado. Las pruebas definitivas de 2.6.7 figuran arriba.
