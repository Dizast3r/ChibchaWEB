package com.chibchaweb.gestiondecliente.servicios;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import org.springframework.stereotype.Component;

/**
 * Reglas de validación de los datos de un cliente que el gestor de clientes quiere modificar.
 */
@Component
public class ValidadorDatosGestionCliente {

    /** Cédula colombiana: solo dígitos, entre 5 y 15. */
    static final String PATRON_CEDULA = "^\\d{5,15}$";
    /** Teléfono de 7 a 15 dígitos, después de quitar espacios, paréntesis, guiones y el signo +. */
    static final String PATRON_TELEFONO = "^\\d{7,15}$";
    /** Dirección web con o sin http(s), con al menos un dominio y una extensión. */
    static final String PATRON_URL = "^(https?://)?([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(/.*)?$";

    /**
     * Comprueba la cédula, la dirección, el teléfono y la URL del sitio web.
     *
     * @param cliente cliente con los datos nuevos
     * @return {@code true} si todos los datos son válidos
     */
    public boolean esDatosModClienteValido(Cliente cliente) {
        return cliente != null
                && cliente.getCedula() != null && cliente.getCedula().matches(PATRON_CEDULA)
                && cliente.getDireccion() != null && !cliente.getDireccion().isBlank()
                && cliente.getTelefono() != null && cliente.getTelefono().replaceAll("[\\s+()-]", "").matches(PATRON_TELEFONO)
                && cliente.getUrlSitioWeb() != null && cliente.getUrlSitioWeb().trim().matches(PATRON_URL);
    }
}
