CREATE TABLE logros_miembros (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    miembro_id UUID NOT NULL REFERENCES miembros(id),
    logro_id UUID NOT NULL REFERENCES logros(id),
    obtenido_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_logros_miembros_miembro ON logros_miembros(miembro_id);
CREATE UNIQUE INDEX idx_logros_miembros_unique ON logros_miembros(miembro_id, logro_id);
