# Seguimiento (V00)

Base comprobada el 20-12-2026: `origin/CatholicGPT` = `29b52a74` (2.6.17, código 98), la misma que revisó el plan.
Sin trabajo abierto de otros sobre los mismos archivos. Rama de integración: `ext/vida-catolica`.
CI: «Vida check» (`.github/workflows/vida-check.yml`) en cada push a `ext/vida-**`; cada encargo lista sus pruebas
en `ci/pruebas/<id>.txt`. Publicar (versión y fusión en CatholicGPT) solo con el sí de Jose.

| ID | Responsable | Rama | Estado inicial | Estado | Informe y SHA | Decisión |
|---|---|---|---|---|---|---|
| C01 | Claude (coordinador) | ext/vida-c01 | vigente (claves feriales en memorias, `profileSaintFor` por nombre) | en curso | — | — |
| C01 títulos | Hermes (h2) | ext/vida-c01-titulos | vigente (Tomás ES «obispo», Fabián PT «pap») | brief listo | — | — |
| C02 | Claude | ext/vida-c02 | vigente | tras C01 | — | — |
| C03 | Claude | ext/vida-c03 | vigente | tras C02 y F01 | — | — |
| C04 | Claude | ext/vida-c04 | requiere evidencia | después | — | — |
| M01 | Claude | ext/vida-m01 | requiere caracterización | tras C01 | — | — |
| M02 | Claude | ext/vida-m02 | requiere caracterización (`lessonsStart` = encabezado + 1 + guía) | en curso | — | — |
| M03 | Claude | ext/vida-m03 | mejora | tras M01, M02 | — | — |
| A01 | Hermes (h3) Padre Nuestro; Claude Evangelio | ext/vida-a01 | vigente (`prayersInitialPrayerId = null`) | brief listo | — | — |
| A02 | Claude | ext/vida-a02 | requiere caracterización | tras C03 | — | — |
| A03 | Claude | ext/vida-a03 | mejora | tras A01, M01 | — | — |
| A04 | Claude | ext/vida-a04 | requiere caracterización | en curso | — | — |
| A05 | — | — | piloto P2 | aplazado | — | — |
| F01 | Hermes (h1) | ext/vida-f01 | vigente (icono Verified, «indulgencia plenaria que ofrecen») | brief listo | — | — |
| F02 | Otra instancia de Claude (Opus) | ext/vida-f02 | vigente | brief listo | — | — |
| F03 | Hermes (h4) paso 1; resto aplazado | ext/vida-f03-busqueda | vigente (`worldMatches` sin patronazgos) | brief listo | — | — |
| F04 | — | — | piloto P2 | aplazado | — | — |
| V01 | Claude + crítico | ext/vida-catolica | — | por lote | — | — |
