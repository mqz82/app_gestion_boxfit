-- 1. Poblar la tabla 'clases' desde las reservas existentes
INSERT INTO clases (gimnasio_id, horario_id, fecha, cupo, estado)
SELECT DISTINCT
    r.gimnasio_id,
    r.horario_id,
    r.fecha,
    h.cupo,
    'PROGRAMADA'
FROM reservas r
JOIN horarios h ON r.horario_id = h.id
ON CONFLICT (horario_id, fecha) DO NOTHING;

-- 2. Actualizar las reservas para que apunten a la nueva clase_id
UPDATE reservas res
SET clase_id = c.id
FROM clases c
WHERE res.horario_id = c.horario_id AND res.fecha = c.fecha;
