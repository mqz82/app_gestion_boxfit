-- 1. Crear personas desde usuarios existentes (incluye DUENO, ADMIN, ENTRENADOR, MIEMBRO, SUPER_ADMIN)
INSERT INTO personas (id, correo, nombre, apellido_paterno, created_at, updated_at)
SELECT uuid_generate_v4(), u.correo, SPLIT_PART(u.correo, '@', 1), 'Por migrar', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM usuarios u
WHERE u.correo IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM personas p WHERE p.correo = u.correo);

-- 2. Crear/actualizar personas desde miembros con correo real (no temporales)
INSERT INTO personas (id, correo, nombre, apellido_paterno, telefono, fecha_nacimiento, created_at, updated_at)
SELECT uuid_generate_v4(), m.correo, m.nombre, m.apellido, m.telefono, m.fecha_nacimiento, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM miembros m
WHERE m.correo IS NOT NULL
  AND m.correo NOT LIKE '%@boxfit.temp'
  AND NOT EXISTS (SELECT 1 FROM personas p WHERE p.correo = m.correo);

-- 3. Crear/actualizar personas desde entrenadores
INSERT INTO personas (id, correo, nombre, apellido_paterno, created_at, updated_at)
SELECT uuid_generate_v4(), e.correo, e.nombre, e.apellido, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM entrenadores e
WHERE NOT EXISTS (SELECT 1 FROM personas p WHERE p.correo = e.correo);

-- 4. Link usuarios -> personas
UPDATE usuarios u
SET persona_id = p.id
FROM personas p
WHERE p.correo = u.correo
  AND u.persona_id IS NULL;

-- 5. Link miembros -> personas (prioriza correo real, luego usuario_id)
UPDATE miembros m
SET persona_id = COALESCE(
    (SELECT p.id FROM personas p WHERE p.correo = m.correo AND m.correo NOT LIKE '%@boxfit.temp'),
    (SELECT p.id FROM usuarios u JOIN personas p ON p.id = u.persona_id WHERE u.id = m.usuario_id)
)
WHERE m.persona_id IS NULL;

-- 6. Link entrenadores -> personas
UPDATE entrenadores e
SET persona_id = COALESCE(
    (SELECT p.id FROM personas p WHERE p.correo = e.correo),
    (SELECT p.id FROM usuarios u JOIN personas p ON p.id = u.persona_id WHERE u.id = e.usuario_id)
)
WHERE e.persona_id IS NULL;

-- 7. Crear afiliaciones desde usuarios (excluye SUPER_ADMIN sin gimnasio)
INSERT INTO afiliaciones_gimnasio (id, persona_id, gimnasio_id, rol, activo, created_at, updated_at)
SELECT uuid_generate_v4(), u.persona_id, u.gimnasio_id, u.rol, u.activo, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM usuarios u
WHERE u.gimnasio_id IS NOT NULL
  AND u.persona_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM afiliaciones_gimnasio a
      WHERE a.persona_id = u.persona_id AND a.gimnasio_id = u.gimnasio_id
  );

-- 8. Link miembros -> afiliaciones
UPDATE miembros m
SET afiliacion_id = a.id
FROM afiliaciones_gimnasio a
WHERE a.persona_id = m.persona_id
  AND a.gimnasio_id = m.gimnasio_id
  AND a.rol = 'MIEMBRO'
  AND m.afiliacion_id IS NULL;

-- 9. Link entrenadores -> afiliaciones
UPDATE entrenadores e
SET afiliacion_id = a.id
FROM afiliaciones_gimnasio a
WHERE a.persona_id = e.persona_id
  AND a.gimnasio_id = e.gimnasio_id
  AND a.rol = 'ENTRENADOR'
  AND e.afiliacion_id IS NULL;
