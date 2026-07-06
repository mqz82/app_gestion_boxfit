CREATE TABLE planes_saas (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(50) NOT NULL,
    descripcion TEXT,
    precio_mensual DECIMAL(10,2) NOT NULL,
    limite_miembros INT NOT NULL,
    permite_reportes_avanzados BOOLEAN NOT NULL DEFAULT false,
    permite_whatsapp_cobranza BOOLEAN NOT NULL DEFAULT false,
    permite_exportaciones BOOLEAN NOT NULL DEFAULT false,
    activo BOOLEAN NOT NULL DEFAULT true,
    orden INT NOT NULL DEFAULT 0,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO planes_saas (codigo, nombre, descripcion, precio_mensual, limite_miembros, permite_reportes_avanzados, permite_whatsapp_cobranza, permite_exportaciones, orden, activo) VALUES
('BASICO', 'Basico', 'Hasta 50 miembros y reportes simples.', 19990, 50, false, false, false, 1, true),
('PRO', 'Pro', 'Hasta 200 miembros y reportes completos.', 39990, 200, true, true, true, 2, true),
('PREMIUM', 'Premium', 'Miembros ilimitados y funciones exclusivas.', 69990, 999999, true, true, true, 3, true);

ALTER TABLE gimnasios ADD COLUMN plan_saas_id UUID REFERENCES planes_saas(id);

UPDATE gimnasios SET plan_saas_id = p.id
FROM planes_saas p
WHERE gimnasios.plan = p.codigo;

UPDATE gimnasios SET plan_saas_id = (SELECT id FROM planes_saas WHERE codigo = 'BASICO')
WHERE plan_saas_id IS NULL;

ALTER TABLE gimnasios ALTER COLUMN plan_saas_id SET NOT NULL;
