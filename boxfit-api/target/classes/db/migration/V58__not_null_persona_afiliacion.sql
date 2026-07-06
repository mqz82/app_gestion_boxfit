-- Wave 5c: forzar NOT NULL en los enlaces a personas/afiliaciones
-- antes de eliminar las columnas duplicadas legacy.

ALTER TABLE miembros
    ALTER COLUMN persona_id SET NOT NULL,
    ALTER COLUMN afiliacion_id SET NOT NULL;

ALTER TABLE entrenadores
    ALTER COLUMN persona_id SET NOT NULL,
    ALTER COLUMN afiliacion_id SET NOT NULL;

ALTER TABLE usuarios
    ALTER COLUMN persona_id SET NOT NULL;
