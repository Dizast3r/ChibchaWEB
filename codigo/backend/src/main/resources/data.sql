-- Datos iniciales: roles, permisos (módulo al que entra cada rol), paquetes de hosting y una cuenta por rol interno.
-- Contraseña de las cuentas internas: Chibcha2026*  (se guarda solo su hash con sal, RNF-4)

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

INSERT INTO usuario (id_usuario, id_rol, correo, contrasena_hash) VALUES
    ('40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000005', 'admin@chibchaweb.co',
     'pbkdf2$120000$NTjq/cJ1K8Pj7lC4avlMOw==$4Pb4zNC9DTpSVQ/r9xk8vy4PdYUcF9vVYBbSpCCg3gM='),
    ('40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000002', 'tecnico@chibchaweb.co',
     'pbkdf2$120000$92VXqoCLokqgQuqi6zE5OA==$6fbDLB1qqP+LYl5TkdllkVPQQhr2/07d4BXC4u0pqKU='),
    ('40000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000003', 'clientes@chibchaweb.co',
     'pbkdf2$120000$Dv52RWkw5ngR97/rRMpmyA==$xBc83x6dLFEJ6l8pgk49SBTywitWVcttfTHclkO1xdA='),
    ('40000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000004', 'rrhh@chibchaweb.co',
     'pbkdf2$120000$HU+VUQbfSkN/oplZ53Gh3w==$i2MQOxYss/JgSG5jnvYQuCIaOy0ExzXwNDpjspIZUbo=')
ON CONFLICT DO NOTHING^;
