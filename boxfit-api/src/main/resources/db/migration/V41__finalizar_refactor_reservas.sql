ALTER TABLE reservas ALTER COLUMN clase_id SET NOT NULL;
ALTER TABLE reservas DROP COLUMN horario_id;
ALTER TABLE reservas DROP COLUMN fecha;
