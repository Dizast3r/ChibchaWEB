package com.chibchaweb.serviciotecnico.servicios;

import com.chibchaweb.serviciotecnico.dominio.EstadoTicket;
import com.chibchaweb.serviciotecnico.dominio.NivelDePrioridad;
import com.chibchaweb.serviciotecnico.dominio.Ticket;

import org.springframework.stereotype.Component;

/**
 * Reglas de validación de los tickets que atiende el técnico: si un ticket está completo y si se puede escalar.
 */
@Component
public class ValidadorServicioTecnico {

    /**
     * @param ticket ticket a revisar; puede ser {@code null}
     * @return {@code true} si tiene solicitante, fecha, título, descripción, y un estado y una prioridad conocidos
     */
    public boolean esReporteValido(Ticket ticket) {
        if (ticket == null || ticket.getSolicitante() == null || ticket.getFechaCreacion() == null
                || ticket.getTitulo() == null || ticket.getTitulo().isBlank()
                || ticket.getDescripcion() == null || ticket.getDescripcion().isBlank()) {
            return false;
        }
        try {
            NivelDePrioridad.valueOf(ticket.getPrioridad());
            EstadoTicket.valueOf(ticket.getEstado());
            return true;
        } catch (IllegalArgumentException | NullPointerException e) {
            return false;
        }
    }

    /**
     * @param ticket ticket a revisar; puede ser {@code null}
     * @return {@code true} si es válido, está pendiente y su prioridad no es ya ALTA
     */
    public boolean sePuedeEscalar(Ticket ticket) {
        return esReporteValido(ticket)
                && EstadoTicket.PENDIENTE.name().equals(ticket.getEstado())
                && !NivelDePrioridad.ALTA.name().equals(ticket.getPrioridad());
    }
}
