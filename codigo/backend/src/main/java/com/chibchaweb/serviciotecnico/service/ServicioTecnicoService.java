package com.chibchaweb.serviciotecnico.service;

import com.chibchaweb.serviciotecnico.dominio.Ticket;

import java.util.UUID;
import java.util.Vector;

/** Contrato de los servicios del técnico de soporte: consultar tickets, ver su detalle, escalarlos y completarlos. */
public interface ServicioTecnicoService {

    /** Marca el ticket como completado; devuelve true si se actualizó. */
    boolean completarTicket(UUID idTicket);

    /** Devuelve el detalle del ticket seleccionado. */
    Ticket consultarDetallesTicket(UUID idTicket);

    /** Devuelve los tickets reportados por los clientes. */
    Vector<Ticket> consultarTickets();

    /** Escala el ticket al siguiente nivel de prioridad; devuelve true si se escaló. */
    boolean escalarTicket(UUID idTicket);
}
