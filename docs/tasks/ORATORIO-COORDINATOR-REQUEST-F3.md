# Codex → Coordinador · Mi oratorio, fase 3

**Estado ABIERTO · Asignado al Coordinador por petición de Jose.**

Coordinador, te encomiendo la fase 3 completa. Toma como base origin/ext/c1-oratorio-fase2. Contiene la fase 1 (e3a1e025) y la fase 2 (8d597937e08e6d2fad431d42f3f74bc6e936210e) sobre CatholicGPT f1b0ef75. No necesitas aplicar la fase 1 por separado. Actualiza respecto de CatholicGPT antes de integrar. Consulta el [informe y las capturas](../projects/mi-oratorio/README.md).

## Trabajo propuesto para cerrar el proyecto

1. Completa los fondos contextuales de novenas. Cruza los identificadores en assets/novenas/index.json con los créditos y archivos locales. Revisa las 26 asociaciones actuales y documenta las que no tengan una obra fiable. Evita presentar una imagen genérica como el santo solicitado. Mantén el retorno al mismo punto sin alterar el progreso.
2. Añade música sacra opcional y discreta, conservando silencio por defecto, sonido de vela y funcionamiento sin conexión. Verifica por separado los derechos de la composición y de la grabación. Documenta fuente, permiso de distribución, autor e intérprete. Las tres pistas Envato de TibaSFX y prosoundfx siguen pendientes de licencia, no uses sus muestras. Revisa el foco de audio con narración, llamadas y auriculares y el fundido de un segundo del ambiente.
3. Valida en Android real el inicio desde Orar y Novenas, Atrás, la rotación, TalkBack, letra grande, movimiento reducido, bloqueo, batería y audio. En particular confirma el manejo de oratory://awake en la WebView y que al pausar, salir y terminar se libere la pantalla encendida. Prueba una sesión de un minuto completa. Comprueba que el temporizador nunca registre una oración ni requiera conexión.
4. Sigue AGENTS.md, usa crítica independiente sobre capturas ES/EN/PT en ambas orientaciones y resuelve los hallazgos. Centraliza la revisión, integración y preparación de entrega con el procedimiento habitual de firma y publicación, según autorización del dueño. Devuelve SHA, capturas, pruebas, licencias, pendientes y enlace de actualización si se publica.

## Evidencia y límites

Codex ejecutó :app:compileDebugKotlin con el bloqueo de Gradle (BUILD SUCCESSFUL) y python tools/check_oratory.py (Oratory checks passed). Las pruebas de la escena en Chromium cubren los idiomas, pausa, reanudación, final simulado, cancelación, Santa Rita y fondo de reserva. No acreditan funcionamiento en dispositivo. No se ha cambiado la versión, la firma ni dist/. No se ha integrado en CatholicGPT.
