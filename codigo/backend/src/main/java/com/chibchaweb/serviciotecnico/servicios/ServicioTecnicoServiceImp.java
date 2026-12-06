package com.chibchaweb.serviciotecnico.servicios;

import com.chibchaweb.serviciotecnico.dominio.EstadoTicket;
import com.chibchaweb.serviciotecnico.dominio.NivelDePrioridad;
import com.chibchaweb.serviciotecnico.dominio.Ticket;
import com.chibchaweb.serviciotecnico.dtos.TicketDTO;
import com.chibchaweb.serviciotecnico.mapeo.TicketMapper;
import java.text.SimpleDateFormat;
import java.util.UUID;
import java.util.Vector;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link ServicioTecnicoService}: aplica las reglas de {@link ValidadorServicioTecnico},
 * guarda los cambios con {@link TicketMapper} y entrega los tickets como {@link TicketDTO}.
 *
 * <p>La copia del ticket al DTO la hace {@link BeanUtils#copyProperties} de Spring, que copia los
 * atributos con el mismo nombre y tipo (identificador, título, descripción, observaciones, estado y
 * prioridad). Los tres atributos que cambian de forma se asignan aparte: la fecha se convierte a texto
 * {@code yyyy-MM-dd HH:mm}, el solicitante se reduce a su correo y {@code escalable} sale de
 * {@link ValidadorServicioTecnico#sePuedeEscalar(Ticket)}.</p>
 */
@Service
public class ServicioTecnicoServiceImp implements ServicioTecnicoService {

    private final TicketMapper ticketMapper;
    private final ValidadorServicioTecnico validador;

    /**
     * @param ticketMapper acceso a la tabla de tickets
     * @param validador    reglas para completar y escalar tickets
     */
    public ServicioTecnicoServiceImp(TicketMapper ticketMapper, ValidadorServicioTecnico validador) {
        this.ticketMapper = ticketMapper;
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
        for (TicketDTO ticketDTO : consultarTickets()) {
            if (ticketDTO.getIdTicket().equals(idTicket)) {
                return ticketDTO;
            }
        }
        return null;
    }

    @Override
    public Vector<TicketDTO> consultarTickets() {
        Vector<TicketDTO> tickets = new Vector<>();
        for (Ticket ticket : ticketMapper.listarTickets()) {
            TicketDTO ticketDTO = new TicketDTO();
            BeanUtils.copyProperties(ticket, ticketDTO);
            // SimpleDateFormat no es seguro entre hilos, por eso se crea uno en cada conversión.
            ticketDTO.setFechaCreacion(ticket.getFechaCreacion() == null ? null
                    : new SimpleDateFormat("yyyy-MM-dd HH:mm").format(ticket.getFechaCreacion()));
            ticketDTO.setCorreoSolicitante(ticket.getSolicitante() == null || ticket.getSolicitante().getUsuario() == null
                    ? null : ticket.getSolicitante().getUsuario().getCorreo());
            ticketDTO.setEscalable(validador.sePuedeEscalar(ticket));
            tickets.add(ticketDTO);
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
