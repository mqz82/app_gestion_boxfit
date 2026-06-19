INSERT INTO logros (gimnasio_id, nombre, descripcion, icono, tipo, condicion)
VALUES
    (NULL, 'Primer día', 'Asististe a tu primera clase', '🏋️', 'AUTOMATICO', '{"tipo": "asistencias_total", "valor": 1}'),
    (NULL, 'Racha 7', '7 días consecutivos asistiendo', '🔥', 'AUTOMATICO', '{"tipo": "racha", "valor": 7}'),
    (NULL, 'Racha 30', '30 días consecutivos asistiendo', '💪', 'AUTOMATICO', '{"tipo": "racha", "valor": 30}'),
    (NULL, '50 clases', 'Completaste 50 clases', '⭐', 'AUTOMATICO', '{"tipo": "asistencias_total", "valor": 50}'),
    (NULL, '100 clases', 'Completaste 100 clases', '🌟', 'AUTOMATICO', '{"tipo": "asistencias_total", "valor": 100}');
