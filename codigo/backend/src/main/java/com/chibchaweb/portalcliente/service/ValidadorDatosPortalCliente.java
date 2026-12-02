package com.chibchaweb.portalcliente.service;

import com.chibchaweb.portalcliente.dominio.RegistroDominio;

import com.chibchaweb.gestiondecliente.dominio.SolicitudCliente;
import com.chibchaweb.serviciotecnico.dominio.Ticket;
import org.springframework.stereotype.Component;

/**
 * Verifica los datos que el cliente ingresa en el portal: el registro del dominio, el reporte de un problema
 * y la solicitud de hosting y dominio. Valida objetos RegistroDominio, Ticket y SolicitudCliente.
 */
@Component
public class ValidadorDatosPortalCliente {

    /** Valida los datos del propietario y el nombre del dominio. */
    public boolean esRegistroDominioValido(RegistroDominio registroDominio) {
        return registroDominio != null
                && noVacio(registroDominio.getNombreCompleto())
                && registroDominio.getCorreo() != null && registroDominio.getCorreo().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                && registroDominio.getTelefono() != null && registroDominio.getTelefono().replaceAll("[\\s+()-]", "").matches("^\\d{7,15}$")
                && registroDominio.getNombreDominio() != null
                && registroDominio.getNombreDominio().trim().toLowerCase().matches("^([a-z0-9](-?[a-z0-9])*\\.)+[a-z]{2,}$");
    }

    /** Valida el reporte de problema de servicio antes de enviarlo. */
    public boolean esReporteProblemaValido(Ticket ticket) {
        return ticket != null && ticket.getSolicitante() != null && ticket.getSolicitante().getIdCliente() != null
                && noVacio(ticket.getDescripcion()) && ticket.getDescripcion().trim().length() >= 10;
    }

    /** Valida que los datos para una SolicitudCliente sean válidos antes de procesarlos. */
    public boolean esSolicitudClienteValido(SolicitudCliente solicitudCliente) {
        return solicitudCliente != null
                && solicitudCliente.getCliente() != null && solicitudCliente.getCliente().getIdCliente() != null
                && solicitudCliente.getPaqueteHosting() != null && solicitudCliente.getPaqueteHosting().getIdPaqueteHosting() != null
                && noVacio(solicitudCliente.getPlanDePago())
                && noVacio(solicitudCliente.getEstado());
    }

    private static boolean noVacio(String texto) {
        return texto != null && !texto.isBlank();
    }
}
