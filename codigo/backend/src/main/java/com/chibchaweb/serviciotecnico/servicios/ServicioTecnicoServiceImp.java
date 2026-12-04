package com.chibchaweb.serviciotecnico.servicios;

import com.chibchaweb.serviciotecnico.dominio.EstadoTicket;
import com.chibchaweb.serviciotecnico.dominio.NivelDePrioridad;
import com.chibchaweb.serviciotecnico.dominio.Ticket;
import com.chibchaweb.serviciotecnico.dtos.TicketDTO;
import com.chibchaweb.serviciotecnico.mapeo.TicketConvertidor;
import com.chibchaweb.serviciotecnico.mapeo.TicketMapper;
import java.util.UUID;
import java.util.Vector;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link ServicioTecnicoService}: aplica las reglas de {@link ValidadorServicioTecnico},
 * guarda los cambios con {@link TicketMapper} y entrega los tickets como {@link TicketDTO}.
 */
@Service
public class ServicioTecnicoServiceImp implements ServicioTecnicoService {

    private final TicketMapper ticketMapper;
    private final TicketConvertidor convertidor;
    private final ValidadorServicioTecnico validador;

    /**
     * @param ticketMapper acceso a la tabla de tickets
     * @param convertidor  conversión de tickets a DTO
     * @param validador    reglas para completar y escalar tickets
     */
    public ServicioTecnicoServiceImp(TicketMapper ticketMapper, TicketConvertidor convertidor, ValidadorServicioTecnico validador) {
        this.ticketMapper = ticketMapper;
        this.convertidor = convertidor;
        this.validador = validador;
    }

    @Override
    public boolean completarTicket(UUID idTicket) {
        Ticket ticket = ticketMapper.buscarTicket(idTicket);
        if (!validador.esReporteValido(ticket) || !EstadoTicket.PENDIENTE.name().equals(ticket.getEstado())) {
            return false;
        }
        ticket.setEstado(EstadoTicket.COMPLETADO.name());
        return ticketMapper.actualizarTicket(ticket) != null;
    }

    @Override
    public TicketDTO consultarDetallesTicket(UUID idTicket) {
        Ticket ticket = ticketMapper.buscarTicket(idTicket);
        return ticket == null ? null : convertidor.aDTO(ticket, validador.sePuedeEscalar(ticket));
    }

    @Override
    public Vector<TicketDTO> consultarTickets() {
        Vector<TicketDTO> tickets = new Vector<>();
        for (Ticket ticket : ticketMapper.listarTickets()) {
            tickets.add(convertidor.aDTO(ticket, validador.sePuedeEscalar(ticket)));
        }
        return tickets;
    }

    @Override
    public boolean escalarTicket(UUID idTicket) {
        Ticket ticket = ticketMapper.buscarTicket(idTicket);
        if (!validador.sePuedeEscalar(ticket)) {
            return false;
        }
        NivelDePrioridad actual = NivelDePrioridad.valueOf(ticket.getPrioridad());
        ticket.setPrioridad(NivelDePrioridad.values()[actual.ordinal() + 1].name());
        return ticketMapper.actualizarTicket(ticket) != null;
    }
}
