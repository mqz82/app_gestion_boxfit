CREATE TABLE entrenadores (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL,
    usuario_id UUID REFERENCES usuarios(id),
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    correo VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT true,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_entrenadores_gimnasio_id ON entrenadores(gimnasio_id);
