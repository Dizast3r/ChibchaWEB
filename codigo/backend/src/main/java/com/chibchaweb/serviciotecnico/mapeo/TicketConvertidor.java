package com.chibchaweb.serviciotecnico.mapeo;

import com.chibchaweb.serviciotecnico.dominio.Ticket;
import com.chibchaweb.serviciotecnico.dtos.TicketDTO;
import java.text.SimpleDateFormat;
import org.springframework.stereotype.Component;

/**
 * Convierte tickets del dominio en {@link TicketDTO}. No accede a la base de datos; eso lo hace
 * {@link TicketMapper}.
 */
@Component
public class TicketConvertidor {

    /** Formato con el que se muestra la fecha de creación. */
    static final String FORMATO_FECHA = "yyyy-MM-dd HH:mm";

    /**
     * @param ticket    ticket del dominio; puede ser {@code null}
     * @param escalable resultado de la regla de escalado, que decide el servicio que llama
     * @return el DTO, o {@code null} si el ticket es {@code null}
     */
    public TicketDTO aDTO(Ticket ticket, boolean escalable) {
        if (ticket == null) {
            return null;
        }
        TicketDTO dto = new TicketDTO();
        dto.setIdTicket(ticket.getIdTicket());
        dto.setTitulo(ticket.getTitulo());
        dto.setDescripcion(ticket.getDescripcion());
        dto.setObservaciones(ticket.getObservaciones());
        dto.setEstado(ticket.getEstado());
        dto.setPrioridad(ticket.getPrioridad());
        // SimpleDateFormat no es seguro entre hilos, por eso se crea uno en cada conversión.
        dto.setFechaCreacion(ticket.getFechaCreacion() == null ? null
                : new SimpleDateFormat(FORMATO_FECHA).format(ticket.getFechaCreacion()));
        dto.setCorreoSolicitante(ticket.getSolicitante() == null || ticket.getSolicitante().getUsuario() == null
                ? null : ticket.getSolicitante().getUsuario().getCorreo());
        dto.setEscalable(escalable);
        return dto;
    }
}
