# ChibchaWeb – código

Implementación del documento *Modelado Funcional y Estructural del proyecto ChibchaWeb*.

| Parte | Tecnología | Carpeta |
|---|---|---|
| Backend (modelo de dominio con Mapper y con Service) | Java 17 + Spring Boot 3 (web + JDBC) | `backend/` |
| Frontend (bocetos de la sección 9) | React 18 + Vite (JavaScript/JSX y CSS) | `frontend/` |
| Base de datos (modelo relacional, sección 8) | PostgreSQL 16 (SQL) | `backend/src/main/resources/schema.sql` |

## Cómo correrlo

### Opción 1: con Docker (recomendada)

Requisito: [Docker Desktop](https://www.docker.com/products/docker-desktop/) abierto.

```
docker compose up --build
```

Esto levanta tres contenedores:
- `postgres`: PostgreSQL 16, en el puerto 5433 del equipo.
- `backend`: Spring Boot, en el puerto 8080.
- `frontend`: React servido con Nginx.

Abre `http://localhost:5173`. La primera vez tarda unos minutos porque descarga las imágenes y las dependencias. Para detenerlo usa `docker compose down`.

### Opción 2: sin Docker

Requisitos: Java 17+, Maven (o NetBeans), Node 18+ y PostgreSQL.

1. **Base de datos**: en PostgreSQL, crea el usuario `chibchaweb` con contraseña `chibchaweb` y la base `chibchaweb_app` de su propiedad.
2. **Backend**: `cd backend` y `mvn spring-boot:run` (o **Run** en NetBeans). Al arrancar crea las tablas y carga los datos iniciales (`schema.sql` y `data.sql`). Queda en `http://localhost:8080`. Si sale *Port 8080 was already in use*, es que ya hay otra instancia corriendo: detenla antes.
3. **Frontend**: `cd frontend` y `npm run iniciar`. Instala las dependencias y abre `http://localhost:5173`.

Cuentas iniciales (contraseña `Chibcha2026*`):

| Correo | Rol | Módulo |
|---|---|---|
| admin@chibchaweb.co | Administrador | Gestión de Usuarios |
| tecnico@chibchaweb.co | Técnico | Servicio Técnico |
| clientes@chibchaweb.co | Gestor de clientes | Gestión de Clientes |
| rrhh@chibchaweb.co | Gestor de empleados | Gestión de Empleados |

Los clientes se crean desde **Registrarse**. Tarjetas de prueba: Visa `4111 1111 1111 1111`, MasterCard `5555 5555 5555 4444`, Diners `3056 9309 0259 04`, con cualquier fecha futura (MM/AA) y CVV de 3 dígitos.

## Correspondencia con el documento

- **Paquetes Java = módulos del modelo**: `autorizaciondeusuario`, `portalcliente`, `gestiondecliente`, `gestionempleado`, `gestiondeusuario`, `serviciotecnico`. Cada módulo se divide en cuatro carpetas: `controllers` (el controlador REST del módulo), `service` (la interfaz Service, su ServiceImp y el validador), `dominio` (entidades, enumeraciones, creadores e interfaces del dominio) y `mappers` (acceso a datos con JdbcTemplate). Gestión de Usuarios solo tiene `controllers` y `service`, porque reutiliza el dominio y los mappers de Autorización. En `comun/` quedan `Respuestas` (convierte los objetos a JSON) y `ManejadorErrores` (traduce las excepciones a códigos HTTP), que usan todos los controladores. Cada clase, atributo y método tiene el nombre y el tipo del diccionario de clases (secciones 5 y 6), con un get y un set por atributo.
- **Patrones (sección 7)**:
  - Visitor: `RegistroDominio`, `VisitorRegistroDominio`.
  - Template Method: `TarjetaCredito.esTarjetaValida()` es `final`.
  - Factory Method: `CreadorTarjeta*`.
  - Facade: cada `Service` con su `ServiceImp`.
- **Persistencia**: cada `Mapper` del diagrama usa `JdbcTemplate` (Spring JDBC) con SQL escrito a mano; no hay repositorios de Spring Data ni JPA. Mapeo dependiente de la tarjeta en la tabla `cliente`, y una tabla por cada clase concreta de `SolicitudCobro` (sección 8.4).
- **Casos de uso implementados**: los que tienen diagrama de actividades (AUTH-01 a 03, CLT-01, 02, 03, 05, 07, 08 y 09, CGST-01 a 03, EGST-01 a 03, UGST-01 y 02, ST-01, 02, 04 y 05). Cada pantalla sigue su flujo: campos resaltados en rojo, 3 intentos y luego regreso, y ventanas emergentes de éxito y de error.
- **Requerimientos no funcionales**:
  - RNF-1: la validación de dominio responde en unos 10 s.
  - RNF-2: bloqueo de 15 minutos tras 3 intentos fallidos.
  - RNF-3: validación inmediata en el navegador.
  - RNF-4: `Usuario.encriptarContraseña` y `Usuario.verificarContraseña` usan `BCryptPasswordEncoder` de Spring Security (dependencia `spring-security-crypto`); BCrypt genera una sal aleatoria y la guarda dentro del hash.
- **Fuera del modelo** (infraestructura necesaria para que funcione):
  - Los controladores REST (carpeta `controllers` de cada módulo), que solo usan las fachadas `Service`.
  - El envío al registrador de dominios queda simulado: `VisitorRegistroDominio` deja el XML en la carpeta `registradores/`.
