CREATE TABLE lista_espera (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL REFERENCES gimnasios(id),
    clase_id UUID NOT NULL REFERENCES clases(id),
    miembro_id UUID NOT NULL REFERENCES miembros(id),
    fecha_inscripcion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(25) NOT NULL DEFAULT 'ACTIVA' CHECK (estado IN ('ACTIVA', 'CONVERTIDA', 'EXPIRADA', 'CANCELADA')),
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_lista_espera_clase_miembro_activo ON lista_espera(clase_id, miembro_id) WHERE estado = 'ACTIVA';
CREATE INDEX idx_lista_espera_clase_fecha ON lista_espera(clase_id, fecha_inscripcion);
