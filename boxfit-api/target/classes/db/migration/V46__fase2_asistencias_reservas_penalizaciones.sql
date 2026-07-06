-- ============================================================
-- Fase 2: Asistencia real + reservas robustas
-- ============================================================

-- 0. Agrandar columnas de estado para nuevos valores
ALTER TABLE reservas ALTER COLUMN estado TYPE VARCHAR(25);
ALTER TABLE asistencias ALTER COLUMN estado TYPE VARCHAR(25);

-- 1. Ampliar asistencias: agregar reserva_id y nuevos estados
ALTER TABLE asistencias ADD COLUMN reserva_id UUID REFERENCES reservas(id);

-- Migrar estados antiguos de asistencias a los nuevos
UPDATE asistencias SET estado = 'ASISTIO' WHERE estado = 'CONFIRMADA';
UPDATE asistencias SET estado = 'NO_ASISTIO' WHERE estado IN ('AUSENTE', 'CANCELADA_TARDE');

ALTER TABLE asistencias DROP CONSTRAINT IF EXISTS asistencias_estado_check;
ALTER TABLE asistencias ADD CONSTRAINT asistencias_estado_check
    CHECK (estado IN ('ASISTIO', 'NO_ASISTIO', 'TARDIO', 'JUSTIFICADO'));

-- 2. Ampliar estados de reserva
-- Migrar estados antiguos de reservas a los nuevos
UPDATE reservas SET estado = 'CANCELADA_TEMPRANO' WHERE estado = 'CANCELADA';
UPDATE reservas SET estado = 'NO_ASISTIO' WHERE estado = 'AUSENTE';

ALTER TABLE reservas DROP CONSTRAINT IF EXISTS reservas_estado_check;
ALTER TABLE reservas ADD CONSTRAINT reservas_estado_check
    CHECK (estado IN ('ACTIVA', 'CONFIRMADA', 'EN_LISTA_ESPERA', 'CANCELADA_TEMPRANO', 'CANCELADA_TARDE', 'COMPLETADA', 'NO_ASISTIO'));

-- 3. Configuración de penalizaciones en gimnasios
ALTER TABLE gimnasios ADD COLUMN horas_cancelacion_sin_penalizacion INT DEFAULT 4;
ALTER TABLE gimnasios ADD COLUMN umbral_strikes INT DEFAULT 3;

-- 4. Bloqueo por strikes en miembros
ALTER TABLE miembros ADD COLUMN bloqueo_hasta TIMESTAMP;
