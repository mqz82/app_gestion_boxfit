ALTER TABLE miembros ADD COLUMN score_riesgo INTEGER;
ALTER TABLE miembros ADD COLUMN ultima_asistencia DATE;
ALTER TABLE miembros ADD COLUMN dias_asistidos_30d INTEGER DEFAULT 0;
