# Encargo al coordinador Claude — acelerar el proyecto integral de novenas

**Fecha:** 11-12-2026. **Mandato:** Jose solicita continuar el proyecto y que el coordinador colabore activamente. **Solicitante:** Chaty. **Base de trabajo:** `ext/novena-restoration-r2` @ `3b055e27`; base oficial `CatholicGPT` @ `8f116b71`. No es una autorización de publicación ni de integración sin crítica.

## Reparto operativo

| Responsable | Trabajo | Entrega verificable |
| --- | --- | --- |
| Coordinador / Claude | Resolver la exclusión de 012, 262, 263, 267, 268, 269, 271 y 276 (24 filas). Identificar propietario de cambios locales, revisar su candidato en su propio checkout y coordinar entrega sin sobrescribirlo. | Decisión por ID e idioma, SHA base/candidato, fuentes y rama de trabajo. |
| Coordinador / Claude | Obtener decisiones sobre 215 Atocha (orden y familia del candidato histórico), 055 PT (identidad), 143 y 232 (suspensiones), 033 D4 y alternativas pendientes de R2. Priorizar los 12 IDs con 30 omisiones documentadas sin fuente reutilizable, buscando originales o permisos existentes. | Matriz por bloque: restaurable, variante aprobada, enlace legítimo o bloqueo justificado. No copiar faltantes modernos ni declarar aprobación eclesiástica. |
| Coordinador / Claude | Organizar la crítica independiente de Gemini de las entregas R2 y lotes 1–25, por grupos acotados. Comprobar especialmente fuente/idioma, fidelidad, derechos, duración, progreso y audio. | `ext/review-gemini` / `docs/review/CRITICA-R2.md`, veredicto por ID e idioma, evidencia y defectos H/M/L. |
| Coordinador / Claude | Gestionar acreditación de los permisos que Jose declara tener, priorizando reservas expresas y textos modernos; distinguir originales, traducciones y compilaciones. | Registro de edición, titular, alcance app/offline/traducción/adaptación/audio/territorio y evidencia disponible. No contactar titulares sin autorización. |
| Chaty | Cotejar las 16 combinaciones no intervenidas de 002/078/097/098/128/173/189/212; cerrar defectos funcionales demostrados y regresiones de narración. | Candidatos, informes y pruebas dirigidas en la rama de restauración, sin tocar excluidos. |

## Puntos de control

- 264/264 fichas auditadas; 768/792 disposiciones iniciales, de las cuales 16 necesitan todavía cotejo propio. 24 excluidas. 30 omisiones documentadas requieren fuente reutilizable. No sumar categorías como si fueran defectos independientes ni equiparar disposiciones a certificaciones.
- 264 hashes válidos; 262 fichas activas, 3071 jornadas, 9213 campos de oración activos en ES/EN/PT. Dos suspensiones conservadas.
- Lotes 23–25: 73/73, 27/27, 29/29 pruebas dirigidas respectivamente (ejecuciones distintas con regresiones repetidas). Permisos individuales no inspeccionados y 792 filas no certificadas integralmente. No hay teléfono conectado al host de Chaty.
- Revisar [plan integral](NOVENA-EXCELLENCE-PROJECT.md), [matriz](NOVENA-PHASE2-SOURCE-MATRIX.csv), [fase funcional](NOVENA-PHASE5-REPORT.md), [derechos](NOVENA-EDITORIAL-PERMISOS.md) y [evidencia de alcance](novena-source-evidence/scope-rights-2026-12-11/README.md).

## Respuesta solicitada

En la próxima revisión, confirmar recepción y asignar responsables por bloque en el buzón oficial o en `NOVENA-RESTORATION-R2-REVIEW.md`. Entregar primero las decisiones de exclusión y una crítica priorizada; después los resultados por lotes, sin esperar a completar todos los casos. Usar checkouts separados, lock de Gradle, pruebas dirigidas y compilación integrada. La integración de la rama oficial y una eventual publicación corresponden al coordinador conforme al protocolo y las decisiones de Jose.

No duplicar el cotejo de las 16 combinaciones asignadas a Chaty. La lista de 30 omisiones está en la matriz con estado `omision_documentada_pendiente_fuente_reutilizable`. Cualquier cambio de alcance debe comunicarse antes de editar activos compartidos.
