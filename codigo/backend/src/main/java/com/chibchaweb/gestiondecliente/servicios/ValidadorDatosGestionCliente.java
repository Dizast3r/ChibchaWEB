package com.chibchaweb.gestiondecliente.servicios;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import org.springframework.stereotype.Component;

/**
 * Reglas de validación de los datos de un cliente que el gestor de clientes quiere modificar.
 */
@Component
public class ValidadorDatosGestionCliente {

    /**
     * Comprueba la cédula, la dirección, el teléfono y la URL del sitio web.
     *
     * @param cliente cliente con los datos nuevos
     * @return {@code true} si todos los datos son válidos
     */
    public boolean esDatosModClienteValido(Cliente cliente) {
        return cliente != null
                && cliente.getCedula() != null && cliente.getCedula().matches("^\\d{5,15}$")
                && cliente.getDireccion() != null && !cliente.getDireccion().isBlank()
                && cliente.getTelefono() != null && cliente.getTelefono().replaceAll("[\\s+()-]", "").matches("^\\d{7,15}$")
                && cliente.getUrlSitioWeb() != null && cliente.getUrlSitioWeb().trim().matches("^(https?://)?([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(/.*)?$");
    }
}
