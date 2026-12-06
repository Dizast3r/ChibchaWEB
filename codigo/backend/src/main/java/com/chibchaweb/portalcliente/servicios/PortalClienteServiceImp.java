package com.chibchaweb.portalcliente.servicios;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjeta;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaDiners;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaMasterCard;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaVisa;
import com.chibchaweb.gestiondecliente.dominio.EstadoSolicitudCliente;
import com.chibchaweb.gestiondecliente.dominio.PlanDePago;
import com.chibchaweb.gestiondecliente.dominio.TarjetaCredito;
import com.chibchaweb.gestiondecliente.mapeo.ClienteMapper;
import com.chibchaweb.gestiondecliente.mapeo.TarjetaCreditoMapper;
import com.chibchaweb.portalcliente.dominio.EstadoSolicitudCobro;
import com.chibchaweb.portalcliente.dominio.PaqueteHosting;
import com.chibchaweb.portalcliente.dominio.PlanPago;
import com.chibchaweb.portalcliente.dominio.RegistroDominio;
import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import com.chibchaweb.portalcliente.dominio.SolicitudCobroDominio;
import com.chibchaweb.portalcliente.dominio.SolicitudCobroSolCliente;
import com.chibchaweb.portalcliente.dominio.VisitorRegistroDominio;
import com.chibchaweb.portalcliente.mapeo.PaqueteHostingMapper;
import com.chibchaweb.portalcliente.mapeo.SolicitudClienteMapper;
import com.chibchaweb.portalcliente.mapeo.SolicitudCobroDominioMapper;
import com.chibchaweb.portalcliente.mapeo.SolicitudCobroSolClienteMapper;
import com.chibchaweb.serviciotecnico.dominio.EstadoTicket;
import com.chibchaweb.serviciotecnico.dominio.NivelDePrioridad;
import com.chibchaweb.serviciotecnico.dominio.Ticket;
import com.chibchaweb.serviciotecnico.mapeo.TicketMapper;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;
import java.util.Vector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link PortalClienteService}. Coordina las validaciones del portal, la construcción
 * de la tarjeta, los cobros asociados a cada solicitud y el envío de los dominios aprobados.
 */
@Service
public class PortalClienteServiceImp implements PortalClienteService {

    private final ClienteMapper clienteMapper;
    private final TarjetaCreditoMapper tarjetaCreditoMapper;
    private final PaqueteHostingMapper paqueteHostingMapper;
    private final SolicitudClienteMapper solicitudClienteMapper;
    private final SolicitudCobroSolClienteMapper solicitudCobroSolClienteMapper;
    private final SolicitudCobroDominioMapper solicitudCobroDominioMapper;
    private final TicketMapper ticketMapper;
    private final ValidadorDatosPortalCliente validador;
    private final ValidacionDominioService validacionDominio;

    /**
     * @param clienteMapper                  acceso a los clientes
     * @param tarjetaCreditoMapper           acceso a las tarjetas
     * @param paqueteHostingMapper           acceso a los paquetes de hosting
     * @param solicitudClienteMapper         acceso a las solicitudes de hosting
     * @param solicitudCobroSolClienteMapper acceso a los cobros de hosting
     * @param solicitudCobroDominioMapper    acceso a los cobros de dominio
     * @param ticketMapper                   acceso a los tickets
     * @param validador                      reglas de los datos del portal
     * @param validacionDominio              decide si se aprueba una solicitud de dominio
     */
    public PortalClienteServiceImp(ClienteMapper clienteMapper, TarjetaCreditoMapper tarjetaCreditoMapper,
            PaqueteHostingMapper paqueteHostingMapper, SolicitudClienteMapper solicitudClienteMapper,
            SolicitudCobroSolClienteMapper solicitudCobroSolClienteMapper, SolicitudCobroDominioMapper solicitudCobroDominioMapper,
            TicketMapper ticketMapper, ValidadorDatosPortalCliente validador,
            ValidacionDominioService validacionDominio) {
        this.clienteMapper = clienteMapper;
        this.tarjetaCreditoMapper = tarjetaCreditoMapper;
        this.paqueteHostingMapper = paqueteHostingMapper;
        this.solicitudClienteMapper = solicitudClienteMapper;
        this.solicitudCobroSolClienteMapper = solicitudCobroSolClienteMapper;
        this.solicitudCobroDominioMapper = solicitudCobroDominioMapper;
        this.ticketMapper = ticketMapper;
        this.validador = validador;
        this.validacionDominio = validacionDominio;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Actúa como director del patrón Builder: elige el constructor de tarjetas que reconoce el número y le
     * pide la tarjeta. Después la valida con su método plantilla {@code esTarjetaValida()}.</p>
     */
    @Override
    @Transactional
    public Cliente crearCliente(String cedula, String direccion, String tarjeta, String telefono, String urlSitioWeb, UUID idUsuario,
            String nombres, String apellidos) {
        if (getDatosCliente(idUsuario) != null) {
            throw new IllegalStateException("El usuario ya tiene un perfil de cliente");
        }
        String[] datosTarjeta = tarjeta == null ? new String[0] : tarjeta.split(";");
        if (datosTarjeta.length != 3) {
            throw new IllegalArgumentException("Faltan datos de la tarjeta de crédito");
        }
        TarjetaCredito tarjetaCredito = null;
        for (CreadorTarjeta creador : new CreadorTarjeta[] {new CreadorTarjetaVisa(), new CreadorTarjetaMasterCard(), new CreadorTarjetaDiners()}) {
            if (creador.reconoce(datosTarjeta[0])) {
                tarjetaCredito = creador.crearTarjeta(datosTarjeta[0], datosTarjeta[1], datosTarjeta[2]);
                break;
            }
        }
        if (tarjetaCredito == null) {
            throw new IllegalArgumentException("La tarjeta no corresponde a Visa, MasterCard ni Diners");
        }
        if (!tarjetaCredito.esTarjetaValida()) {
            throw new IllegalArgumentException("La tarjeta de crédito no es válida");
        }
        tarjetaCredito.setIdTarjetaCredito(UUID.randomUUID());

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        Cliente cliente = new Cliente();
        cliente.setCedula(Objects.toString(cedula, "").trim());
        cliente.setNombres(Objects.toString(nombres, "").trim());
        cliente.setApellidos(Objects.toString(apellidos, "").trim());
        cliente.setDireccion(Objects.toString(direccion, "").trim());
        cliente.setTelefono(Objects.toString(telefono, "").trim());
        cliente.setUrlSitioWeb(Objects.toString(urlSitioWeb, "").trim());
        cliente.setUsuario(usuario);
        cliente.setTarjeta(tarjetaCredito);
        if (!validador.esDatosCreacionClienteValido(cliente)) {
            throw new IllegalArgumentException("Los datos del cliente no son válidos");
        }
        if (clienteMapper.buscarClientePorCedula(cliente.getCedula()) != null) {
            throw new IllegalStateException("Ya existe un cliente con esa cédula");
        }
        clienteMapper.crearCliente(cliente);
        tarjetaCreditoMapper.crearTarjeta(tarjetaCredito);
        // Se vuelve a leer para devolverlo completo, con el correo de su cuenta.
        return clienteMapper.buscarClientePorCedula(cliente.getCedula());
    }

    /**
     * {@inheritDoc}
     *
     * <p>La solicitud y su cobro se guardan en la misma transacción: si el cobro falla, la solicitud
     * tampoco queda registrada.</p>
     */
    @Override
    @Transactional
    public SolicitudCliente crearSolicitudCliente(Cliente cliente, PaqueteHosting paqueteHosting, PlanDePago planDePago) {
        PaqueteHosting paquete = paqueteHosting == null ? null : paqueteHostingMapper.buscarPaqueteHostingPorNombre(paqueteHosting.getNombre());
        SolicitudCliente solicitud = new SolicitudCliente();
        solicitud.setCliente(cliente);
        solicitud.setPaqueteHosting(paquete);
        solicitud.setPlanDePago(planDePago == null ? null : planDePago.name());
        solicitud.setEstado(EstadoSolicitudCliente.PENDIENTE.name());
        if (!validador.esSolicitudClienteValido(solicitud)) {
            throw new IllegalArgumentException("Faltan datos de la solicitud (paquete de hosting o plan de pago)");
        }
        solicitudClienteMapper.crearSolicitudCliente(solicitud);

        SolicitudCobroSolCliente cobro = new SolicitudCobroSolCliente();
        cobro.setSolicitudCliente(solicitud);
        cobro.setTipo("HOSTING");
        cobro.setEstado(EstadoSolicitudCobro.PENDIENTE.name());
        cobro.setPlanPago(PlanPago.valueOf(planDePago.name()).name());
        if (solicitudCobroSolClienteMapper.crearSolicitudCobroSolCliente(cobro) == null) {
            throw new IllegalStateException("No se pudo registrar la solicitud de cobro");
        }
        return solicitud;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException si falta el identificador del cliente
     */
    @Override
    public Vector<Ticket> buscarTicketsCliente(UUID idCliente) {
        if (idCliente == null) {
            throw new IllegalArgumentException("Falta el identificador del cliente");
        }
        return ticketMapper.buscarTicketsCliente(idCliente);
    }

    @Override
    public Cliente getDatosCliente(UUID idUsuario) {
        for (Cliente cliente : clienteMapper.buscarTodosLosClientes()) {
            if (cliente.getUsuario() != null && cliente.getUsuario().getIdUsuario().equals(idUsuario)) {
                return cliente;
            }
        }
        return null;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Como la operación solo recibe la descripción, el título del ticket se toma de su primera línea,
     * recortada a 60 caracteres.</p>
     */
    @Override
    public boolean reportarProblemaSitioWeb(UUID idCliente, String descripcion) {
        Cliente solicitante = new Cliente();
        solicitante.setIdCliente(idCliente);
        Ticket ticket = new Ticket();
        ticket.setSolicitante(solicitante);
        ticket.setDescripcion(Objects.toString(descripcion, "").trim());
        ticket.setEstado(EstadoTicket.PENDIENTE.name());
        ticket.setPrioridad(NivelDePrioridad.BAJA.name());
        ticket.setFechaCreacion(new Date());
        if (!validador.esReporteProblemaValido(ticket)) {
            throw new IllegalArgumentException("La descripción del problema debe tener al menos 10 caracteres");
        }
        String primeraLinea = ticket.getDescripcion().split("\\R", 2)[0];
        ticket.setTitulo(primeraLinea.length() > 60 ? primeraLinea.substring(0, 57) + "..." : primeraLinea);
        return ticketMapper.crearTicket(ticket) != null;
    }

    /**
     * {@inheritDoc}
     *
     * <p>La aprobación la decide {@link ValidacionDominioService}. Con la solicitud aprobada se registra el
     * cobro (pago único) y el registro se procesa con el patrón Visitor: {@link VisitorRegistroDominio} lo
     * convierte a XML y lo envía. Si el envío falla, el cobro queda rechazado.</p>
     */
    @Override
    public boolean solicitarRegistroDominio(String correo, String nombreCompleto, String nombreDominio, String telefono) {
        RegistroDominio registro = new RegistroDominio();
        registro.setCorreo(correo == null ? null : correo.trim().toLowerCase());
        registro.setNombreCompleto(Objects.toString(nombreCompleto, "").trim());
        registro.setNombreDominio(nombreDominio == null ? null : nombreDominio.trim().toLowerCase());
        registro.setTelefono(Objects.toString(telefono, "").trim());

        Cliente cliente = null;
        for (Cliente posible : clienteMapper.buscarTodosLosClientes()) {
            if (posible.getUsuario() != null && posible.getUsuario().getCorreo().equalsIgnoreCase(registro.getCorreo())) {
                cliente = posible;
            }
        }
        if (cliente == null) {
            throw new IllegalStateException("No hay un cliente registrado con el correo " + registro.getCorreo());
        }
        if (!validacionDominio.validarSolicitudRegistroDominio(registro)) {
            return false;
        }

        SolicitudCobroDominio cobro = new SolicitudCobroDominio();
        cobro.setCliente(cliente);
        cobro.setTipo("REGISTRO_DOMINIO");
        cobro.setEstado(EstadoSolicitudCobro.PENDIENTE.name());
        cobro.setPlanPago(PlanPago.UNICO.name());
        solicitudCobroDominioMapper.crearSolicitudCobroDominio(cobro);
        try {
            registro.aceptar(new VisitorRegistroDominio());
        } catch (RuntimeException e) {
            cobro.setEstado(EstadoSolicitudCobro.RECHAZADA.name());
            solicitudCobroDominioMapper.modificarSolicitudCobroDominio(cobro);
            throw e;
        }
        return true;
    }
}
