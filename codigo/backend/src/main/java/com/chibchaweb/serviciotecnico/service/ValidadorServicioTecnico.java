package com.chibchaweb.serviciotecnico.service;

import com.chibchaweb.serviciotecnico.dominio.EstadoTicket;
import com.chibchaweb.serviciotecnico.dominio.NivelDePrioridad;
import com.chibchaweb.serviciotecnico.dominio.Ticket;

import org.springframework.stereotype.Component;

/** Verifica que un reporte de soporte cumpla las reglas de ServicioTecnico y decide si un ticket puede escalarse. Valida objetos Ticket. */
@Component
public class ValidadorServicioTecnico {

    /** Verifica que los campos obligatorios estén completos y sean correctos. */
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

    /** Indica si el ticket puede escalarse: está pendiente y su prioridad no es ya la más alta. */
    public boolean sePuedeEscalar(Ticket ticket) {
        return esReporteValido(ticket)
                && EstadoTicket.PENDIENTE.name().equals(ticket.getEstado())
                && !NivelDePrioridad.ALTA.name().equals(ticket.getPrioridad());
    }
}
