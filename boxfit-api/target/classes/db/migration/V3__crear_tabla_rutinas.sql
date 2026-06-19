CREATE TABLE rutinas (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gimnasio_id UUID NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    tipo_wod VARCHAR(20) NOT NULL CHECK (tipo_wod IN ('AMRAP', 'EMOM', 'FOR_TIME', 'AMRAP_EMOM', 'TABATA', 'RFT', 'CHIPPER', 'LADDER', 'OTHER')),
    ejercicios JSONB DEFAULT '[]',
    url_video VARCHAR(500),
    fecha_programada DATE,
    entrenador_id UUID,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_rutinas_gimnasio_id ON rutinas(gimnasio_id);
CREATE INDEX idx_rutinas_fecha_programada ON rutinas(fecha_programada);
