package com.chibchaweb.gestiondecliente.service;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.mappers.ClienteMapper;

import java.util.Vector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de GestionClienteService. Coordina las clases del dominio que intervienen en la gestión
 * de clientes: la validación de sus datos (ValidadorDatosGestionCliente) y su persistencia (ClienteMapper).
 */
@Service
public class GestionClienteServiceImp implements GestionClienteService {

    private final ClienteMapper clienteMapper;
    private final ValidadorDatosGestionCliente validador;

    public GestionClienteServiceImp(ClienteMapper clienteMapper, ValidadorDatosGestionCliente validador) {
        this.clienteMapper = clienteMapper;
        this.validador = validador;
    }

    /** CGST-02: devuelve todos los clientes registrados (solo lectura). */
    @Override
    public Vector<Cliente> consultarClientes() {
        return clienteMapper.buscarTodosLosClientes();
    }

    /**
     * CGST-03: busca el cliente por su cédula y actualiza sus datos autorizados (dirección, teléfono y URL).
     * Devuelve false si los datos no son válidos o no existe un cliente con esa cédula.
     */
    @Override
    @Transactional
    public boolean modificarCliente(Cliente cliente) {
        if (!validador.esDatosClienteValido(cliente)) {
            return false;
        }
        Cliente registrado = clienteMapper.buscarClientePorCedula(cliente.getCedula());
        if (registrado == null) {
            return false;
        }
        registrado.setDireccion(cliente.getDireccion().trim());
        registrado.setTelefono(cliente.getTelefono().trim());
        registrado.setUrlSitioWeb(cliente.getUrlSitioWeb().trim());
        return clienteMapper.actualizarCliente(registrado) != null;
    }
}
