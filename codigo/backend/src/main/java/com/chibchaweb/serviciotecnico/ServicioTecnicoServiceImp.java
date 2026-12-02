package com.chibchaweb.serviciotecnico;

import java.util.UUID;
import java.util.Vector;
import org.springframework.stereotype.Service;

/** Implementación de ServicioTecnicoService. Aplica las reglas de ValidadorServicioTecnico y coordina la persistencia de los tickets. */
@Service
public class ServicioTecnicoServiceImp implements ServicioTecnicoService {

    private final TicketMapper ticketMapper;
    private final ValidadorServicioTecnico validador;

    public ServicioTecnicoServiceImp(TicketMapper ticketMapper, ValidadorServicioTecnico validador) {
        this.ticketMapper = ticketMapper;
        this.validador = validador;
    }

    /** ST-05: marca el ticket como completado si está pendiente. */
    @Override
    public boolean completarTicket(UUID idTicket) {
        Ticket ticket = ticketMapper.buscarTicket(idTicket);
        if (!validador.esReporteValido(ticket) || !EstadoTicket.PENDIENTE.name().equals(ticket.getEstado())) {
            return false;
        }
        ticket.setEstado(EstadoTicket.COMPLETADO.name());
        return ticketMapper.actualizarTicket(ticket) != null;
    }

    /** ST-02: devuelve el detalle del ticket seleccionado (null si no existe). */
    @Override
    public Ticket consultarDetallesTicket(UUID idTicket) {
        return ticketMapper.buscarTicket(idTicket);
    }

    /** ST-02: devuelve los tickets reportados por los clientes. */
    @Override
    public Vector<Ticket> consultarTickets() {
        return ticketMapper.listarTickets();
    }

    /** ST-04: escala el ticket al siguiente nivel de prioridad (BAJA → MEDIO → ALTA). */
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
