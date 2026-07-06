INSERT INTO gimnasios (id, nombre, email_contacto, telefono, plan, color_primario, color_secundario, fecha_trial_expiracion, limite_miembros) VALUES
('11111111-1111-1111-1111-111111111111', 'CrossFit Titan', 'dueno@titan.com', '555-1001', 'PRO', '#ef4444', '#1e293b', CURRENT_DATE + 14, 200),
('22222222-2222-2222-2222-222222222222', 'Box Urban Fitness', 'dueno@urban.com', '555-2001', 'BASICO', '#10b981', '#0f172a', CURRENT_DATE + 14, 50);

INSERT INTO usuarios (gimnasio_id, correo, contrasena_hash, rol) VALUES
('11111111-1111-1111-1111-111111111111', 'dueno@titan.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'DUENO'),
('11111111-1111-1111-1111-111111111111', 'entrenador1@titan.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'ENTRENADOR'),
('11111111-1111-1111-1111-111111111111', 'entrenador2@titan.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'ENTRENADOR'),
('22222222-2222-2222-2222-222222222222', 'dueno@urban.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'DUENO'),
('22222222-2222-2222-2222-222222222222', 'entrenador1@urban.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'ENTRENADOR');

INSERT INTO miembros (gimnasio_id, usuario_id, nombre, apellido, correo, fecha_ingreso, activo) VALUES
('11111111-1111-1111-1111-111111111111', NULL, 'Carlos', 'Sanchez', 'alumno1@titan.com', CURRENT_DATE, true),
('11111111-1111-1111-1111-111111111111', NULL, 'Maria', 'Gomez', 'alumno2@titan.com', CURRENT_DATE, true),
('11111111-1111-1111-1111-111111111111', NULL, 'Diego', 'Torres', 'alumno3@titan.com', CURRENT_DATE, true),
('22222222-2222-2222-2222-222222222222', NULL, 'Ana', 'Ruiz', 'alumno1@urban.com', CURRENT_DATE, true),
('22222222-2222-2222-2222-222222222222', NULL, 'Juan', 'Lopez', 'alumno2@urban.com', CURRENT_DATE, true),
('22222222-2222-2222-2222-222222222222', NULL, 'Sofia', 'Martinez', 'alumno3@urban.com', CURRENT_DATE, true);

INSERT INTO usuarios (gimnasio_id, correo, contrasena_hash, rol) VALUES
('11111111-1111-1111-1111-111111111111', 'alumno1@titan.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'MIEMBRO'),
('11111111-1111-1111-1111-111111111111', 'alumno2@titan.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'MIEMBRO'),
('11111111-1111-1111-1111-111111111111', 'alumno3@titan.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'MIEMBRO'),
('22222222-2222-2222-2222-222222222222', 'alumno1@urban.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'MIEMBRO'),
('22222222-2222-2222-2222-222222222222', 'alumno2@urban.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'MIEMBRO'),
('22222222-2222-2222-2222-222222222222', 'alumno3@urban.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'MIEMBRO');

UPDATE miembros SET usuario_id = u.id FROM usuarios u WHERE miembros.correo = u.correo AND miembros.gimnasio_id = u.gimnasio_id;

INSERT INTO planes (gimnasio_id, nombre, precio, clases_por_mes, dias_duracion) VALUES
('11111111-1111-1111-1111-111111111111', 'CrossFit 6AM', 50.00, 20, 30),
('22222222-2222-2222-2222-222222222222', 'CrossFit Libre', 45.00, 20, 30);

INSERT INTO horarios (gimnasio_id, dia_semana, hora, nombre_clase, cupo) VALUES
('11111111-1111-1111-1111-111111111111', 'LUNES', '06:00', 'CrossFit 6AM', 15),
('11111111-1111-1111-1111-111111111111', 'MARTES', '06:00', 'CrossFit 6AM', 15),
('11111111-1111-1111-1111-111111111111', 'MIERCOLES', '06:00', 'CrossFit 6AM', 15),
('22222222-2222-2222-2222-222222222222', 'LUNES', '18:00', 'CrossFit 18:00 PM', 15),
('22222222-2222-2222-2222-222222222222', 'MARTES', '18:00', 'CrossFit 18:00 PM', 15),
('22222222-2222-2222-2222-222222222222', 'MIERCOLES', '18:00', 'CrossFit 18:00 PM', 15);

INSERT INTO planes_horarios (plan_id, horario_id)
SELECT p.id, h.id FROM planes p, horarios h
WHERE p.gimnasio_id = '11111111-1111-1111-1111-111111111111' AND h.gimnasio_id = '11111111-1111-1111-1111-111111111111'
AND p.nombre = 'CrossFit 6AM';

INSERT INTO planes_horarios (plan_id, horario_id)
SELECT p.id, h.id FROM planes p, horarios h
WHERE p.gimnasio_id = '22222222-2222-2222-2222-222222222222' AND h.gimnasio_id = '22222222-2222-2222-2222-222222222222'
AND p.nombre = 'CrossFit Libre';

UPDATE miembros SET
    plan_id = (SELECT id FROM planes WHERE gimnasio_id = '11111111-1111-1111-1111-111111111111' AND nombre = 'CrossFit 6AM'),
    fecha_activacion_membresia = CURRENT_DATE,
    fecha_expiracion_membresia = CURRENT_DATE + 30,
    clases_consumidas_este_mes = 0
WHERE gimnasio_id = '11111111-1111-1111-1111-111111111111';

UPDATE miembros SET
    plan_id = (SELECT id FROM planes WHERE gimnasio_id = '22222222-2222-2222-2222-222222222222' AND nombre = 'CrossFit Libre'),
    fecha_activacion_membresia = CURRENT_DATE,
    fecha_expiracion_membresia = CURRENT_DATE + 30,
    clases_consumidas_este_mes = 0
WHERE gimnasio_id = '22222222-2222-2222-2222-222222222222';
