# T-075b · Ajustes de la revisión de Estudio y vida interior

Rama `ext/T-075b`, desde `3aaf74e` de `origin/CatholicGPT`. Cambios solicitados en [T-075-REVIEW.md](T-075-REVIEW.md).

- Primeros pasos usa el cáliz para Misa. Historia usa la familia de Historia para los cismas. Fuentes usa el icono de Estudio.
- Parroquias usa un pozo por destino y un indicador externo de 16 dp. Las búsquedas intentan abrir Google Maps, luego cualquier app que gestione `geo:` y, por último, Google Maps en la web.
- Los recuentos del calendario usan marcas de 3,5 dp y la selección una barra de 12 × 2 dp. El selector de victorias y caídas usa el fondo hundido del tema.
- Las acciones de Recordatorios y Avisos viven en la fila interior, con etiquetas de activación en ES, EN y PT. Los interruptores conservan su acción y su etiqueta. La hoja de precepto recibe el icono de calendario explícitamente.
- Las celebraciones próximas muestran fecha corta y rango en el subtítulo. Las referencias y las indicaciones de ayuno o abstinencia siguen a la vista cuando existen. El lector de pantalla recibe una descripción con la fecha completa primero y el color litúrgico. La tarjeta de hoy pierde el filete decorativo.
- La vista horizontal de Hábitos da al calendario el panel principal y coloca el anillo con la lista de hábitos en el panel de apoyo desplazable. Diario y Prácticas usan el panel principal. El diario vacío usa filas agrupadas sin separador bajo la última sugerencia.
- Se pulieron los textos de Mapas y Recordatorios y se retiró la descripción redundante del progreso en Primeros pasos.

## Validación

Kotlin compiló y los seis métodos acotados de capturas de `FullAppScreenshotTest` finalizaron correctamente. Se generaron 35 imágenes nuevas al 60 %. Los estados en español cubren Día y Noche. Parroquias y Recordatorios también se capturaron en inglés y en portugués al 130 %. Las capturas horizontales cubren 891 × 411 dp de Día y 800 × 360 dp de Noche.

La hoja de días de precepto se capturó de Noche. La navegación de la muestra equivalente de Día alcanzó el límite de espera del generador. La revisión de la accesibilidad de las filas fue estática. Quedan por comprobar TalkBack, los lanzamientos de Mapas y un teléfono físico.

## Revisión independiente

GPT‑6.2 Astra, en solo lectura, revisó código y capturas porque Opus no estaba disponible. La revisión detectó que dos columnas se comprimían en el panel horizontal de apoyo y que los detalles de las próximas celebraciones quedaban solo en la descripción accesible. Las correcciones se ven en las capturas adjuntas. El crítico observó que «Hábitos de hoy» se repite en el indicador horizontal bajo el encabezado del panel y que el ejemplo de búsqueda de parroquias en portugués se acorta con puntos suspensivos al 130 %.

## Capturas

- [beginner-pasos-dia](T-075b-shots/beginner-pasos-dia.png)
- [beginner-pasos-noche](T-075b-shots/beginner-pasos-noche.png)
- [habits-virtues-horizontal-dia](T-075b-shots/habits-virtues-horizontal-dia.png)
- [habits-virtues-horizontal-noche](T-075b-shots/habits-virtues-horizontal-noche.png)
- [habits-virtues-marcas-dia](T-075b-shots/habits-virtues-marcas-dia.png)
- [habits-virtues-marcas-noche](T-075b-shots/habits-virtues-marcas-noche.png)
- [habits-virtues-virtudes-dia](T-075b-shots/habits-virtues-virtudes-dia.png)
- [habits-virtues-virtudes-noche](T-075b-shots/habits-virtues-virtudes-noche.png)
- [parishes-dia](T-075b-shots/parishes-dia.png)
- [parishes-en-dia](T-075b-shots/parishes-en-dia.png)
- [parishes-noche](T-075b-shots/parishes-noche.png)
- [parishes-pt-130-noche](T-075b-shots/parishes-pt-130-noche.png)
- [pilgrimage-habits-dia](T-075b-shots/pilgrimage-habits-dia.png)
- [pilgrimage-habits-noche](T-075b-shots/pilgrimage-habits-noche.png)
- [questions-fuentes-dia](T-075b-shots/questions-fuentes-dia.png)
- [questions-fuentes-noche](T-075b-shots/questions-fuentes-noche.png)
- [questions-hoja-dia](T-075b-shots/questions-hoja-dia.png)
- [questions-hoja-noche](T-075b-shots/questions-hoja-noche.png)
- [questions-profundizar-dia](T-075b-shots/questions-profundizar-dia.png)
- [questions-profundizar-noche](T-075b-shots/questions-profundizar-noche.png)
- [reminders-dia](T-075b-shots/reminders-dia.png)
- [reminders-en-dia](T-075b-shots/reminders-en-dia.png)
- [reminders-noche](T-075b-shots/reminders-noche.png)
- [reminders-precepto-noche](T-075b-shots/reminders-precepto-noche.png)
- [reminders-pt-130-noche](T-075b-shots/reminders-pt-130-noche.png)
- [spiritual-life-dia](T-075b-shots/spiritual-life-dia.png)
- [spiritual-life-horizontal-dia](T-075b-shots/spiritual-life-horizontal-dia.png)
- [spiritual-life-horizontal-noche](T-075b-shots/spiritual-life-horizontal-noche.png)
- [spiritual-life-noche](T-075b-shots/spiritual-life-noche.png)
- [study-doctrine-pecado-dia](T-075b-shots/study-doctrine-pecado-dia.png)
- [study-doctrine-pecado-noche](T-075b-shots/study-doctrine-pecado-noche.png)
- [study-doctrine-vicios-dia](T-075b-shots/study-doctrine-vicios-dia.png)
- [study-doctrine-vicios-noche](T-075b-shots/study-doctrine-vicios-noche.png)
- [study-history-cismas-dia](T-075b-shots/study-history-cismas-dia.png)
- [study-history-cismas-noche](T-075b-shots/study-history-cismas-noche.png)
