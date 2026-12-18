-- Contadores de narración de Catholic1 (c1.n.*): valor acumulado por proceso y momento.
SELECT t.name AS contador, p.name AS proceso, c.ts AS ts, CAST(c.value AS INT) AS valor
FROM counter c
JOIN process_counter_track t ON c.track_id = t.id
JOIN process p USING (upid)
WHERE t.name GLOB 'c1.*'
ORDER BY c.ts;
