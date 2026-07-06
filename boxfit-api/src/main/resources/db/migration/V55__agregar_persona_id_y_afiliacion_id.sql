ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS persona_id UUID REFERENCES personas(id);

ALTER TABLE miembros ADD COLUMN IF NOT EXISTS persona_id UUID REFERENCES personas(id);
ALTER TABLE miembros ADD COLUMN IF NOT EXISTS afiliacion_id UUID REFERENCES afiliaciones_gimnasio(id);

ALTER TABLE entrenadores ADD COLUMN IF NOT EXISTS persona_id UUID REFERENCES personas(id);
ALTER TABLE entrenadores ADD COLUMN IF NOT EXISTS afiliacion_id UUID REFERENCES afiliaciones_gimnasio(id);

CREATE INDEX IF NOT EXISTS idx_usuarios_persona ON usuarios(persona_id);
CREATE INDEX IF NOT EXISTS idx_miembros_persona ON miembros(persona_id);
CREATE INDEX IF NOT EXISTS idx_miembros_afiliacion ON miembros(afiliacion_id);
CREATE INDEX IF NOT EXISTS idx_entrenadores_persona ON entrenadores(persona_id);
CREATE INDEX IF NOT EXISTS idx_entrenadores_afiliacion ON entrenadores(afiliacion_id);
