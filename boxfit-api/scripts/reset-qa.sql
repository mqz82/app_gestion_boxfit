-- Reset QA: dejar solo superadmin y datos maestros
-- Base: boxfit, host: localhost:5432
-- Ejecutar con backend DETENIDO

BEGIN;

-- 1. Romper dependencia circular pagos <-> membresias
UPDATE pagos SET membresia_id = NULL;
UPDATE membresias SET pago_id = NULL;

-- 2. Tablas transaccionales/hijas (eliminar hijos antes que padres)
DELETE FROM logros_miembros;
DELETE FROM encuestas_respuestas;
DELETE FROM encuestas_miembros;
DELETE FROM contacto_mensajes;
DELETE FROM creditos_movimientos;
DELETE FROM asistencias;
DELETE FROM lista_espera;
DELETE FROM membresias;
DELETE FROM reservas;
DELETE FROM clases;

-- 3. Pagos (referencia a miembros y planes)
DELETE FROM pagos;

-- 4. Planes-horarios (referencia a planes y horarios)
DELETE FROM planes_horarios;

-- 5. Miembros, entrenadores, horarios y rutinas
DELETE FROM miembros;
DELETE FROM entrenadores;
DELETE FROM horarios;
DELETE FROM rutinas;

-- 6. Planes de gimnasio
DELETE FROM planes;

-- 7. Encuestas y pagos SaaS
DELETE FROM encuestas;
DELETE FROM pagos_gimnasios;

-- 8. Afiliaciones (incluyendo las del superadmin, por decision de arquitectura)
DELETE FROM afiliaciones_gimnasio;

-- 9. Todos los gimnasios
DELETE FROM gimnasios;

-- 10. Usuarios excepto SUPER_ADMIN
DELETE FROM usuarios WHERE NOT es_super_admin;

-- 11. Personas excepto la del SUPER_ADMIN
DELETE FROM personas p
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios u
    WHERE u.persona_id = p.id AND u.es_super_admin = TRUE
);

COMMIT;
