package com.chibchaweb.serviciotecnico.servicios;

import com.chibchaweb.serviciotecnico.dtos.TicketDTO;
import java.util.UUID;
import java.util.Vector;

/**
 * Fachada del módulo de servicio técnico, que usa el técnico de soporte para atender los tickets.
 */
public interface ServicioTecnicoService {

    /**
     * Marca un ticket pendiente como completado.
     *
     * @param idTicket identificador del ticket
     * @return {@code true} si se completó; {@code false} si no existe o no está pendiente
     */
    boolean completarTicket(UUID idTicket);

    /**
     * @param idTicket identificador del ticket
     * @return el detalle del ticket, o {@code null} si no existe
     */
    TicketDTO consultarDetallesTicket(UUID idTicket);

    /** @return todos los tickets reportados por los clientes, del más reciente al más antiguo */
    Vector<TicketDTO> consultarTickets();

    /**
     * Sube la prioridad de un ticket al siguiente nivel (BAJA, MEDIO, ALTA).
     *
     * @param idTicket identificador del ticket
     * @return {@code true} si se escaló; {@code false} si no existe, no está pendiente o ya es ALTA
     */
    boolean escalarTicket(UUID idTicket);
}
