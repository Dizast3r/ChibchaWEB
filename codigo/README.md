# ChibchaWeb – código

Implementación del documento *Modelado Funcional y Estructural del proyecto ChibchaWeb*: casos de uso, diagramas de actividades, modelo de dominio con Service, con Mapper y con DTOs, y modelo relacional.

ChibchaWeb es una plataforma de hosting y registro de dominios. Tiene seis módulos funcionales:

| Módulo | Quién lo usa | Qué hace |
|---|---|---|
| Autorización de usuario | Cualquier persona | Registro como cliente, inicio de sesión con bloqueo tras 3 intentos |
| Portal de cliente | Cliente | Solicitud de hosting, registro de dominio, panel de tickets y reporte de problemas |
| Gestión de clientes | Gestor de clientes | Consulta de clientes y de sus solicitudes, modificación de datos de contacto |
| Gestión de empleados | Gestor de empleados | Consulta y registro de empleados |
| Gestión de usuarios | Administrador | Creación de cuentas de empleados con su rol |
| Servicio técnico | Técnico | Consulta, escalamiento y cierre de tickets |

## Tecnologías

| Capa | Tecnología | Versión |
|---|---|---|
| Backend | Java | 17 |
| | Spring Boot (web y JDBC) | 3.3.5 |
| | Spring JDBC `JdbcTemplate` (acceso a datos, sin JPA) | incluida en Spring Boot |
| | `spring-security-crypto` (`BCryptPasswordEncoder`) | la que fija Spring Boot |
| | Jackson (JSON) | incluida en Spring Boot |
| | Maven | 3.9 |
| Base de datos | PostgreSQL | 16 |
| Frontend | React | 18.3 |
| | React Router | 6.28 |
| | Vite | 5.4 |
| | lucide-react (íconos), @fontsource/inter (tipografía) | 0.460 / 5.1 |
| Despliegue | Docker y Docker Compose, Nginx (sirve el frontend) | Nginx 1.27 |

## Estructura de carpetas

```
codigo/
├── docker-compose.yml          base de datos + backend + frontend
├── .env.example                variables que se pueden cambiar
├── JUSTIFICACIONES.md          lo que se agregó al modelo y por qué
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── resources/
│       │   ├── application.properties
│       │   ├── schema.sql      modelo relacional (idempotente)
│       │   └── data.sql        roles, permisos, paquetes y cuentas iniciales
│       └── java/com/chibchaweb/
│           ├── ChibchaWebApplication.java
│           ├── comun/          Mensaje y ManejadorErrores (compartidos)
│           └── <módulo>/
│               ├── controladores/   controlador REST del módulo
│               ├── servicios/       interfaz Service, su ServiceImp y el validador
│               ├── dominio/         entidades, enumeraciones y clases de los patrones
│               ├── mapeo/           Mappers (JdbcTemplate) y convertidores dominio → DTO
│               └── dtos/            DTO del módulo
└── frontend/
    ├── Dockerfile, nginx.conf, vite.config.js
    └── src/
        ├── main.jsx, App.jsx        arranque y unión de las rutas de los módulos
        ├── comun/                   http.js, sesion.jsx, estructura.jsx, componentes.jsx, estilos.css
        └── modulos/<módulo>/
            ├── api.js               llamadas a la fachada Service del módulo
            ├── rutas.jsx            rutas del módulo
            ├── Modulo.jsx           menú, marco de la pantalla y hooks compartidos del módulo
            └── paginas/             una pantalla por archivo
```

Los módulos del backend son `autorizaciondeusuario`, `portalcliente`, `gestiondecliente`, `gestionempleado`, `gestiondeusuario` y `serviciotecnico`. `gestiondeusuario` solo tiene `controladores` y `servicios`, porque trabaja con el `Usuario`, el `Rol` y los mappers de `autorizaciondeusuario`. `portalcliente` no tiene `dtos`: el modelo no define DTO propios para él y responde con `ClienteDTO` y `TicketDTO`.

### Responsabilidad de cada capa del backend

- **controladores**: reciben la petición HTTP, arman los objetos de entrada y llaman solo a la interfaz `Service` de su módulo. No tienen reglas de negocio, salvo el bloqueo por intentos de inicio de sesión (ver `JUSTIFICACIONES.md`).
- **servicios**: la interfaz `Service` es la fachada del módulo. El `ServiceImp` coordina las validaciones, los mappers y los convertidores. El validador agrupa las reglas de los datos de entrada.
- **dominio**: las clases del modelo de dominio, con sus atributos, getters y setters. Aquí viven los patrones Visitor, Template Method y Builder.
- **mapeo**: dos tipos de componentes, separados a propósito:
  - Los **Mappers** (`ClienteMapper`, `TicketMapper`…) convierten entre la base de datos y el dominio. Usan `JdbcTemplate` con SQL escrito a mano y un `RowMapper` por fila (los métodos `leer` o `convertirFila`).
  - Los **convertidores** (`ClienteConvertidor`, `UsuarioConvertidor`, `EmpleadoConvertidor`, `TicketConvertidor`) convierten del dominio a los DTO. No acceden a la base de datos.
- **dtos**: los objetos que se envían a la interfaz. Nunca llevan la contraseña ni el código de seguridad de la tarjeta.

### Conversión a DTO

Spring no convierte entidades a DTO por sí solo: Jackson solo serializa el objeto que el controlador devuelve. Se evaluaron tres opciones:

| Opción | Ventaja | Desventaja |
|---|---|---|
| MapStruct | Genera el código en compilación | Agrega una dependencia y un procesador de anotaciones al `pom.xml`, y la lógica (enmascarar la tarjeta, calcular `escalable`) termina en anotaciones o métodos por defecto |
| ModelMapper | Poco código | Funciona por reflexión y por nombres: un campo renombrado falla en ejecución, no al compilar |
| Convertidores escritos a mano | Sin dependencias, errores detectados al compilar, reglas explícitas | Más líneas de código |

Se eligieron **convertidores escritos a mano** (`@Component` en `mapeo/`), porque son pocos DTO y varios necesitan reglas propias: la tarjeta se enmascara (`**** 1111`), la franquicia sale de la subclase, la fecha del ticket se formatea y `escalable` depende de la regla del validador.

## Patrones de diseño en el código

| Patrón | Clases | Cómo se aplica |
|---|---|---|
| Facade | Cada `Service` y su `ServiceImp` | El controlador solo conoce la interfaz `Service`. Detrás de ella, el `ServiceImp` coordina validadores, mappers y convertidores. |
| Builder | `CreadorTarjeta` (abstracto), `CreadorTarjetaVisa`, `CreadorTarjetaMasterCard`, `CreadorTarjetaDiners` | Cada constructor concreto arma la tarjeta de su franquicia con los mismos pasos (`asignarNumero`, `asignarFechaExpiracion`, `asignarCodigoSeguridad`). El director (`PortalClienteServiceImp` al registrar, `TarjetaCreditoMapper` al leer) escoge el constructor con `reconoce(numero)` y llama a `crearTarjeta`. |
| Template Method | `TarjetaCredito` y sus subclases | `esTarjetaValida()` es `final` y fija el orden de los pasos. Cada franquicia redefine solo `esPrefijoValido()` y `esTotalDigitosValido()`. |
| Visitor | `Dominio`, `DominioVisitor`, `RegistroDominio`, `VisitorRegistroDominio` | `RegistroDominio.aceptar(visitante)` delega en `visitar`, que convierte el registro a XML y lo envía a los registradores. |

## Requisitos previos

- **Con Docker**: Docker Desktop (o Docker Engine con el complemento Compose).
- **Sin Docker**: Java 17 o superior, Maven 3.9 (o NetBeans/IntelliJ), Node 18 o superior y PostgreSQL 16.

## Variables de entorno

| Variable | Dónde se usa | Valor por defecto |
|---|---|---|
| `POSTGRES_DB` | Nombre de la base | `chibchaweb_app` |
| `POSTGRES_USER` | Usuario de la base | `chibchaweb` |
| `POSTGRES_PASSWORD` | Contraseña de la base | `chibchaweb` |
| `PUERTO_POSTGRES` | Puerto de PostgreSQL en el equipo | `5433` |
| `PUERTO_BACKEND` | Puerto del backend en el equipo | `8080` |
| `PUERTO_FRONTEND` | Puerto del frontend en el equipo | `5173` |
| `ESPERA_VALIDACION_MS` | Espera simulada del verificador de dominios | `10000` |
| `ZONA_HORARIA` | Zona horaria del backend y de la base (fechas de los tickets) | `America/Bogota` |
| `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | Conexión del backend (Compose las arma a partir de las anteriores) | ver `application.properties` |

Para cambiarlas, copia `.env.example` como `.env` y edita los valores. Sin Docker, el backend lee `application.properties` y acepta las mismas propiedades como variables de entorno o con `-D`. Además:

- `-Dchibchaweb.validacion.espera.ms=...` cambia la espera del verificador de dominios.
- `-Dchibchaweb.registradores.dir=...` cambia la carpeta donde quedan los XML de dominios.

## Ejecución

### Con Docker Compose (recomendada)

En Windows basta con abrir Docker Desktop y hacer doble clic en `iniciar.bat` (y `detener.bat` para pararlo). El registro del arranque queda en `arranque.log`. Desde una terminal es lo mismo que:

```
docker compose up --build
```

Levanta tres contenedores:

- `postgres`: PostgreSQL 16, en el puerto 5433 del equipo (para no chocar con un PostgreSQL instalado).
- `backend`: Spring Boot, en el puerto 8080. Espera a que la base esté lista, gracias a su `healthcheck`.
- `frontend`: React compilado y servido con Nginx, en `http://localhost:5173`. Nginx reenvía `/api` al backend.

La primera vez tarda unos minutos porque descarga imágenes y dependencias. Para detenerlo usa `docker compose down`; los datos quedan en el volumen `datos-chibchaweb`. Para empezar de cero, usa `docker compose down -v`.

### Sin Docker

1. **Base de datos**: crea en PostgreSQL el usuario `chibchaweb` con contraseña `chibchaweb` y la base `chibchaweb_app` de su propiedad.
2. **Backend**: `cd backend` y luego `mvn spring-boot:run`. Queda en `http://localhost:8080`.
3. **Frontend**: `cd frontend` y luego `npm run iniciar`. El comando instala las dependencias y abre `http://localhost:5173`. Vite reenvía `/api` al puerto 8080.

## Base de datos

- Al arrancar, el backend ejecuta `schema.sql` y `data.sql` (`spring.sql.init.mode=always`). Los dos scripts son idempotentes: se pueden ejecutar en cada arranque sin duplicar datos. Las sentencias terminan en `^;` para que los bloques `DO $$ … $$` no se partan.
- **Tablas**: `rol`, `permiso`, `rol_permiso`, `usuario`, `empleado`, `cliente`, `paquete_hosting`, `solicitud_cliente`, `solicitud_cobro_dominio`, `solicitud_cobro_sol_cliente` y `ticket`.
- **Tarjeta**: es parte del cliente (composición), así que se guarda en las columnas `tarjeta_*` de la fila del cliente (mapeo dependiente).
- **Solicitudes de cobro**: `SolicitudCobro` se guarda con una tabla por cada clase concreta.
- **Contraseñas**: se guardan solo como hash BCrypt (`Usuario.encriptarContraseña`), que incluye una sal aleatoria. Nunca se guardan en texto plano ni se descifran: al iniciar sesión, `Usuario.verificarContraseña` usa `BCryptPasswordEncoder.matches`.

Cuentas iniciales (contraseña `Chibcha2026*`):

| Correo | Rol | Módulo |
|---|---|---|
| admin@chibchaweb.co | Administrador | Gestión de usuarios |
| tecnico@chibchaweb.co | Técnico | Servicio técnico |
| clientes@chibchaweb.co | Gestor de clientes | Gestión de clientes |
| rrhh@chibchaweb.co | Gestor de empleados | Gestión de empleados |

Los clientes se crean desde **Registrarse**. Tarjetas de prueba, con cualquier fecha futura (MM/AA) y un CVV de 3 dígitos:

- Visa: `4111 1111 1111 1111`
- MasterCard: `5555 5555 5555 4444`
- Diners: `3056 9309 0259 04`

## API REST

| Método | Ruta | Operación del Service |
|---|---|---|
| POST | `/api/autorizacion/iniciar-sesion` | `iniciarSesion(CredencialesDTO)` |
| POST | `/api/autorizacion/registro` | `registrarUsuarioCliente(CredencialesDTO)` |
| GET | `/api/portal-cliente/cliente?idUsuario=` | `getDatosCliente` |
| POST | `/api/portal-cliente/cliente` | `crearCliente` |
| POST | `/api/portal-cliente/solicitudes` | `crearSolicitudCliente` |
| GET | `/api/portal-cliente/tickets?idCliente=` | `consultarTicketsCliente` |
| POST | `/api/portal-cliente/reportes` | `reportarProblemaSitioWeb` |
| POST | `/api/portal-cliente/registro-dominio` | `solicitarRegistroDominio` |
| GET | `/api/gestion-clientes/clientes` | `consultarClientes` |
| GET | `/api/gestion-clientes/clientes/{idCliente}/solicitudes` | `consultarSolicitudesCliente` |
| PUT | `/api/gestion-clientes/clientes` | `modificarCliente` |
| GET | `/api/gestion-empleados/empleados` | `consultarEmpleados` |
| POST | `/api/gestion-empleados/empleados` | `crearEmpleado` |
| POST | `/api/gestion-usuarios/usuarios` | `crearUsuario` |
| GET | `/api/servicio-tecnico/tickets` | `consultarTickets` |
| GET | `/api/servicio-tecnico/tickets/{idTicket}` | `consultarDetallesTicket` |
| POST | `/api/servicio-tecnico/tickets/{idTicket}/escalar` | `escalarTicket` |
| POST | `/api/servicio-tecnico/tickets/{idTicket}/completar` | `completarTicket` |

Los errores llegan como `{"mensaje": "..."}`. Los convierte `ManejadorErrores` según la excepción:

| Excepción | Código HTTP | Significado |
|---|---|---|
| `IllegalArgumentException` | 400 | Datos no válidos |
| `IllegalStateException` | 409 | Conflicto, por ejemplo un correo o una cédula repetidos |
| Error de base de datos | 503 | La base no respondió |

## Diferencias con el modelo

Todo lo que se agregó y no está en el modelo estructural, y cada diferencia entre el modelo y el código, está en [`JUSTIFICACIONES.md`](JUSTIFICACIONES.md), con el motivo y su relación con los modelos.
