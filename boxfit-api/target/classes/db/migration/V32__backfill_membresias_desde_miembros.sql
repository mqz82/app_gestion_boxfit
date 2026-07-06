INSERT INTO membresias (gimnasio_id, miembro_id, plan_id, estado, fecha_inicio, fecha_fin, clases_consumidas, clases_incluidas)
SELECT m.gimnasio_id, m.id, m.plan_id,
       CASE WHEN m.fecha_expiracion_membresia >= CURRENT_DATE THEN 'ACTIVA' ELSE 'VENCIDA' END,
       m.fecha_activacion_membresia, m.fecha_expiracion_membresia,
       m.clases_consumidas_este_mes,
       COALESCE((SELECT clases_por_mes FROM planes p WHERE p.id = m.plan_id), 0)
FROM miembros m
WHERE m.plan_id IS NOT NULL;
