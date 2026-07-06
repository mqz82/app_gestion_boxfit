CREATE TABLE IF NOT EXISTS afiliaciones_gimnasio (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    persona_id UUID NOT NULL REFERENCES personas(id),
    gimnasio_id UUID NOT NULL REFERENCES gimnasios(id),
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('DUENO','ADMIN','ENTRENADOR','MIEMBRO')),
    activo BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(persona_id, gimnasio_id)
);

CREATE INDEX IF NOT EXISTS idx_afiliaciones_persona ON afiliaciones_gimnasio(persona_id);
CREATE INDEX IF NOT EXISTS idx_afiliaciones_gimnasio ON afiliaciones_gimnasio(gimnasio_id);
