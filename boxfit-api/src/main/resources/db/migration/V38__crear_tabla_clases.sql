CREATE TABLE clases (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL REFERENCES gimnasios(id),
    horario_id UUID NOT NULL REFERENCES horarios(id),
    fecha DATE NOT NULL,
    entrenador_id UUID REFERENCES entrenadores(id),
    cupo INT NOT NULL,
    estado VARCHAR(25) NOT NULL DEFAULT 'PROGRAMADA' CHECK (estado IN ('PROGRAMADA', 'CANCELADA', 'COMPLETADA')),
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(horario_id, fecha)
);

CREATE INDEX idx_clases_fecha ON clases(fecha);
