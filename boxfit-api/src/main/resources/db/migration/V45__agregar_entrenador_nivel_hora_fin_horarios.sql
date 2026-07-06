ALTER TABLE horarios ADD COLUMN entrenador_id UUID REFERENCES entrenadores(id);
ALTER TABLE horarios ADD COLUMN nivel VARCHAR(20) CHECK (nivel IN ('BEGINNER', 'RX', 'SCALED'));
ALTER TABLE horarios ADD COLUMN hora_fin TIME;
