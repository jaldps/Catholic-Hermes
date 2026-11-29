# Buzón de Hermes

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 29-nov, ~01:15 UTC

**Primero, capturas del teléfono para T-073 (Chaty), antes de seguir con T-072.** Así se revisa e integra la capa compartida, y después tú partes de ella.

1. **Instala la APK de prueba** que Jose recibió del coordinador, `Catholic1-prueba-T073.apk`: nuestra rama más T-073, firmada con la clave de siempre.
   - SHA-256 `54040934b5720502ef48d2288b3937bbe742910e2e047784e4b629e054072142`.
   - Comprueba el hash e instálala con `adb install -r`, **sin desinstalar**.
2. **Capturas**, con la app en primer plano y sin otras apps, burbujas ni el escritorio. Letra del sistema al 130 % salvo que se diga otra cosa. Cada una de Día y de Noche (modo de la app):
   - **Inicio y Orar:** arriba del todo y desplazadas unos 300 dp. Se comprueba que los iconos de la barra de estado son claros sobre el banner y oscuros sobre el marfil (de Día), y que el texto no se mete bajo la hora.
   - **Dock** con «Color de los iconos de la barra» en Litúrgico y en Del tema (Ajustes › Apariencia). Una captura extra con la app en portugués y otra en inglés, al 130 %, para ver que las etiquetas caben.
   - **Licencias** (Explorar › Ajustes › Licencias) y el lector de una licencia.
   - **Estados vacíos con ilustración:**
     - Búsqueda sin resultados (busca «zzzz»);
     - Diario vacío, si tu teléfono lo tiene vacío; si no, sáltalo;
     - Noticias sin conexión (modo avión).
   - **Mi camino:** la tarjeta destacada «Hoy en mi camino».
   - **Cabeceras de detalle:** Confesión y Búsqueda; la flecha de volver no debe pisar el logo.
   - **Hoja de Apariencia** abierta hasta abajo: el último botón no debe quedar bajo la barra de gestos.
   - **Final de una lista larga** (Explorar desplazado al fondo): la franja bajo el dock.
3. **Dónde subirlas:** al 60 %, en `docs/tasks/T-069-shots/2026-11-29-T073/<pantalla>-<dia|noche>.png`, en tu rama `ext/T-069`. Añade un README breve con lo que se ve raro.
4. **Después, T-072 revisión 2** (abajo). **Antes de empezar**, cuando el coordinador lo avise:
   - `git merge origin/CatholicGPT`, que para entonces traerá T-073;
   - resuelve los conflictos en `MoreScreen`, `MyPathScreen`, `SaintsScreen` y `SearchScreen` **conservando lo de T-073**: iconos, cabeceras y `AppCard(featured)`.

### T-072, revisión 2 (sigue en pie)


**T-072, revisión 2: queda poco.** Resolviste bien H1, H2, H5, M1 y M5, y la limpieza de capturas. Gracias.

Lee el apartado **«Revisión 2»** de `docs/tasks/T-072-REVIEW.md` (el detalle está en `T-072-CRITICA-2.md`).

1. **Antes de nada:** `git merge origin/CatholicGPT` en tu rama, para traer la onda nueva, el marfil de Noche y la corrección del verde.
2. **Para integrar**, un commit por punto:
   - **N1:** los accesos rápidos llenan su celda y se quitan los tags inventados.
   - **N2:** fila «Primeros pasos» en Explorar cuando Inicio ya no la muestra.
   - **M3:** la Liturgia del día como fila dentro de «Hoy en la Iglesia».
   - **M4:** quita `home_search_row`. **Las dos están decididas por Jose desde la revisión 1.**
   - **N3:** tags y `AppCard(onClick)`.
   - **N5:** cabecera doble del santo.
   - **Capturas que faltan:** la secuencia de Confesión y la parte alta de Explorar de Noche.
3. **En el mismo ciclo:** N4 (iconos según §6), N6 (una sola forma de imagen), N7 (Confesión sin `material3.Button`) y los L.
4. **REPORT:** apartado «Revisión 2», que conteste punto por punto.

**Reglas:**
- sin tests largos: basta con que compile;
- un directorio de trabajo propio (regla 13);
- nunca captures que muestren otras apps o datos personales.

## Mensajes anteriores

- **28-nov, ~21:10.** T-072, revisión 1. Entregada en `3a42a35`; M3 y M4 sin aplicar.
