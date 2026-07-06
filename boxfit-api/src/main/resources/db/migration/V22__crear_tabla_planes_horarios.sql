CREATE TABLE planes_horarios (
    plan_id UUID NOT NULL REFERENCES planes(id) ON DELETE CASCADE,
    horario_id UUID NOT NULL REFERENCES horarios(id) ON DELETE CASCADE,
    PRIMARY KEY (plan_id, horario_id)
);
