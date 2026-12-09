# Directorio mundial de parroquias · entrega al coordinador

Base publicada: v2.6.6 (396b58f4). Integración: fb39b7df, rama ext/fix-parish-native-chaty. Las etiquetas v2.6.5 y v2.6.6 ya existían cuando se recibió la petición de publicar 2.6.5; no se deben mover ni reemplazar. Cualquier publicación posterior debe comprobar el último versionCode y conservar el paquete y certificado Hermes Preview.

## Fuentes

- GeoNames vía Open-Meteo: búsqueda explícita por ciudad, candidatos con país y región, sin pedir permiso de ubicación para búsquedas manuales.
- [Ember](https://ember.dpgu.me/developers/api/): consulta pública de iglesias y horarios estructurados. Enlazar cada iglesia con su página de origen, mostrar fecha de verificación cuando existe. Solo recurrencias diarias/semanales sencillas sin excepciones producen horarios habituales de hoy, según la zona horaria de la iglesia; no atribuir a Misa la Celebración de la Palabra. Los textos publicados permanecen literales.
- OpenStreetMap/Overpass: respaldo si Ember falla o no encuentra resultados, y consulta adicional explícita. Denominación católica identificada por etiquetas; horarios genéricos de culto no son horarios confirmados de Misa.
- Directorio oficial de la Arquidiócesis de Porto Alegre para Canoas, conservado desde 2.6.6 como fuente separada. Mapa nativo de 2.6.6 conservado, con fichas y direcciones; sin navegador incrustado para buscar.
- [MassTimes.org](https://apiv4.updateparishdata.org/Default.htm): API v4 requiere clave. [Condiciones de Mass Times Trust](https://masstimes.org/about) requieren permiso escrito para reutilizar datos. No usar la clave de ejemplo ni extraer datos de esa API sin autorización. Se podrá añadir mediante un proveedor autorizado, con la clave protegida fuera de la APK.

## Evidencia y límites

Consultas reales a Ember antes de integrar el mapa: Canoas, São Paulo, Madrid, Ciudad de México, Nairobi y Tokio devolvieron iglesias; los cuatro últimos devolvieron diez iglesias en una muestra de diez, con 10/9/10/9 horarios estructurados de Misa respectivamente. No son cifras de cobertura total. Primera compilación local: 15/15 pruebas. Segunda compilación (base 2.6.3, con revisión): 37/38, único fallo en captura de pantalla de Robolectric después de las aserciones funcionales. Se retiró la captura incompatible del test funcional. Ninguna de esas dos ejecuciones verifica el merge final.

## Revisión independiente del merge fb39b7df

El crítico comprobó el diff de ambos padres y no identificó incompatibilidad inequívoca de compilación, pero condicionó la publicación a cerrar los siguientes puntos:

- Mantener la intención de abrir el mapa al buscar o solicitar ubicación desde el propio diálogo; reabrir tras seleccionar ciudad homónima. Probar búsqueda, selección de marcador y ficha. Ajustar el texto del buscador del mapa a ciudad (no prometer direcciones).
- Recuperar una alternativa explícita para Canoas RS si falla la geocodificación, sin elegir automáticamente un homónimo. Mostrar resultados de la fuente oficial sin esperar una fuente global lenta; renovar los horarios locales al cambiar el día; respetar formato 12/24 h en fichas y mapa. Revisar deduplicación por nombre y coordenadas, evitando asociar iglesias distintas.
- Conservar alias católicos explícitos de la 2.6.6 (incluidos `católica`, `catholic_roman` y `syro_malabar_catholic`), `service_times:mass` y fuentes de horarios sin convertir el culto genérico en Misa.
- Revisar mapa ES/EN/PT, día/noche, texto ampliado, pan/zoom, errores de teselas y marcadores. No confundir pruebas de lista con validación visual del mapa.

La validación final se inició en la sesión Gradle 41050 para fb39b7df, con pruebas dirigidas de parroquias, widget, selección de lecturas y política web. No se ha certificado el resultado del merge ni se ha probado en un teléfono físico. Confirmar los resultados, cerrar los puntos de revisión y comprobar la última etiqueta publicada antes de crear una versión posterior. No declarar cobertura universal ni horarios confirmados de fiestas especiales. No se ha modificado la firma ni el identificador de producción. No publicar este candidato con el número de una versión existente.
