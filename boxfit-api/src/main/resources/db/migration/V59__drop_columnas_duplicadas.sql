-- Wave 5c: eliminar columnas duplicadas ya migradas a personas/afiliaciones_gimnasio.

ALTER TABLE miembros
    DROP COLUMN IF EXISTS nombre,
    DROP COLUMN IF EXISTS apellido,
    DROP COLUMN IF EXISTS correo,
    DROP COLUMN IF EXISTS telefono,
    DROP COLUMN IF EXISTS fecha_nacimiento;

ALTER TABLE entrenadores
    DROP COLUMN IF EXISTS nombre,
    DROP COLUMN IF EXISTS apellido,
    DROP COLUMN IF EXISTS correo;

ALTER TABLE usuarios
    DROP COLUMN IF EXISTS correo,
    DROP COLUMN IF EXISTS rol,
    DROP COLUMN IF EXISTS gimnasio_id;
