CREATE TABLE encuestas_miembros (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    encuesta_id UUID NOT NULL REFERENCES encuestas(id),
    miembro_id UUID NOT NULL REFERENCES miembros(id),
    enviada_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    respondida BOOLEAN NOT NULL DEFAULT false,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_encuestas_miembros_encuesta ON encuestas_miembros(encuesta_id);
CREATE INDEX idx_encuestas_miembros_miembro ON encuestas_miembros(miembro_id);
