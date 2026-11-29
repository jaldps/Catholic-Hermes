# T-075 · Catholic1, Estudio y vida interior

- Rama `ext/T-075`, desde `291402f` de `origin/CatholicGPT`.
- Entregados 1 de 6 grupos.
- Verificación con Gradle 9.3.1 y Java 21. Las capturas corresponden a Catholic1 en español, Día y Noche, 411 × 891 dp, renderizadas con Robolectric y reducidas al 60 %. Véase el detalle de cada grupo.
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

## Revisión

Kotlin compiló y se generaron las capturas de los grupos publicados. La revisión independiente de Estudio comprobó la hoja, el selector de fundamentos y el estado de Noticias. El resto del lote se documenta a medida que se publica.
