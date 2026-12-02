package com.chibchaweb.gestiondecliente.service;

import com.chibchaweb.gestiondecliente.dominio.Cliente;

import java.util.Vector;

/** Contrato de los servicios del gestor de clientes: consultar los clientes registrados y modificar los datos de un cliente. */
public interface GestionClienteService {

    /** Devuelve todos los clientes registrados. */
    Vector<Cliente> consultarClientes();

    /** Modifica los datos de un cliente; devuelve true si la modificación se realizó. */
    boolean modificarCliente(Cliente cliente);
}
