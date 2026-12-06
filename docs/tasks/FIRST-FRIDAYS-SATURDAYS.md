# Primeros viernes y primeros sábados · seguimiento (Chaty, tras FIX-2 y el lote 1 de santos)

## Por qué (justificación que pidió Jose)

**Doctrinal.** Las dos prácticas son devociones aprobadas, y el Magisterio las recomienda como forma de reparación y de vida eucarística y mariana. No son obligaciones.
- **Primeros viernes (Sagrado Corazón):**
  - Pío XI, *Miserentissimus Redemptor* (1928), recomienda la comunión reparadora y las prácticas de reparación al Corazón de Jesús.
  - Pío XII, *Haurietis aquas* (1956), da la base teológica del culto al Sagrado Corazón.
  - El *Directorio sobre la piedad popular y la liturgia* (2001) trata esta devoción (n. 166–173) y la práctica de los primeros viernes.
  - La «gran promesa» procede de las cartas de santa Margarita María Alacoque: es revelación privada y se presenta así.
- **Primeros sábados (Inmaculado Corazón de María):**
  - Nacen de la aparición a sor Lucía en Pontevedra (1925), ligada a Fátima, cuyo culto aprobó el obispo de Leiria en 1930.
  - El *Directorio* trata el Inmaculado Corazón (n. 174).
  - La práctica son cinco sábados con confesión, comunión, rosario y quince minutos de meditación, con intención reparadora.
- **Comprobación de citas:** Chaty verifica cada número del *Directorio* y cada cita en vatican.va antes de usarla. Si un número no coincide, se corrige o se quita.

**Práctica.** Las dos se viven por **meses seguidos**: nueve primeros viernes y cinco primeros sábados. Es fácil perder la cuenta o no recordar la fecha. Un seguimiento discreto ayuda justo en eso:
- avisa la víspera;
- marca el mes;
- muestra cuántos van;
- recuerda las condiciones.

La app ya tiene el contenido de las promesas (`SacredHeartPromisesData.kt`) y la devoción del Inmaculado Corazón. Faltaba la parte práctica.

## Qué hacer (rama `ext/first-fridays` en el fork)

1. **Datos locales, solo en el dispositivo.**
   - Por práctica (`FIRST_FRIDAYS` / `FIRST_SATURDAYS`) se guarda:
     - la fecha de inicio;
     - los meses marcados como cumplidos.
   - **No se guarda nada sobre la confesión**: las condiciones se muestran como guía y no se registran.
   - Va en DataStore y entra en la copia de seguridad, como el resto del progreso.
2. **Pantalla «Primeros viernes y sábados».**
   - Se entra desde Mi camino → Prácticas y desde la ficha de cada devoción (Sagrado Corazón e Inmaculado Corazón).
   - Usa los wrappers de `AppComponents.kt`, con banner y título según AGENTS.md.
   - Por práctica:
     - **qué es**, en dos frases;
     - **condiciones**, en una lista breve con su fuente;
     - **la promesa**, citada y presentada como revelación privada, nunca como garantía;
     - **el progreso**: «3 de 9»;
     - **la próxima fecha**, calculada en la app;
     - el botón **«Marcar este mes»**, que solo está activo el primer viernes o sábado y en los días siguientes del mismo mes;
     - **«Empezar de nuevo»**, con confirmación (`destructive`).
   - **Si se rompe la serie** (se salta un mes), se dice con suavidad, sin culpa, y se ofrece empezar de nuevo.
3. **Aviso:** `NoticeType.FIRST_FRIDAY_SATURDAY`, la víspera a las 19:00.
   - Solo si hay una serie activa; apagado por defecto.
   - El texto viene de la guía de avisos.
   - Se coordina con Codex, porque toca `NoticeSelector`: los dos trabajan en ramas distintas y el coordinador resuelve el merge.
4. **Textos:**
   - ES/EN/PT-BR;
   - las condiciones y las promesas, con su fuente;
   - ningún texto de oración compuesto. El acto de reparación, solo si existe con fuente, por ejemplo la oración de reparación de *Miserentissimus Redemptor*.
5. **Tests y capturas:**
   - cálculo de fechas: primer viernes y primer sábado de cada mes de 2026–2028;
   - serie rota;
   - marcar fuera de plazo;
   - copia de seguridad, ida y vuelta;
   - capturas en ES/EN/PT, Día y Noche, y ES al 130 %.
6. **Entrega:** `FIRST-FRIDAYS-REPORT.md` con las fuentes de cada afirmación. El coordinador revisa con el crítico Opus.
