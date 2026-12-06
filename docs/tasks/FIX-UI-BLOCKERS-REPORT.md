# FIX-1 · Bloqueantes de interfaz

Base: `origin/CatholicGPT` en `ba1e0f66`. Rama `ext/fix-ui-blockers`.

- **Explorar.** Santos aparece en Descubre. Las entradas que aporte el anfitrión y no estén en un grupo conocido se conservan en su sección original. Los cursos y planes aparecen una sola vez. Confesión se encuentra en Mi camino.
- **Versiones.** La pantalla usa el encabezado de detalle compartido, con la imagen de Biblia.
- **Orar.** Las referencias a las coronillas en portugués usan «terço». La tarjeta de la Divina Misericordia muestra el nombre completo en los tres idiomas. En pantallas estrechas con texto grande las tarjetas pasan a una columna para que «Misericordia» conserve la palabra completa. El barrido encontró 10 usos de «coroinha» como devoción y cuatro usos correctos que se refieren a monaguillos.
- **Primeros pasos.** Citas bíblicas y del Catecismo localizadas, y enlaces a las ediciones del Catecismo y del Código de Derecho Canónico en cada idioma. El primer paso conserva su acceso directo al pasaje.
- **Confesión.** La lista vacía prescinde de la acción de borrado. Se mantiene el nombre completo de la pestaña Sacramento con un ajuste de espacio. La prueba navega desde Mi camino, verifica la protección de ventana, abre el diálogo y confirma el borrado.
- **Recordatorios.** Cuando Android no permite notificaciones, la pantalla cuenta recordatorios programados y muestra cómo volver a activarlas.
- **Tentaciones.** La explicación de privacidad menciona la exportación de una copia de seguridad. El registro y sus hojas de captura activan la protección de sus ventanas.

## Validación

- Compilación Kotlin aprobada. Pasaron **18 casos dirigidos**. `MoreEntriesTest` pasó en vertical y horizontal. Pasaron también `DesignNavigationTest`, `HomePrayerMomentNavigationTest`, `JournalTemptationInteractionTest`, `NoticeUiTest` y `ConfessionInteractionTest`.
- Las seis variantes de `AppNavigationTest` se detuvieron al buscar `read_mass_full_button` en Inicio. Esa etiqueta de la ruta antigua ya falta en el código de la base `ba1e0f66`. El bloqueo se conserva en el informe para la revisión del coordinador.
- Confesión pasó sus tres casos tras situar las filas y activar sus acciones semánticas. Verifiqué `FLAG_SECURE` en la pantalla y el diálogo de borrado, y su retirada al salir. La prueba de tentaciones comprobó la bandera en la actividad y en la ventana de registro de una victoria.

## Capturas comparativas

Cada fila enlaza dos láminas de antes y después. Las capturas se renderizaron en Robolectric con datos sintéticos. La de borrado incluye la ventana real del diálogo sobre una pregunta marcada de ejemplo. A 360 dp y 130 %, se lee «Sacramento» entero y Orar deja ver la segunda tarjeta al desplazar la lista. Validación en el arnés de Android.

| Configuración | Navegación y lectura | Confesión, recordatorios y privacidad |
| --- | --- | --- |
| ES, día | [Lámina 1](fix-ui-blockers-shots/es-dia-1.webp) | [Lámina 2](fix-ui-blockers-shots/es-dia-2.webp) |
| ES, noche | [Lámina 1](fix-ui-blockers-shots/es-noche-1.webp) | [Lámina 2](fix-ui-blockers-shots/es-noche-2.webp) |
| PT-BR, día | [Lámina 1](fix-ui-blockers-shots/pt-dia-1.webp) | [Lámina 2](fix-ui-blockers-shots/pt-dia-2.webp) |
| ES, 360 × 780 dp al 130 % | [Lámina 1](fix-ui-blockers-shots/es-130-1.webp) | [Lámina 2](fix-ui-blockers-shots/es-130-2.webp) |

Para repetir una configuración, el arnés `FullAppScreenshotTest` admite `-Pshots.details=fix-one` con `-Pshots.only=more,bible_versions,prayers,beginner,confession,reminders,my_path`. Usar `appleLight` o `appleDark` según la apariencia. La muestra al 130 % usa `-Pshots.width=360 -Pshots.height=780 -Pshots.scale=1.3`.

Fuentes de Primeros pasos, cotejadas en su idioma. [Catecismo ES](https://www.vatican.va/archive/catechism_sp/index_sp.html) · [Catecismo EN](https://www.vatican.va/archive/ENG0015/_INDEX.HTM) · [Catecismo PT](https://www.vatican.va/archive/cathechism_po/index_new/prima-pagina-cic_po.html) · [Código ES](https://www.vatican.va/archive/cod-iuris-canonici/cic_index_sp.html) · [Código EN](https://www.vatican.va/archive/cod-iuris-canonici/cic_index_en.html) · [Código PT](https://www.vatican.va/archive/cod-iuris-canonici/portuguese/codex-iuris-canonici_po.pdf).
