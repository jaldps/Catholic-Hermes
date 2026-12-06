# Primeros viernes y sábados · Chaty

## Entrega parcial 2 · Persistencia y copia de seguridad

Base oficial sincronizada con `origin/CatholicGPT` en `47364223` sin conflictos. Se retoma la rama `ext/first-fridays` tras entregar FIX-5d en su rama independiente.

### Cambios

- `FirstMonthSeriesCodec.kt`: un registro independiente para viernes y otro para sábados, con fecha de inicio ISO y prefijo consecutivo de meses cumplidos. Las claves estables son `first_month_series_fridays` y `first_month_series_saturdays`. No se guardan datos de confesión, intenciones, notas ni información sacramental.
- `UserPreferencesStore.kt`: lectura reactiva desde el DataStore existente y operaciones de inicio, marcado y reinicio mediante `PersonalDataCommands`, atómicas y serializadas con las demás operaciones personales. La lectura distingue un fallo de almacenamiento o un valor inválido de una serie sin iniciar; no sobrescribe un registro inválido silenciosamente. El marcado se valida dentro de la escritura, no solo en la futura UI.
- Las copias existentes incluyen automáticamente ambas claves en el grupo `settings`; no cambia la versión de formato ni la base Room. `BackupValidation.kt` rechaza tipos, claves, fechas y prefijos de meses inválidos. La restauración de reemplazo elimina las series ausentes de la copia; la combinación conserva las series locales cuando una copia antigua no las contiene.
- `BackupPreferences.merge`: para la misma fecha inicial se conserva el prefijo más largo; para fechas diferentes se conserva el inicio más reciente, sin unir series distintas. Esta decisión protege un reinicio posterior frente a una copia antigua. Con solo la fecha civil, dos reinicios hechos el mismo día no pueden distinguirse de dos copias de la misma serie; en ese caso gana el prefijo más largo. No se añade seguimiento temporal adicional.

### Validación

- Se amplían las pruebas de Kotlin puro para codificación reversible, claves conocidas, fechas imposibles, huecos, duplicados, límites y combinación de series. Se añaden dos pruebas en `BackupCoreTest`: exportación/restauración de las dos series, combinación idempotente sin mezclar inicios, rechazo de copia malformada y comportamiento de copias antiguas sin las nuevas claves.
- Compilación aislada satisfactoria de `FirstFridaysProgress.kt`, `FirstMonthSeriesCodec.kt` y `FirstFridaysProgressTest.kt` con Kotlin 2.2.10/JDK 21. No se ejecutaron las pruebas, de acuerdo con la regla 11.
- Pendiente compilación de la aplicación y ejecución de las pruebas de copia en el entorno del coordinador. No se lanzó Gradle porque el checkout t072e mantenía un wrapper activo. No se interrumpió ningún proceso ajeno.
- Pendientes pantalla y accesos, avisos opt-in, textos doctrinales y fuentes comprobadas, validación de UI y capturas. Todavía no se ofrece una función visible ni se considera una entrega final.

## Entrega parcial 1

Base oficial: `46371d9c`. Primer paso: lógica de calendario independiente de Android, dos prácticas de nueve y cinco meses consecutivos, estados sin iniciar/activa/rota/completa, marca idempotente solo dentro del mes que corresponde y reinicio explícito. Se permite iniciar después del primer viernes/sábado y anotar ese mes si la persona ya realizó la práctica; no se permite registrar meses anteriores ni recuperar una serie rota con marcas fuera de plazo. Es una decisión de registro, no un criterio sobre el cumplimiento espiritual de las condiciones. No se guarda información de confesión.

Se añaden pruebas de fechas para los 36 meses de 2026–2028 y ambas prácticas, plazo, meses omitidos, reinicio, cruces de año y finalización. No se ejecuta testDebugUnitTest por la regla 11. Todavía no se ha compilado Android ni se han tomado capturas.

Validación de esta entrega parcial: compilación aislada de los dos archivos Kotlin (lógica y fuente de pruebas) con el compilador 2.2.10 ya presente en la caché Gradle y JDK 21, sin invocar Gradle ni ejecutar pruebas; código de salida 0. No equivale a una compilación completa de la aplicación.

Pendiente: DataStore y copia de seguridad con validación; pantalla y accesos; aviso 19:00 local opt-in; textos trilingües y contraste de fuentes primarias del Directorio, encíclicas y documentación de Fátima y del Sagrado Corazón; pruebas de copia de seguridad y capturas. Esta entrega parcial no presenta ninguna promesa ni oración nueva ni habilita todavía una función visible.
