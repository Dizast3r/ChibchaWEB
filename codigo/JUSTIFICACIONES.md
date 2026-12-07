# Justificación de las adiciones y diferencias con el modelo

El código sigue el modelo estructural (modelo de dominio con Service, con Mapper y con DTOs) y el modelo funcional (casos de uso y diagramas de actividades) del documento *Modelado Funcional y Estructural del proyecto ChibchaWeb*.

Regla aplicada: el código solo tiene las clases, atributos y operaciones que aparecen en los diagramas del modelo estructural. No hay clases auxiliares, `record`, convertidores ni métodos de apoyo que no estén en el modelo. La lógica que antes estaba en métodos privados quedó escrita dentro de la operación del modelo que la usa.

Este archivo lista lo poco que no está en el modelo y las diferencias que quedan entre el modelo y el código. Ninguna se resolvió en silencio.

## 1. Elementos que no están en el modelo estructural

| Elemento | Motivo | Justificación tecnológica | Relación con los modelos |
|---|---|---|---|
| Controladores REST (`<módulo>/controladores/*Controller`) | La interfaz web necesita un punto de entrada HTTP para cada módulo, y el enunciado pide la carpeta `controladores` | `@RestController` de Spring. El controlador solo recibe la petición, llama a la interfaz `Service` y traduce el resultado o la excepción a un código HTTP. Las respuestas de mensaje son un `Map` (`{"mensaje": "..."}`), sin clases propias | Los diagramas empiezan en la interfaz `Service`, que es la fachada; los controladores son la capa que está por encima |
| `ChibchaWebApplication` | Punto de arranque | Spring Boot necesita una clase con `@SpringBootApplication` y `main` | Infraestructura; no representa ningún concepto del dominio |
| Atributos con las dependencias de cada `ServiceImp` y de cada Mapper (`usuarioMapper`, `validador`, `jdbc`…) | Cada clase necesita las clases con las que el diagrama la relaciona | Spring las inyecta por el constructor | Son las relaciones «usa» de los diagramas, guardadas como atributos |
| `@JsonIgnore` en `Usuario.getContraseñaHash()`, `TarjetaCredito.getCodigoSeguridad()` y `SolicitudCliente.getCliente()` | Los clientes, las solicitudes y los empleados se envían como entidades porque el modelo no les define un DTO en sus diagramas | Anotación nativa de Jackson: el hash y el código de seguridad nunca salen del servidor, y las solicitudes no repiten los datos del cliente | No agrega atributos ni operaciones |
| Bloqueo por intentos en `AutorizacionController` | Requerimiento: bloquear el acceso 15 minutos después de 3 intentos fallidos | Dos mapas en memoria (intentos por correo y vencimiento del bloqueo). Está en el controlador porque `iniciarSesion(CredencialesInicioDTO): UsuarioDTO` no tiene cómo informar los intentos restantes | Las clases `ControlDeAutorización` y `ControlDeRegistro` del modelo no aparecen en ningún diagrama, así que no se implementaron. El contador se reinicia si se reinicia el servidor |

## 2. Diferencias entre el modelo y el código

| Elemento del modelo | Cómo quedó en el código | Motivo |
|---|---|---|
| `registrarUsuarioCliente(CredencialesRegistroDTO)` | Ignora `nombreRol` y asigna siempre el rol "Cliente" | Una persona que se registra sola no puede elegir su rol |
| `ClienteDTO` y `TarjetaCreditoDTO` | No se implementaron | Están en el proyecto de Enterprise Architect pero no aparecen en ningún diagrama |
| Conversión a DTO | `BeanUtils.copyProperties` de Spring | Herramienta nativa del framework; no agrega clases. `Usuario` y `Ticket` se convierten dentro de `AutorizacionUsuarioServiceImp` y `ServicioTecnicoServiceImp`, porque en el modelo esos servicios devuelven DTO; los tickets del cliente se convierten en el controlador, porque `buscarTicketsCliente` devuelve entidades. Los empleados se envían como la entidad `Empleado`, porque el modelo no define un DTO para el empleado |
| `ValidacionDominioService` | `ValidadorDominioServiceImp` revisa el formato de los datos y luego simula el verificador externo (espera configurable y resultado aleatorio) | El verificador real no existe todavía |
| Envío del XML a los registradores | `VisitorRegistroDominio` deja el archivo XML en una carpeta (`registradores/`); los textos se escapan con `HtmlUtils` de Spring | No hay integración real con un registrador |
| `empleado.id_usuario` admite `NULL` en la base | Así quedó | `GestionEmpleadoService.crearEmpleado(edad, fechaDeIngreso, puesto, salario, nombres, apellidos)` no recibe el usuario del empleado |
