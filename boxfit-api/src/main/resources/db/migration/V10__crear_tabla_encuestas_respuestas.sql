CREATE TABLE encuestas_respuestas (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    encuesta_id UUID NOT NULL REFERENCES encuestas(id),
    miembro_id UUID NOT NULL REFERENCES miembros(id),
    respuestas JSONB DEFAULT '[]',
    respondida_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_encuestas_respuestas_encuesta ON encuestas_respuestas(encuesta_id);
CREATE INDEX idx_encuestas_respuestas_miembro ON encuestas_respuestas(miembro_id);
