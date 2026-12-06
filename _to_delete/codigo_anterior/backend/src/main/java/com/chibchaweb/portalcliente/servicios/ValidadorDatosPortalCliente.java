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

    /** Cédula colombiana: solo dígitos, entre 5 y 15. */
    static final String PATRON_CEDULA = "^\\d{5,15}$";
    /** Teléfono de 7 a 15 dígitos, después de quitar espacios, paréntesis, guiones y el signo +. */
    static final String PATRON_TELEFONO = "^\\d{7,15}$";
    /** Dirección web con o sin http(s), con al menos un dominio y una extensión. */
    static final String PATRON_URL = "^(https?://)?([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(/.*)?$";
    /** Longitud mínima de la descripción de un problema. */
    static final int MINIMO_DESCRIPCION = 10;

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
                && cliente.getCedula() != null && cliente.getCedula().matches(PATRON_CEDULA)
                && noVacio(cliente.getNombres()) && noVacio(cliente.getApellidos())
                && noVacio(cliente.getDireccion())
                && cliente.getTelefono() != null && cliente.getTelefono().replaceAll("[\\s+()-]", "").matches(PATRON_TELEFONO)
                && cliente.getUrlSitioWeb() != null && cliente.getUrlSitioWeb().trim().matches(PATRON_URL)
                && cliente.getTarjeta() != null;
    }

    /**
     * @param ticket ticket que se va a registrar
     * @return {@code true} si tiene cliente solicitante y una descripción de al menos 10 caracteres
     */
    public boolean esReporteProblemaValido(Ticket ticket) {
        return ticket != null && ticket.getSolicitante() != null && ticket.getSolicitante().getIdCliente() != null
                && noVacio(ticket.getDescripcion()) && ticket.getDescripcion().trim().length() >= MINIMO_DESCRIPCION;
    }

    /**
     * @param solicitudCliente solicitud que se va a registrar
     * @return {@code true} si tiene cliente, un paquete existente, plan de pago y estado
     */
    public boolean esSolicitudClienteValido(SolicitudCliente solicitudCliente) {
        return solicitudCliente != null
                && solicitudCliente.getCliente() != null && solicitudCliente.getCliente().getIdCliente() != null
                && solicitudCliente.getPaqueteHosting() != null && solicitudCliente.getPaqueteHosting().getIdPaqueteHosting() != null
                && noVacio(solicitudCliente.getPlanDePago())
                && noVacio(solicitudCliente.getEstado());
    }

    /** @return {@code true} si el texto no es nulo ni está en blanco */
    private static boolean noVacio(String texto) {
        return texto != null && !texto.isBlank();
    }
}
