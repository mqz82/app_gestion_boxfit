ALTER TABLE horarios ADD COLUMN capacidad_lista_espera INT NOT NULL DEFAULT 5;
ALTER TABLE clases ADD COLUMN capacidad_lista_espera INT NOT NULL DEFAULT 5;
