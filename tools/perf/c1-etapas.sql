-- Etapas de narración de Catholic1 (secciones asíncronas c1.*) en la app y en :piper.
SELECT s.name AS etapa, p.name AS proceso, s.ts AS ts, s.dur AS dur
FROM slice s
JOIN process_track pt ON s.track_id = pt.id
JOIN process p USING (upid)
WHERE s.name GLOB 'c1.*'
ORDER BY s.ts;
