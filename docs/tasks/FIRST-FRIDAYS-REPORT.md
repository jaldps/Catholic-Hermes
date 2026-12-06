# Primeros viernes y sábados · Chaty

## Entrega parcial 1

Base oficial: `46371d9c`. Primer paso: lógica de calendario independiente de Android, dos prácticas de nueve y cinco meses consecutivos, estados sin iniciar/activa/rota/completa, marca idempotente solo dentro del mes que corresponde y reinicio explícito. Se permite iniciar después del primer viernes/sábado y anotar ese mes si la persona ya realizó la práctica; no se permite registrar meses anteriores ni recuperar una serie rota con marcas fuera de plazo. Es una decisión de registro, no un criterio sobre el cumplimiento espiritual de las condiciones. No se guarda información de confesión.

Se añaden pruebas de fechas para los 36 meses de 2026–2028 y ambas prácticas, plazo, meses omitidos, reinicio, cruces de año y finalización. No se ejecuta testDebugUnitTest por la regla 11. Todavía no se ha compilado Android ni se han tomado capturas.

Validación de esta entrega parcial: compilación aislada de los dos archivos Kotlin (lógica y fuente de pruebas) con el compilador 2.2.10 ya presente en la caché Gradle y JDK 21, sin invocar Gradle ni ejecutar pruebas; código de salida 0. No equivale a una compilación completa de la aplicación.

Pendiente: DataStore y copia de seguridad con validación; pantalla y accesos; aviso 19:00 local opt-in; textos trilingües y contraste de fuentes primarias del Directorio, encíclicas y documentación de Fátima y del Sagrado Corazón; pruebas de copia de seguridad y capturas. Esta entrega parcial no presenta ninguna promesa ni oración nueva ni habilita todavía una función visible.
