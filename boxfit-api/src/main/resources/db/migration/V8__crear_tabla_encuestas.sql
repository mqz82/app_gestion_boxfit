CREATE TABLE encuestas (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    preguntas JSONB DEFAULT '[]',
    activa BOOLEAN NOT NULL DEFAULT true,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_encuestas_gimnasio_id ON encuestas(gimnasio_id);
