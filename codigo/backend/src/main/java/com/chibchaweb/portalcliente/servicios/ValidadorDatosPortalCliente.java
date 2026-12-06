package com.chibchaweb.portalcliente.servicios;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import com.chibchaweb.serviciotecnico.dominio.Ticket;
import org.springframework.stereotype.Component;

/**
 * Reglas de validación de los datos que el cliente ingresa en su portal: su perfil, el reporte de un
 * problema y la solicitud de hosting.
 */
@Component
public class ValidadorDatosPortalCliente {

    /**
     * Revisa los datos personales, de contacto y la tarjeta del cliente que se va a crear. La validez de la
     * tarjeta misma (prefijo, dígitos, Luhn y fecha) la revisa {@code TarjetaCredito.esTarjetaValida()}.
     *
     * @param cliente cliente nuevo, con su usuario y su tarjeta
     * @return {@code true} si todos los datos son válidos
     */
    public boolean esDatosCreacionClienteValido(Cliente cliente) {
        return cliente != null
                && cliente.getUsuario() != null && cliente.getUsuario().getIdUsuario() != null
                && cliente.getCedula() != null && cliente.getCedula().matches("^\\d{5,15}$")
                && cliente.getNombres() != null && !cliente.getNombres().isBlank()
                && cliente.getApellidos() != null && !cliente.getApellidos().isBlank()
                && cliente.getDireccion() != null && !cliente.getDireccion().isBlank()
                && cliente.getTelefono() != null && cliente.getTelefono().replaceAll("[\\s+()-]", "").matches("^\\d{7,15}$")
                && cliente.getUrlSitioWeb() != null && cliente.getUrlSitioWeb().trim().matches("^(https?://)?([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(/.*)?$")
                && cliente.getTarjeta() != null;
    }

    /**
     * @param ticket ticket que se va a registrar
     * @return {@code true} si tiene cliente solicitante y una descripción de al menos 10 caracteres
     */
    public boolean esReporteProblemaValido(Ticket ticket) {
        return ticket != null && ticket.getSolicitante() != null && ticket.getSolicitante().getIdCliente() != null
                && ticket.getDescripcion() != null && !ticket.getDescripcion().isBlank() && ticket.getDescripcion().trim().length() >= 10;
    }

    /**
     * @param solicitudCliente solicitud que se va a registrar
     * @return {@code true} si tiene cliente, un paquete existente, plan de pago y estado
     */
    public boolean esSolicitudClienteValido(SolicitudCliente solicitudCliente) {
        return solicitudCliente != null
                && solicitudCliente.getCliente() != null && solicitudCliente.getCliente().getIdCliente() != null
                && solicitudCliente.getPaqueteHosting() != null && solicitudCliente.getPaqueteHosting().getIdPaqueteHosting() != null
                && solicitudCliente.getPlanDePago() != null && !solicitudCliente.getPlanDePago().isBlank()
                && solicitudCliente.getEstado() != null && !solicitudCliente.getEstado().isBlank();
    }
}
