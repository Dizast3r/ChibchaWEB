-- Datos iniciales: roles, permisos (módulo al que entra cada rol), paquetes de hosting y una cuenta por rol interno.
-- Contraseña de las cuentas internas: Chibcha2026*  (se guarda solo su hash BCrypt, que incluye la sal)

INSERT INTO rol (id_rol, nombre) VALUES
    ('10000000-0000-0000-0000-000000000001', 'Cliente'),
    ('10000000-0000-0000-0000-000000000002', 'Técnico'),
    ('10000000-0000-0000-0000-000000000003', 'Gestor de clientes'),
    ('10000000-0000-0000-0000-000000000004', 'Gestor de empleados'),
    ('10000000-0000-0000-0000-000000000005', 'Administrador')
ON CONFLICT DO NOTHING^;

INSERT INTO permiso (id_permiso, modulo_accesible) VALUES
    ('20000000-0000-0000-0000-000000000001', 'Portal de Cliente'),
    ('20000000-0000-0000-0000-000000000002', 'Servicio Técnico'),
    ('20000000-0000-0000-0000-000000000003', 'Gestión de Clientes'),
    ('20000000-0000-0000-0000-000000000004', 'Gestión de Empleados'),
    ('20000000-0000-0000-0000-000000000005', 'Gestión de Usuarios')
ON CONFLICT DO NOTHING^;

INSERT INTO rol_permiso (id_rol, id_permiso) VALUES
    ('10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000002'),
    ('10000000-0000-0000-0000-000000000003', '20000000-0000-0000-0000-000000000003'),
    ('10000000-0000-0000-0000-000000000004', '20000000-0000-0000-0000-000000000004'),
    ('10000000-0000-0000-0000-000000000005', '20000000-0000-0000-0000-000000000005')
ON CONFLICT DO NOTHING^;

-- Precios por definir (como en el boceto de la nueva solicitud)
INSERT INTO paquete_hosting (id_paquete_hosting, nombre, descripcion, precio) VALUES
    ('30000000-0000-0000-0000-000000000001', 'Chibcha Oro', 'Paquete de hosting Chibcha Oro. Características por definir.', NULL),
    ('30000000-0000-0000-0000-000000000002', 'Chibcha Plata', 'Paquete de hosting Chibcha Plata. Características por definir.', NULL),
    ('30000000-0000-0000-0000-000000000003', 'Chibcha Platino', 'Paquete de hosting Chibcha Platino. Características por definir.', NULL)
ON CONFLICT DO NOTHING^;

-- admin@chibchaweb.co es la cuenta de gestión de usuarios que el Administrador de Aplicación deja creada:
-- se inserta cada vez que arranca el backend si aún no existe, y desde ella se crean las demás cuentas.
INSERT INTO usuario (id_usuario, id_rol, correo, contrasena_hash) VALUES
    ('40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000005', 'admin@chibchaweb.co',
     '$2a$10$mFAsz8GaBQM/BC/.jiHrhuk3NF/W73S42OD3.yg1B7awA2cfOtH.e'),
    ('40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000002', 'tecnico@chibchaweb.co',
     '$2a$10$S3k9584CcLnH14JEw89dfOjI6vr/.re5b5iiZM/6UFtzXwaUyDcOC'),
    ('40000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000003', 'clientes@chibchaweb.co',
     '$2a$10$Fm8gA0yxHTBK74tKAbE2UO94W4P9UABqjmSHSxMajlGBrl16qDol.'),
    ('40000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000004', 'rrhh@chibchaweb.co',
     '$2a$10$dF.mzU85MDGga0deSPrf0eGySYq8ahojZMP/OCcRJqtDgkZ9gYkaK')
-- Si la base ya existía con el formato anterior (pbkdf2), se reemplaza por el hash BCrypt
ON CONFLICT (id_usuario) DO UPDATE SET contrasena_hash = EXCLUDED.contrasena_hash
    WHERE usuario.contrasena_hash LIKE 'pbkdf2$%'^;
