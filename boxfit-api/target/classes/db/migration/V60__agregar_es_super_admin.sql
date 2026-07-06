ALTER TABLE usuarios
    ADD COLUMN es_super_admin BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE usuarios u
SET es_super_admin = TRUE
FROM personas p
WHERE u.persona_id = p.id
  AND p.correo = 'superadmin@boxfit.com';
