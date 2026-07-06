ALTER TABLE reservas ADD COLUMN clase_id UUID REFERENCES clases(id);
