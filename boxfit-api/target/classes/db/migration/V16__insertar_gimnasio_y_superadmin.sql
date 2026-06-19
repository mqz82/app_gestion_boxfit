ALTER TABLE usuarios ALTER COLUMN gimnasio_id DROP NOT NULL;

INSERT INTO gimnasios (id, nombre, plan)
VALUES ('00000000-0000-0000-0000-000000000001', 'BoxFit Principal', 'STARTER');

INSERT INTO usuarios (gimnasio_id, correo, contrasena_hash, rol)
VALUES (NULL, 'superadmin@boxfit.com', '$2a$10$0kS017oz7SW.tT.BSWdCyeorpch6h.EOG9syqI2fUT39qcZTqTTJm', 'SUPER_ADMIN');
