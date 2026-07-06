ALTER TABLE gimnasios ADD COLUMN logo_url VARCHAR(500);
ALTER TABLE gimnasios ADD COLUMN color_primario VARCHAR(7) DEFAULT '#0ea5e9';
ALTER TABLE gimnasios ADD COLUMN color_secundario VARCHAR(7) DEFAULT '#0f172a';
ALTER TABLE gimnasios ADD COLUMN fecha_trial_expiracion DATE;
ALTER TABLE gimnasios ADD COLUMN limite_miembros INT DEFAULT 50;
