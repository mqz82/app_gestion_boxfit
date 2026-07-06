CREATE TABLE reservas (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL REFERENCES gimnasios(id),
    miembro_id UUID NOT NULL REFERENCES miembros(id),
    horario_id UUID NOT NULL REFERENCES horarios(id),
    fecha DATE NOT NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'ACTIVA',
    creado_en TIMESTAMP DEFAULT NOW(),
    actualizado_en TIMESTAMP DEFAULT NOW(),
    UNIQUE(miembro_id, horario_id, fecha)
);
