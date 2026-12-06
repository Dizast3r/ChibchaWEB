package com.chibchaweb.portalcliente.controladores;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.PlanDePago;
import com.chibchaweb.portalcliente.dominio.PaqueteHosting;
import com.chibchaweb.portalcliente.dominio.RegistroDominio;
import com.chibchaweb.portalcliente.servicios.PortalClienteService;
import com.chibchaweb.serviciotecnico.dominio.Ticket;
import com.chibchaweb.serviciotecnico.dtos.TicketDTO;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP las operaciones de {@link PortalClienteService}.
 *
 * <p>Los clientes se envían como la entidad {@link Cliente}, porque el modelo no define un DTO de cliente
 * en sus diagramas; el código de seguridad de la tarjeta y el hash de la contraseña están marcados con
 * {@code @JsonIgnore}. Las peticiones que no corresponden a una clase del modelo llegan como un
 * {@code Map} de JSON, y las respuestas de mensaje llevan el cuerpo {@code {"mensaje": "..."}}.</p>
 */
@RestController
@RequestMapping("/api/portal-cliente")
public class PortalClienteController {

    private final PortalClienteService servicio;

    /** @param servicio fachada del portal del cliente */
    public PortalClienteController(PortalClienteService servicio) {
        this.servicio = servicio;
    }

    /**
     * @param idUsuario usuario con sesión iniciada
     * @return 200 con su perfil de cliente; 204 si aún no lo ha creado; 503 si falla la base de datos
     */
    @GetMapping("/cliente")
    public ResponseEntity<?> getDatosCliente(@RequestParam("idUsuario") UUID idUsuario) {
        try {
            Cliente cliente = servicio.getDatosCliente(idUsuario);
            return cliente == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(cliente);
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * Crea el perfil de cliente.
     *
     * @param datos JSON con {@code cedula}, {@code nombres}, {@code apellidos}, {@code direccion},
     *              {@code telefono}, {@code urlSitioWeb}, {@code idUsuario} y {@code tarjeta}, que a su vez trae
     *              {@code numeroTarjeta}, {@code fechaExpiracion} y {@code codigoSeguridad}
     * @return 201 con el cliente creado; 400 si un dato no es válido; 409 si el usuario ya tiene perfil o la
     *         cédula ya existe; 503 si falla la base de datos
     */
    @PostMapping("/cliente")
    public ResponseEntity<?> crearCliente(@RequestBody Map<String, Object> datos) {
        try {
            Map<?, ?> tarjeta = datos.get("tarjeta") instanceof Map<?, ?> t ? t : Map.of();
            // La operación del modelo recibe la tarjeta como un solo texto: numero;MM/AA;codigo.
            String textoTarjeta = tarjeta.isEmpty() ? null
                    : tarjeta.get("numeroTarjeta") + ";" + tarjeta.get("fechaExpiracion") + ";" + tarjeta.get("codigoSeguridad");
            Cliente cliente = servicio.crearCliente((String) datos.get("cedula"), (String) datos.get("direccion"), textoTarjeta,
                    (String) datos.get("telefono"), (String) datos.get("urlSitioWeb"), UUID.fromString((String) datos.get("idUsuario")),
                    (String) datos.get("nombres"), (String) datos.get("apellidos"));
            return ResponseEntity.status(HttpStatus.CREATED).body(cliente);
        } catch (IllegalArgumentException | ClassCastException | NullPointerException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage() == null ? "Faltan datos del cliente" : e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", e.getMessage()));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * Registra una solicitud de hosting.
     *
     * @param datos JSON con {@code idCliente}, {@code paqueteHosting} (nombre del paquete) y {@code planDePago}
     * @return 201 con la solicitud registrada; 400 si faltan datos; 503 si falla la base de datos
     */
    @PostMapping("/solicitudes")
    public ResponseEntity<?> crearSolicitudCliente(@RequestBody Map<String, String> datos) {
        try {
            Cliente cliente = new Cliente();
            cliente.setIdCliente(UUID.fromString(datos.get("idCliente")));
            PaqueteHosting paquete = new PaqueteHosting();
            paquete.setNombre(datos.get("paqueteHosting"));
            PlanDePago plan = datos.get("planDePago") == null ? null : PlanDePago.valueOf(datos.get("planDePago"));
            return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearSolicitudCliente(cliente, paquete, plan));
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Faltan datos de la solicitud (paquete de hosting o plan de pago)"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", e.getMessage()));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * Consulta los tickets del cliente. {@link PortalClienteService#buscarTicketsCliente} devuelve entidades
     * {@link Ticket}; antes de responder se copian a {@link TicketDTO} con {@link BeanUtils#copyProperties} de
     * Spring, para no enviar los datos del cliente solicitante. La fecha se envía como texto
     * {@code yyyy-MM-dd HH:mm} y {@code escalable} es siempre {@code false}, porque el cliente no escala tickets.
     *
     * @param idCliente cliente con sesión iniciada
     * @return 200 con sus tickets; 503 si falla la base de datos
     */
    @GetMapping("/tickets")
    public ResponseEntity<?> buscarTicketsCliente(@RequestParam("idCliente") UUID idCliente) {
        try {
            List<TicketDTO> tickets = new ArrayList<>();
            for (Ticket ticket : servicio.buscarTicketsCliente(idCliente)) {
                TicketDTO ticketDTO = new TicketDTO();
                BeanUtils.copyProperties(ticket, ticketDTO);
                ticketDTO.setFechaCreacion(ticket.getFechaCreacion() == null ? null
                        : new SimpleDateFormat("yyyy-MM-dd HH:mm").format(ticket.getFechaCreacion()));
                ticketDTO.setCorreoSolicitante(ticket.getSolicitante().getUsuario().getCorreo());
                tickets.add(ticketDTO);
            }
            return ResponseEntity.ok(tickets);
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * Reporta un problema del sitio web del cliente.
     *
     * @param datos JSON con {@code idCliente} y {@code descripcion}
     * @return 201 si se creó el ticket; 400 si la descripción es muy corta; 503 si no se pudo guardar
     */
    @PostMapping("/reportes")
    public ResponseEntity<Map<String, String>> reportarProblemaSitioWeb(@RequestBody Map<String, String> datos) {
        try {
            return servicio.reportarProblemaSitioWeb(UUID.fromString(datos.get("idCliente")), datos.get("descripcion"))
                    ? ResponseEntity.status(HttpStatus.CREATED).body(Map.of("mensaje", "Ticket enviado correctamente"))
                    : ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("mensaje", "No se pudo registrar el ticket"));
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "La descripción del problema debe tener al menos 10 caracteres"));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * Solicita el registro de un dominio. Tarda lo que tarde el verificador (unos 10 segundos).
     *
     * @param registroDominio JSON con {@code correo}, {@code nombreCompleto}, {@code nombreDominio} y {@code telefono}
     * @return 200 con {@code aprobada} y {@code mensaje}; 409 si no hay un cliente con ese correo; 503 si falla
     *         la base de datos
     */
    @PostMapping("/registro-dominio")
    public ResponseEntity<?> solicitarRegistroDominio(@RequestBody RegistroDominio registroDominio) {
        try {
            boolean aprobada = servicio.solicitarRegistroDominio(registroDominio.getCorreo(), registroDominio.getNombreCompleto(),
                    registroDominio.getNombreDominio(), registroDominio.getTelefono());
            return ResponseEntity.ok(Map.of("aprobada", aprobada, "mensaje", aprobada ? "Solicitud de dominio procesada correctamente"
                    : "Tu validación de dominio ha sido rechazada, por favor revisa tus datos o actualízalos"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", e.getMessage()));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }
}
