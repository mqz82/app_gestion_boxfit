CREATE TABLE creditos_movimientos (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL REFERENCES gimnasios(id),
    membresia_id UUID NOT NULL REFERENCES membresias(id),
    miembro_id UUID NOT NULL REFERENCES miembros(id),
    tipo_movimiento VARCHAR(25) NOT NULL
        CHECK (tipo_movimiento IN ('ALTA_PAGO','CONSUMO_RESERVA','DEVOLUCION_CANCEL','PENALIZACION_NOSHOW','RESET_MENSUAL','CONGELACION','AJUSTE_MANUAL')),
    cantidad INT NOT NULL,
    referencia_id UUID,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    descripcion VARCHAR(255)
);

CREATE INDEX idx_creditos_membresia ON creditos_movimientos(membresia_id);
