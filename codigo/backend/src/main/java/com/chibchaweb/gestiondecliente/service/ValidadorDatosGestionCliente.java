package com.chibchaweb.gestiondecliente.service;

import com.chibchaweb.gestiondecliente.dominio.Cliente;

import org.springframework.stereotype.Component;

/** Verifica que los datos de un cliente sean válidos antes de registrarlo o modificarlo. Valida objetos Cliente. */
@Component
public class ValidadorDatosGestionCliente {

    /** Indica si los datos del cliente son válidos. */
    public boolean esDatosClienteValido(Cliente cliente) {
        return cliente != null
                && cliente.getCedula() != null && cliente.getCedula().matches("^\\d{5,15}$")
                && cliente.getDireccion() != null && !cliente.getDireccion().isBlank()
                && cliente.getTelefono() != null && cliente.getTelefono().replaceAll("[\\s+()-]", "").matches("^\\d{7,15}$")
                && cliente.getUrlSitioWeb() != null && cliente.getUrlSitioWeb().trim()
                        .matches("^(https?://)?([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(/.*)?$");
    }
}
