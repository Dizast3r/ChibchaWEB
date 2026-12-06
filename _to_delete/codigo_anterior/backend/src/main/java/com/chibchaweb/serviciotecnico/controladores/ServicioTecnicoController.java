package com.chibchaweb.serviciotecnico.controladores;

import com.chibchaweb.comun.Mensaje;
import com.chibchaweb.serviciotecnico.dtos.TicketDTO;
import com.chibchaweb.serviciotecnico.servicios.ServicioTecnicoService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP la consulta de tickets y las acciones del técnico: escalar y completar.
 */
@RestController
@RequestMapping("/api/servicio-tecnico")
public class ServicioTecnicoController {

    private final ServicioTecnicoService servicio;

    /** @param servicio fachada del módulo de servicio técnico */
    public ServicioTecnicoController(ServicioTecnicoService servicio) {
        this.servicio = servicio;
    }

    /** @return todos los tickets */
    @GetMapping("/tickets")
    public List<TicketDTO> consultarTickets() {
        return servicio.consultarTickets();
    }

    /**
     * @param idTicket identificador del ticket
     * @return 200 con el detalle, o 404 si no existe
     */
    @GetMapping("/tickets/{idTicket}")
    public ResponseEntity<?> consultarDetallesTicket(@PathVariable("idTicket") UUID idTicket) {
        TicketDTO ticket = servicio.consultarDetallesTicket(idTicket);
        return ticket == null ? ResponseEntity.status(HttpStatus.NOT_FOUND).body(new Mensaje("No existe el ticket"))
                : ResponseEntity.ok(ticket);
    }

    /**
     * @param idTicket identificador del ticket
     * @return 200 si se escaló, o 409 si no se puede escalar
     */
    @PostMapping("/tickets/{idTicket}/escalar")
    public ResponseEntity<Mensaje> escalarTicket(@PathVariable("idTicket") UUID idTicket) {
        return servicio.escalarTicket(idTicket) ? ResponseEntity.ok(new Mensaje("Ticket escalado correctamente"))
                : ResponseEntity.status(HttpStatus.CONFLICT).body(new Mensaje("El ticket no se puede escalar"));
    }

    /**
     * @param idTicket identificador del ticket
     * @return 200 si se completó, o 409 si no se puede completar
     */
    @PostMapping("/tickets/{idTicket}/completar")
    public ResponseEntity<Mensaje> completarTicket(@PathVariable("idTicket") UUID idTicket) {
        return servicio.completarTicket(idTicket) ? ResponseEntity.ok(new Mensaje("Ticket marcado correctamente"))
                : ResponseEntity.status(HttpStatus.CONFLICT).body(new Mensaje("El ticket no se puede marcar como completado"));
    }
}
