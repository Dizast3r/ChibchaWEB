package com.chibchaweb.gestiondecliente.servicios;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.mapeo.ClienteMapper;
import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import com.chibchaweb.portalcliente.mapeo.SolicitudClienteMapper;
import java.util.UUID;
import java.util.Vector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link GestionClienteService}: valida con {@link ValidadorDatosGestionCliente},
 * consulta y guarda clientes con {@link ClienteMapper} y consulta sus solicitudes con
 * {@link SolicitudClienteMapper}.
 */
@Service
public class GestionClienteServiceImp implements GestionClienteService {

    private final ClienteMapper clienteMapper;
    private final SolicitudClienteMapper solicitudClienteMapper;
    private final ValidadorDatosGestionCliente validador;

    /**
     * @param clienteMapper          acceso a la tabla de clientes
     * @param solicitudClienteMapper acceso a las solicitudes de los clientes
     * @param validador              reglas de validación de los datos del cliente
     */
    public GestionClienteServiceImp(ClienteMapper clienteMapper, SolicitudClienteMapper solicitudClienteMapper,
            ValidadorDatosGestionCliente validador) {
        this.clienteMapper = clienteMapper;
        this.solicitudClienteMapper = solicitudClienteMapper;
        this.validador = validador;
    }

    @Override
    public Vector<Cliente> consultarClientes() {
        return clienteMapper.buscarTodosLosClientes();
    }

    @Override
    public Vector<SolicitudCliente> consultarSolicitudesCliente(UUID idCliente) {
        if (idCliente == null) {
            throw new IllegalArgumentException("Falta el identificador del cliente");
        }
        return solicitudClienteMapper.buscarSolicitudesPorCliente(idCliente);
    }

    @Override
    @Transactional
    public boolean modificarCliente(Cliente cliente) {
        if (!validador.esDatosModClienteValido(cliente)) {
            return false;
        }
        Cliente registrado = clienteMapper.buscarClientePorCedula(cliente.getCedula());
        if (registrado == null) {
            return false;
        }
        // Solo se cambian los datos de contacto; la cédula, los nombres y la tarjeta se conservan.
        registrado.setDireccion(cliente.getDireccion().trim());
        registrado.setTelefono(cliente.getTelefono().trim());
        registrado.setUrlSitioWeb(cliente.getUrlSitioWeb().trim());
        return clienteMapper.actualizarCliente(registrado) != null;
    }
}
