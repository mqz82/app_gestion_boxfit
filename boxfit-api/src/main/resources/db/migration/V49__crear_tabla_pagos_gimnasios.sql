CREATE TABLE pagos_gimnasios (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL REFERENCES gimnasios(id),
    plan VARCHAR(20) NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    fecha DATE NOT NULL DEFAULT CURRENT_DATE,
    periodo_inicio DATE NOT NULL,
    periodo_fin DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PAGADO',
    metodo_pago VARCHAR(20) NOT NULL DEFAULT 'TRANSFERENCIA',
    comprobante_url VARCHAR(500),
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_pagos_gimnasios_gimnasio_id ON pagos_gimnasios(gimnasio_id);
CREATE INDEX idx_pagos_gimnasios_periodo_fin ON pagos_gimnasios(periodo_fin);
