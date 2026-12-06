package com.chibchaweb.serviciotecnico.controladores;

import com.chibchaweb.serviciotecnico.dtos.TicketDTO;
import com.chibchaweb.serviciotecnico.servicios.ServicioTecnicoService;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP la consulta de tickets y las acciones del técnico: escalar y completar. El portal del
 * cliente también usa la consulta de tickets para mostrarle al cliente los suyos. Los mensajes de
 * respuesta llevan el cuerpo {@code {"mensaje": "..."}}.
 */
@RestController
@RequestMapping("/api/servicio-tecnico")
public class ServicioTecnicoController {

    private final ServicioTecnicoService servicio;

    /** @param servicio fachada del módulo de servicio técnico */
    public ServicioTecnicoController(ServicioTecnicoService servicio) {
        this.servicio = servicio;
    }

    /** @return 200 con todos los tickets; 503 si falla la base de datos */
    @GetMapping("/tickets")
    public ResponseEntity<?> consultarTickets() {
        try {
            return ResponseEntity.ok(servicio.consultarTickets());
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * @param idTicket identificador del ticket
     * @return 200 con el detalle; 404 si no existe; 503 si falla la base de datos
     */
    @GetMapping("/tickets/{idTicket}")
    public ResponseEntity<?> consultarDetallesTicket(@PathVariable("idTicket") UUID idTicket) {
        try {
            TicketDTO ticket = servicio.consultarDetallesTicket(idTicket);
            return ticket == null ? ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", "No existe el ticket"))
                    : ResponseEntity.ok(ticket);
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * @param idTicket identificador del ticket
     * @return 200 si se escaló; 409 si no se puede escalar; 503 si falla la base de datos
     */
    @PostMapping("/tickets/{idTicket}/escalar")
    public ResponseEntity<Map<String, String>> escalarTicket(@PathVariable("idTicket") UUID idTicket) {
        try {
            return servicio.escalarTicket(idTicket) ? ResponseEntity.ok(Map.of("mensaje", "Ticket escalado correctamente"))
                    : ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", "El ticket no se puede escalar"));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * @param idTicket identificador del ticket
     * @return 200 si se completó; 409 si no se puede completar; 503 si falla la base de datos
     */
    @PostMapping("/tickets/{idTicket}/completar")
    public ResponseEntity<Map<String, String>> completarTicket(@PathVariable("idTicket") UUID idTicket) {
        try {
            return servicio.completarTicket(idTicket) ? ResponseEntity.ok(Map.of("mensaje", "Ticket marcado correctamente"))
                    : ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", "El ticket no se puede marcar como completado"));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }
}
