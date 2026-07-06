CREATE TABLE membresias (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL REFERENCES gimnasios(id),
    miembro_id UUID NOT NULL REFERENCES miembros(id),
    plan_id UUID NOT NULL REFERENCES planes(id),
    estado VARCHAR(15) NOT NULL DEFAULT 'ACTIVA'
        CHECK (estado IN ('ACTIVA','VENCIDA','CONGELADA','CANCELADA','GRACIA')),
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    fecha_congelacion_inicio DATE,
    fecha_congelacion_fin DATE,
    clases_consumidas INT NOT NULL DEFAULT 0,
    clases_incluidas INT NOT NULL DEFAULT 0,
    pago_id UUID REFERENCES pagos(id),
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_membresias_gimnasio_miembro ON membresias(gimnasio_id, miembro_id);
CREATE INDEX idx_membresias_miembro_estado ON membresias(miembro_id, estado);
