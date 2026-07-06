ALTER TABLE asistencias ADD COLUMN horario_id UUID REFERENCES horarios(id);
