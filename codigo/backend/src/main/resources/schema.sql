-- Modelo relacional de ChibchaWeb para PostgreSQL.
-- Es idempotente: se puede ejecutar en cada arranque. Las sentencias terminan con el separador configurado en application.properties.

DO $$ BEGIN CREATE TYPE estado_solicitud_cliente AS ENUM ('PENDIENTE', 'APROBADA', 'RECHAZADA'); EXCEPTION WHEN duplicate_object THEN NULL; END $$^;
DO $$ BEGIN CREATE TYPE plan_de_pago AS ENUM ('MENSUAL', 'TRIMESTRAL', 'SEMESTRAL', 'ANUAL'); EXCEPTION WHEN duplicate_object THEN NULL; END $$^;
DO $$ BEGIN CREATE TYPE estado_solicitud_cobro AS ENUM ('RECHAZADA', 'PENDIENTE', 'APROBADA'); EXCEPTION WHEN duplicate_object THEN NULL; END $$^;
DO $$ BEGIN CREATE TYPE plan_pago AS ENUM ('UNICO', 'MENSUAL', 'TRIMESTRAL', 'SEMESTRAL', 'ANUAL'); EXCEPTION WHEN duplicate_object THEN NULL; END $$^;
DO $$ BEGIN CREATE TYPE estado_ticket AS ENUM ('PENDIENTE', 'CANCELADA', 'COMPLETADO'); EXCEPTION WHEN duplicate_object THEN NULL; END $$^;
DO $$ BEGIN CREATE TYPE nivel_prioridad AS ENUM ('BAJA', 'MEDIO', 'ALTA'); EXCEPTION WHEN duplicate_object THEN NULL; END $$^;

CREATE TABLE IF NOT EXISTS rol (
    id_rol  uuid PRIMARY KEY,
    nombre  character varying(60) NOT NULL UNIQUE
)^;

CREATE TABLE IF NOT EXISTS permiso (
    id_permiso        uuid PRIMARY KEY,
    modulo_accesible  character varying(80) NOT NULL UNIQUE
)^;

-- Relación muchos a muchos entre rol y permiso
CREATE TABLE IF NOT EXISTS rol_permiso (
    id_rol      uuid NOT NULL REFERENCES rol (id_rol) ON DELETE CASCADE,
    id_permiso  uuid NOT NULL REFERENCES permiso (id_permiso) ON DELETE CASCADE,
    PRIMARY KEY (id_rol, id_permiso)
)^;

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario       uuid PRIMARY KEY,
    id_rol           uuid NOT NULL REFERENCES rol (id_rol),
    correo           character varying(120) NOT NULL UNIQUE,
    contrasena_hash  character varying(200) NOT NULL
)^;

-- id_usuario admite NULL porque GestionEmpleadoService.crearEmpleado no recibe el usuario del empleado
CREATE TABLE IF NOT EXISTS empleado (
    id_empleado       uuid PRIMARY KEY,
    id_usuario        uuid UNIQUE REFERENCES usuario (id_usuario),
    nombres           character varying(80) NOT NULL DEFAULT '',
    apellidos         character varying(80) NOT NULL DEFAULT '',
    edad              integer NOT NULL CHECK (edad > 0),
    fecha_de_ingreso  date NOT NULL,
    puesto            character varying(80) NOT NULL,
    salario           numeric(14, 2) NOT NULL CHECK (salario > 0)
)^;

-- Composición Cliente – TarjetaCredito (mapeo dependiente): la tarjeta son columnas del cliente
CREATE TABLE IF NOT EXISTS cliente (
    id_cliente                uuid PRIMARY KEY,
    id_usuario                uuid NOT NULL UNIQUE REFERENCES usuario (id_usuario),
    cedula                    character varying(15) NOT NULL UNIQUE,
    nombres                   character varying(80) NOT NULL DEFAULT '',
    apellidos                 character varying(80) NOT NULL DEFAULT '',
    direccion                 character varying(150) NOT NULL,
    telefono                  character varying(25) NOT NULL,
    url_sitio_web             character varying(150) NOT NULL,
    tarjeta_id                uuid UNIQUE,
    tarjeta_numero            character varying(19),
    tarjeta_fecha_expiracion  character varying(5),
    tarjeta_codigo_seguridad  character varying(4)
)^;

-- Bases creadas antes de que el cliente tuviera nombres y apellidos
ALTER TABLE cliente ADD COLUMN IF NOT EXISTS nombres character varying(80) NOT NULL DEFAULT ''^;
ALTER TABLE cliente ADD COLUMN IF NOT EXISTS apellidos character varying(80) NOT NULL DEFAULT ''^;
ALTER TABLE empleado ADD COLUMN IF NOT EXISTS nombres character varying(80) NOT NULL DEFAULT ''^;
ALTER TABLE empleado ADD COLUMN IF NOT EXISTS apellidos character varying(80) NOT NULL DEFAULT ''^;

CREATE TABLE IF NOT EXISTS paquete_hosting (
    id_paquete_hosting  uuid PRIMARY KEY,
    nombre              character varying(60) NOT NULL UNIQUE,
    descripcion         character varying(300) NOT NULL,
    precio              numeric(14, 2)
)^;

CREATE TABLE IF NOT EXISTS solicitud_cliente (
    id_solicitud_cliente  uuid PRIMARY KEY,
    id_cliente            uuid NOT NULL REFERENCES cliente (id_cliente) ON DELETE CASCADE,
    id_paquete_hosting    uuid NOT NULL REFERENCES paquete_hosting (id_paquete_hosting),
    plan_de_pago          plan_de_pago NOT NULL,
    estado                estado_solicitud_cliente NOT NULL DEFAULT 'PENDIENTE'
)^;

-- Generalización SolicitudCobro: una tabla por cada clase concreta
CREATE TABLE IF NOT EXISTS solicitud_cobro_dominio (
    id_solicitud_cobro  uuid PRIMARY KEY,
    id_cliente          uuid NOT NULL REFERENCES cliente (id_cliente) ON DELETE CASCADE,
    tipo                character varying(40) NOT NULL,
    estado              estado_solicitud_cobro NOT NULL DEFAULT 'PENDIENTE',
    plan_pago           plan_pago NOT NULL
)^;

CREATE TABLE IF NOT EXISTS solicitud_cobro_sol_cliente (
    id_solicitud_cobro    uuid PRIMARY KEY,
    id_solicitud_cliente  uuid NOT NULL REFERENCES solicitud_cliente (id_solicitud_cliente) ON DELETE CASCADE,
    tipo                  character varying(40) NOT NULL,
    estado                estado_solicitud_cobro NOT NULL DEFAULT 'PENDIENTE',
    plan_pago             plan_pago NOT NULL
)^;

CREATE TABLE IF NOT EXISTS ticket (
    id_ticket       uuid PRIMARY KEY,
    id_solicitante  uuid NOT NULL REFERENCES cliente (id_cliente) ON DELETE CASCADE,
    titulo          character varying(120) NOT NULL,
    descripcion     text NOT NULL,
    observaciones   text,
    fecha_creacion  timestamp NOT NULL DEFAULT now(),
    estado          estado_ticket NOT NULL DEFAULT 'PENDIENTE',
    prioridad       nivel_prioridad NOT NULL DEFAULT 'BAJA'
)^;
