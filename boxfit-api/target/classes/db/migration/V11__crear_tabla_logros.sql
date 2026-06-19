CREATE TABLE logros (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    icono VARCHAR(50),
    tipo VARCHAR(15) NOT NULL CHECK (tipo IN ('AUTOMATICO', 'MANUAL')),
    condicion JSONB,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_logros_gimnasio_id ON logros(gimnasio_id);
