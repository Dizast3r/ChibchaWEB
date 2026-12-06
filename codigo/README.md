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
│           └── <módulo>/
│               ├── controladores/   controlador REST del módulo
│               ├── servicios/       interfaz Service, su ServiceImp y el validador
│               ├── dominio/         entidades, enumeraciones y clases de los patrones
│               ├── mapeo/           Mappers (JdbcTemplate)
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

Los módulos del backend son `autorizaciondeusuario`, `portalcliente`, `gestiondecliente`, `gestionempleado`, `gestiondeusuario` y `serviciotecnico`. `gestiondeusuario` solo tiene `controladores` y `servicios`, porque trabaja con el `Usuario`, el `Rol` y los mappers de `autorizaciondeusuario`. `portalcliente` y `gestiondecliente` no tienen `dtos`, porque en los diagramas del modelo no aparece ningún DTO para ellos: responden con las entidades `Cliente` y `SolicitudCliente`.

### Responsabilidad de cada capa del backend

- **controladores**: reciben la petición HTTP, arman los objetos de entrada y llaman solo a la interfaz `Service` de su módulo. No tienen reglas de negocio, salvo el bloqueo por intentos de inicio de sesión (ver `JUSTIFICACIONES.md`).
- **servicios**: la interfaz `Service` es la fachada del módulo. El `ServiceImp` coordina las validaciones y los mappers. El validador agrupa las reglas de los datos de entrada.
- **dominio**: las clases del modelo de dominio, con sus atributos, getters y setters. Aquí viven los patrones Visitor, Template Method y Builder.
- **mapeo**: los **Mappers** del modelo (`ClienteMapper`, `TicketMapper`…) convierten entre la base de datos y el dominio. Usan `JdbcTemplate` con SQL escrito a mano; cada consulta convierte sus filas en objetos con un `RowMapper` (una lambda de Spring JDBC).
- **dtos**: los DTO que aparecen en los diagramas del modelo (`CredencialesInicioDTO`, `CredencialesRegistroDTO`, `UsuarioDTO`, `EmpleadoDTO`, `TicketDTO`). Ninguno de los que salen del servidor lleva la contraseña.

El código solo tiene las clases, atributos y operaciones del modelo estructural. Lo único que no está en el modelo son los controladores REST y la clase de arranque de Spring Boot, que el modelo no representa porque son la entrada HTTP (ver `JUSTIFICACIONES.md`).

### Conversión a DTO

Spring no convierte entidades a DTO por sí solo: Jackson solo serializa el objeto que el controlador devuelve. Para no agregar clases que no están en el modelo, la copia se hace con una herramienta nativa del framework: **`BeanUtils.copyProperties` de Spring** (`org.springframework.beans`, incluida en Spring Boot). Copia todos los atributos que tienen el mismo nombre y tipo en la entidad y en el DTO, sin dependencias nuevas como MapStruct o ModelMapper.

| Entidad → DTO | Dónde se copia | Qué se asigna aparte |
|---|---|---|
| `Usuario` → `UsuarioDTO` | `AutorizacionUsuarioServiceImp.iniciarSesion` | Nada: `idUsuario`, `correo` y `rol` coinciden. El hash no se copia porque el DTO no lo tiene. |
| `Ticket` → `TicketDTO` | `ServicioTecnicoServiceImp.consultarTickets` | La fecha (de `Date` a texto `yyyy-MM-dd HH:mm`), `correoSolicitante` (del usuario del cliente) y `escalable` (de `ValidadorServicioTecnico.sePuedeEscalar`). |
| `Empleado` → `EmpleadoDTO` | `GestionEmpleadoController`, porque `GestionEmpleadoService` devuelve la entidad | `correo` (del usuario del empleado). |
| `Ticket` → `TicketDTO` (tickets del cliente) | `PortalClienteController`, porque `buscarTicketsCliente` devuelve entidades | La fecha y `correoSolicitante`; `escalable` queda en `false` porque el cliente no escala tickets. |

Los clientes se envían como la entidad `Cliente`. El código de seguridad de la tarjeta y el hash de la contraseña están marcados con `@JsonIgnore` de Jackson, así que no salen del servidor; la interfaz muestra solo los últimos 4 dígitos de la tarjeta.

## Patrones de diseño en el código

| Patrón | Clases | Cómo se aplica |
|---|---|---|
| Facade | Cada `Service` y su `ServiceImp` | El controlador solo conoce la interfaz `Service`. Detrás de ella, el `ServiceImp` coordina validadores y mappers. |
| Builder | `CreadorTarjeta` (abstracto), `CreadorTarjetaVisa`, `CreadorTarjetaMasterCard`, `CreadorTarjetaDiners` | Cada constructor concreto implementa `crearTarjeta` para armar la tarjeta de su franquicia y `reconoce` para saber si un número le corresponde. El director (`PortalClienteServiceImp` al registrar; `ClienteMapper` y `TarjetaCreditoMapper` al leer) escoge el constructor con `reconoce(numero)` y llama a `crearTarjeta`. |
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
| POST | `/api/autorizacion/iniciar-sesion` | `iniciarSesion(CredencialesInicioDTO)` |
| POST | `/api/autorizacion/registro` | `registrarUsuarioCliente(CredencialesRegistroDTO)` |
| GET | `/api/portal-cliente/cliente?idUsuario=` | `getDatosCliente` |
| POST | `/api/portal-cliente/cliente` | `crearCliente` |
| POST | `/api/portal-cliente/solicitudes` | `crearSolicitudCliente` |
| GET | `/api/portal-cliente/tickets?idCliente=` | `buscarTicketsCliente` |
| POST | `/api/portal-cliente/reportes` | `reportarProblemaSitioWeb` |
| POST | `/api/portal-cliente/registro-dominio` | `solicitarRegistroDominio` |
| GET | `/api/gestion-clientes/clientes` | `consultarClientes` |
| GET | `/api/gestion-clientes/clientes/{idCliente}/solicitudes` | `consultarSolicitudesCliente` |
| PUT | `/api/gestion-clientes/clientes` | `modificarCliente` |
| GET | `/api/gestion-empleados/empleados` | `consultarEmpleados` |
| POST | `/api/gestion-empleados/empleados` | `crearEmpleado` |
| POST | `/api/gestion-usuarios/usuarios` | `crearUsuario(CredencialesRegistroDTO)` |
| GET | `/api/servicio-tecnico/tickets` | `consultarTickets` |
| GET | `/api/servicio-tecnico/tickets/{idTicket}` | `consultarDetallesTicket` |
| POST | `/api/servicio-tecnico/tickets/{idTicket}/escalar` | `escalarTicket` |
| POST | `/api/servicio-tecnico/tickets/{idTicket}/completar` | `completarTicket` |

Los errores llegan como `{"mensaje": "..."}` (un `Map` de Java, sin clase propia). Cada controlador atrapa las excepciones del servicio y responde según el tipo:

| Excepción | Código HTTP | Significado |
|---|---|---|
| `IllegalArgumentException` | 400 | Datos no válidos |
| `IllegalStateException` | 409 | Conflicto, por ejemplo un correo o una cédula repetidos |
| Error de base de datos | 503 | La base no respondió |

## Diferencias con el modelo

Todo lo que se agregó y no está en el modelo estructural, y cada diferencia entre el modelo y el código, está en [`JUSTIFICACIONES.md`](JUSTIFICACIONES.md), con el motivo y su relación con los modelos.
