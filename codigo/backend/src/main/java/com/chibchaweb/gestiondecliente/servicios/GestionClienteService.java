package com.chibchaweb.gestiondecliente.servicios;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import java.util.UUID;
import java.util.Vector;

/**
 * Fachada del módulo de gestión de clientes, que usa el gestor de clientes.
 */
public interface GestionClienteService {

    /** @return todos los clientes registrados */
    Vector<Cliente> consultarClientes();

    /**
     * @param idCliente identificador del cliente
     * @return las solicitudes de hosting que ha hecho ese cliente; vacía si no tiene
     */
    Vector<SolicitudCliente> consultarSolicitudesCliente(UUID idCliente);

    /**
     * Actualiza los datos de contacto de un cliente, que se identifica por su cédula.
     *
     * @param cliente cédula del cliente y los datos nuevos (dirección, teléfono y URL)
     * @return {@code true} si se modificó; {@code false} si los datos no son válidos o la cédula no existe
     */
    boolean modificarCliente(Cliente cliente);
}
