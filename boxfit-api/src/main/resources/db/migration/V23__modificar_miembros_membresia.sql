ALTER TABLE miembros DROP COLUMN IF EXISTS plan_membresia;
ALTER TABLE miembros ADD COLUMN plan_id UUID REFERENCES planes(id);
ALTER TABLE miembros ADD COLUMN fecha_activacion_membresia DATE;
ALTER TABLE miembros ADD COLUMN clases_consumidas_este_mes INT DEFAULT 0;
