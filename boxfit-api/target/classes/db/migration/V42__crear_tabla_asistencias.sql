DROP TABLE IF EXISTS asistencias CASCADE;

CREATE TABLE asistencias (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL REFERENCES gimnasios(id),
    clase_id UUID NOT NULL REFERENCES clases(id),
    miembro_id UUID NOT NULL REFERENCES miembros(id),
    membresia_id UUID NOT NULL REFERENCES membresias(id),
    fecha_checkin TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(25) NOT NULL DEFAULT 'CONFIRMADA' CHECK (estado IN ('CONFIRMADA', 'CANCELADA_TARDE', 'AUSENTE')),
    origen VARCHAR(25) NOT NULL DEFAULT 'APP_MIEMBRO' CHECK (origen IN ('PRESENCIAL', 'APP_MIEMBRO')),
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_asistencias_clase_miembro ON asistencias(clase_id, miembro_id);
