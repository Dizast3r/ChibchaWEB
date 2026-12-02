package com.chibchaweb.serviciotecnico.controllers;

import com.chibchaweb.comun.Respuestas;

import com.chibchaweb.serviciotecnico.service.ServicioTecnicoService;
import com.chibchaweb.serviciotecnico.dominio.Ticket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Capa de presentación del Módulo 6 – Servicio Técnico. Solo conoce la fachada ServicioTecnicoService. */
@RestController
@RequestMapping("/api/servicio-tecnico")
public class ServicioTecnicoController {

    private final ServicioTecnicoService servicio;

    public ServicioTecnicoController(ServicioTecnicoService servicio) {
        this.servicio = servicio;
    }

    /** ST-02 Consultar tickets actuales. */
    @GetMapping("/tickets")
    public List<Map<String, Object>> consultarTickets() {
        List<Map<String, Object>> tickets = new ArrayList<>();
        for (Ticket ticket : servicio.consultarTickets()) {
            tickets.add(Respuestas.ticket(ticket));
        }
        return tickets;
    }

    /** ST-02 Detalle del ticket seleccionado. */
    @GetMapping("/tickets/{idTicket}")
    public ResponseEntity<Map<String, Object>> consultarDetallesTicket(@PathVariable("idTicket") UUID idTicket) {
        Ticket ticket = servicio.consultarDetallesTicket(idTicket);
        return ticket == null ? ResponseEntity.status(HttpStatus.NOT_FOUND).body(Respuestas.mensaje("No existe el ticket"))
                : ResponseEntity.ok(Respuestas.ticket(ticket));
    }

    /** ST-04 Realizar solicitud de escalado de ticket. */
    @PostMapping("/tickets/{idTicket}/escalar")
    public ResponseEntity<Map<String, Object>> escalarTicket(@PathVariable("idTicket") UUID idTicket) {
        return servicio.escalarTicket(idTicket) ? ResponseEntity.ok(Respuestas.mensaje("Ticket escalado correctamente"))
                : ResponseEntity.status(HttpStatus.CONFLICT).body(Respuestas.mensaje("El ticket no se puede escalar"));
    }

    /** ST-05 Registrar ticket como completado. */
    @PostMapping("/tickets/{idTicket}/completar")
    public ResponseEntity<Map<String, Object>> completarTicket(@PathVariable("idTicket") UUID idTicket) {
        return servicio.completarTicket(idTicket) ? ResponseEntity.ok(Respuestas.mensaje("Ticket marcado correctamente"))
                : ResponseEntity.status(HttpStatus.CONFLICT).body(Respuestas.mensaje("El ticket no se puede marcar como completado"));
    }
}
