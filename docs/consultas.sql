-- =====================================================================
-- SmartChef · tres consultas SQL de ejemplo que responden a preguntas del cliente
-- (son la base de las consultas nativas del proyecto). Ejecútalas con psql o DBeaver.
-- =====================================================================

-- 1) "Dime qué recetas puedo hacer con casi todo lo que tengo, y qué me falta" (Julián, id 4)
--    Solo recetas con MÁS del 50 % de ingredientes disponibles y sin contar los caducados.
SELECT r.id, r.titulo,
       COUNT(*)                                                        AS ingredientes_totales,
       COUNT(*) FILTER (WHERE d.id IS NOT NULL)                        AS ingredientes_disponibles,
       ROUND(100.0 * COUNT(*) FILTER (WHERE d.id IS NOT NULL) / COUNT(*), 1) AS porcentaje
FROM recetas r
JOIN recetas_ingredientes ri ON ri.receta_id = r.id
LEFT JOIN despensas d
       ON d.ingrediente_id = ri.ingrediente_id
      AND d.usuario_id = 4
      AND (d.fecha_caducidad IS NULL OR d.fecha_caducidad >= CURRENT_DATE)
WHERE r.activa
GROUP BY r.id, r.titulo
HAVING COUNT(*) FILTER (WHERE d.id IS NOT NULL) * 2 > COUNT(*)
ORDER BY porcentaje DESC;

-- 2) "¿Cuántas calorías he comido cada día de esta semana?" (Julián, id 4)
SELECT fecha,
       COALESCE(SUM(calorias), 0) AS calorias,
       COUNT(*)                   AS comidas
FROM registros_comida
WHERE usuario_id = 4
  AND fecha >= DATE_TRUNC('week', CURRENT_DATE)
  AND fecha <  DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '7 days'
GROUP BY fecha
ORDER BY fecha;

-- 3) "¿Qué recetas se cocinan y se guardan más?" (informe para el equipo de SmartChef)
SELECT r.id, r.titulo,
       COUNT(DISTINCT rc.id) AS veces_cocinada,
       COUNT(DISTINCT cr.id) AS veces_guardada
FROM recetas r
LEFT JOIN registros_comida rc ON rc.receta_id = r.id
LEFT JOIN colecciones_recetas cr ON cr.receta_id = r.id
GROUP BY r.id, r.titulo
ORDER BY veces_cocinada DESC, veces_guardada DESC, r.titulo
LIMIT 10;
