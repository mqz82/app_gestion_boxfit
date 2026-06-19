CREATE TABLE asistencias (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL,
    miembro_id UUID NOT NULL REFERENCES miembros(id),
    fecha DATE NOT NULL,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(gimnasio_id, miembro_id, fecha)
);

CREATE INDEX idx_asistencias_gimnasio_miembro ON asistencias(gimnasio_id, miembro_id);
CREATE INDEX idx_asistencias_fecha ON asistencias(fecha);
