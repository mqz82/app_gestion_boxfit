ALTER TABLE miembros ADD COLUMN fecha_expiracion_membresia DATE;
ALTER TABLE miembros ADD COLUMN plan_membresia VARCHAR(20) DEFAULT 'MENSUAL';
