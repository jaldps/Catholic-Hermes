# T-075 · Catholic1, Estudio y vida interior

- Rama `ext/T-075`. Arrancó desde `291402f` e incorporó `8b57fbd` de `origin/CatholicGPT` (2.1.0) siguiendo el buzón.
- Entregados 5 de 6 grupos.
- Verificación con Gradle 9.3.1 y Java 21. Las capturas corresponden a Catholic1 en español, Día y Noche, 411 × 891 dp, renderizadas con Robolectric y reducidas al 60 %. Las imágenes se hicieron antes del merge de 2.1.0, que ajusta la barra compacta compartida.
- La captura de Noticias guardadas usa la pantalla aislada con un fallo de DNS inyectado y un artículo de prueba. En Noche, el PNG con canal alfa se compuso sobre el color de lienzo de Catholic1. El diario, los hábitos y las tentaciones usan datos de prueba.
- Las capturas cubren un teléfono vertical de referencia. Quedan por comprobar un teléfono físico y las aperturas de Mapas o de Ajustes del sistema.

## 1. Estudio

Doctrina e Historia usan encabezados de grupo y pozos de icono. «Profundizar» abre una hoja en tipografía de lectura, con la síntesis a la vista y las fuentes completas en la hoja. Se preserva el selector de fundamentos de las 101 preguntas. La tarjeta para retomar desaparece solo cuando abre la misma pregunta que la tarjeta del día. Noticias conserva el error ilustrado de T-073 y guarda el último feed con artículos por idioma. El aviso de desconexión se usa para fallos reconocibles de DNS o de acceso a la red; los demás fallos muestran un aviso de noticias guardadas.

- [doctrina dia](T-075-shots/estudio/doctrina-dia.png)
- [doctrina noche](T-075-shots/estudio/doctrina-noche.png)
- [fundamentos dia](T-075-shots/estudio/fundamentos-dia.png)
- [fundamentos noche](T-075-shots/estudio/fundamentos-noche.png)
- [historia dia](T-075-shots/estudio/historia-dia.png)
- [historia noche](T-075-shots/estudio/historia-noche.png)
- [noticias error dia](T-075-shots/estudio/noticias-error-dia.png)
- [noticias error noche](T-075-shots/estudio/noticias-error-noche.png)
- [noticias guardadas dia](T-075-shots/estudio/noticias-guardadas-dia.png)
- [noticias guardadas noche](T-075-shots/estudio/noticias-guardadas-noche.png)
- [preguntas dia](T-075-shots/estudio/preguntas-dia.png)
- [preguntas noche](T-075-shots/estudio/preguntas-noche.png)
- [profundizar dia](T-075-shots/estudio/profundizar-dia.png)
- [profundizar noche](T-075-shots/estudio/profundizar-noche.png)
- [respuesta dia](T-075-shots/estudio/respuesta-dia.png)
- [respuesta noche](T-075-shots/estudio/respuesta-noche.png)

## 2. Hábitos y Tentaciones

Anillo de 72 dp con trazo de 4 dp, cifra legible y descripción del progreso. Las filas de virtudes tienen pozo de icono y las fuentes de la guía quedan en una tarjeta. El segmento activo usa marino de Día y marfil de Noche. El calendario distingue las fechas futuras para lectores de pantalla y las cantidades de registro mediante marcas además del contraste. La transición de mes respeta la reducción de movimiento. Los recuentos usan singular y plural también en el resumen y en la etiqueta accesible.

- [calendario caidas dia](T-075-shots/habitos/calendario-caidas-dia.png)
- [calendario caidas noche](T-075-shots/habitos/calendario-caidas-noche.png)
- [calendario fidelidad dia](T-075-shots/habitos/calendario-fidelidad-dia.png)
- [calendario fidelidad noche](T-075-shots/habitos/calendario-fidelidad-noche.png)
- [calendario tentaciones dia](T-075-shots/habitos/calendario-tentaciones-dia.png)
- [calendario tentaciones noche](T-075-shots/habitos/calendario-tentaciones-noche.png)
- [guia tentacion dia](T-075-shots/habitos/guia-tentacion-dia.png)
- [guia tentacion noche](T-075-shots/habitos/guia-tentacion-noche.png)
- [habitos dia](T-075-shots/habitos/habitos-dia.png)
- [habitos noche](T-075-shots/habitos/habitos-noche.png)
- [tentaciones dia](T-075-shots/habitos/tentaciones-dia.png)
- [tentaciones noche](T-075-shots/habitos/tentaciones-noche.png)

## 3. Vida interior

Las prácticas se presentan como filas con nombre y descripción. Las sugerencias de primera entrada usan la misma fila junto a la ilustración del diario vacío. El acceso a Confesión queda después del diario para que la primera entrada tenga prioridad. Se conserva la lógica de diario y del cuestionario, incluidos los estados accesibles de las respuestas.

- [diario vacio dia](T-075-shots/vida-interior/diario-vacio-dia.png)
- [diario vacio noche](T-075-shots/vida-interior/diario-vacio-noche.png)
- [practicas dia](T-075-shots/vida-interior/practicas-dia.png)
- [practicas noche](T-075-shots/vida-interior/practicas-noche.png)
- [preguntas de fe dia](T-075-shots/vida-interior/preguntas-de-fe-dia.png)
- [preguntas de fe noche](T-075-shots/vida-interior/preguntas-de-fe-noche.png)

## 4. Calendario, Santuarios y Parroquias

Las celebraciones y los santuarios usan los iconos de calendario y ubicación. El color litúrgico de la celebración se lee como texto. Los destinos de Mapas se anuncian antes de abrirlos. Los accesos de Misa, Confesión y Adoración tienen filas que muestran que abren Google Maps.

- [abrir mapa dia](T-075-shots/calendario-parroquias/abrir-mapa-dia.png)
- [abrir mapa noche](T-075-shots/calendario-parroquias/abrir-mapa-noche.png)
- [calendario liturgico dia](T-075-shots/calendario-parroquias/calendario-liturgico-dia.png)
- [calendario liturgico noche](T-075-shots/calendario-parroquias/calendario-liturgico-noche.png)
- [parroquias dia](T-075-shots/calendario-parroquias/parroquias-dia.png)
- [parroquias noche](T-075-shots/calendario-parroquias/parroquias-noche.png)
- [santuarios dia](T-075-shots/calendario-parroquias/santuarios-dia.png)
- [santuarios noche](T-075-shots/calendario-parroquias/santuarios-noche.png)

## 5. Recordatorios y Avisos

Las filas reúnen el nombre, el horario y el interruptor. Tocar el cuerpo de la fila abre la edición; el interruptor conserva su acción y su etiqueta. En horizontal, los recordatorios diarios conservan la composición anterior. La tarjeta de permisos da prioridad a las notificaciones. Se mantuvo el cálculo de las notificaciones y los días de precepto.

- [avisos dia](T-075-shots/recordatorios/avisos-dia.png)
- [avisos noche](T-075-shots/recordatorios/avisos-noche.png)
- [interruptores dia](T-075-shots/recordatorios/interruptores-dia.png)
- [interruptores noche](T-075-shots/recordatorios/interruptores-noche.png)
- [recordatorios dia](T-075-shots/recordatorios/recordatorios-dia.png)
- [recordatorios noche](T-075-shots/recordatorios/recordatorios-noche.png)

## Revisión

Kotlin compiló y se generaron las capturas de los grupos publicados. La revisión independiente de Estudio comprobó la hoja, el selector de fundamentos y el estado de Noticias. El resto del lote se documenta a medida que se publica.
