package com.chibchaweb.portalcliente.service;

import com.chibchaweb.portalcliente.dominio.EstadoSolicitudCobro;
import com.chibchaweb.portalcliente.dominio.PlanPago;
import com.chibchaweb.portalcliente.dominio.RegistroDominio;
import com.chibchaweb.portalcliente.dominio.SolicitudCobroDominio;
import com.chibchaweb.portalcliente.dominio.SolicitudCobroSolCliente;
import com.chibchaweb.portalcliente.dominio.VisitorRegistroDominio;
import com.chibchaweb.portalcliente.mappers.SolicitudCobroDominioMapper;
import com.chibchaweb.portalcliente.mappers.SolicitudCobroSolClienteMapper;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.mappers.ClienteMapper;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjeta;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaDiners;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaMasterCard;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaVisa;
import com.chibchaweb.gestiondecliente.dominio.EstadoSolicitudCliente;
import com.chibchaweb.gestiondecliente.dominio.PaqueteHosting;
import com.chibchaweb.gestiondecliente.mappers.PaqueteHostingMapper;
import com.chibchaweb.gestiondecliente.dominio.PlanDePago;
import com.chibchaweb.gestiondecliente.dominio.SolicitudCliente;
import com.chibchaweb.gestiondecliente.mappers.SolicitudClienteMapper;
import com.chibchaweb.gestiondecliente.dominio.TarjetaCredito;
import com.chibchaweb.gestiondecliente.mappers.TarjetaCreditoMapper;
import com.chibchaweb.gestiondecliente.service.ValidadorDatosGestionCliente;
import com.chibchaweb.serviciotecnico.dominio.EstadoTicket;
import com.chibchaweb.serviciotecnico.dominio.NivelDePrioridad;
import com.chibchaweb.serviciotecnico.dominio.Ticket;
import com.chibchaweb.serviciotecnico.mappers.TicketMapper;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de PortalClienteService. Coordina las validaciones del portal, los cobros asociados y la
 * persistencia de las solicitudes.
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
    private final ValidadorDatosGestionCliente validadorCliente;

    public PortalClienteServiceImp(ClienteMapper clienteMapper, TarjetaCreditoMapper tarjetaCreditoMapper,
            PaqueteHostingMapper paqueteHostingMapper, SolicitudClienteMapper solicitudClienteMapper,
            SolicitudCobroSolClienteMapper solicitudCobroSolClienteMapper, SolicitudCobroDominioMapper solicitudCobroDominioMapper,
            TicketMapper ticketMapper, ValidadorDatosPortalCliente validador, ValidadorDatosGestionCliente validadorCliente) {
        this.clienteMapper = clienteMapper;
        this.tarjetaCreditoMapper = tarjetaCreditoMapper;
        this.paqueteHostingMapper = paqueteHostingMapper;
        this.solicitudClienteMapper = solicitudClienteMapper;
        this.solicitudCobroSolClienteMapper = solicitudCobroSolClienteMapper;
        this.solicitudCobroDominioMapper = solicitudCobroDominioMapper;
        this.ticketMapper = ticketMapper;
        this.validador = validador;
        this.validadorCliente = validadorCliente;
    }

    /**
     * CLT-02 (datos personales y método de pago): crea la tarjeta con el creador de su franquicia
     * (Factory Method), la valida con su método plantilla (Template Method) y registra el cliente.
     */
    @Override
    @Transactional
    public Cliente crearCliente(String cedula, String direccion, String tarjeta, String telefono, String urlSitioWeb, UUID idUsuario) {
        if (getDatosCliente(idUsuario) != null) {
            throw new IllegalStateException("El usuario ya tiene un perfil de cliente");
        }
        String[] datosTarjeta = tarjeta == null ? new String[0] : tarjeta.split(";");
        if (datosTarjeta.length != 3) {
            throw new IllegalArgumentException("Faltan datos de la tarjeta de crédito");
        }
        CreadorTarjeta creador = null;
        for (CreadorTarjeta posible : new CreadorTarjeta[] {new CreadorTarjetaVisa(), new CreadorTarjetaMasterCard(), new CreadorTarjetaDiners()}) {
            if (posible.reconoce(datosTarjeta[0])) {
                creador = posible;
                break;
            }
        }
        if (creador == null) {
            throw new IllegalArgumentException("La tarjeta no corresponde a Visa, MasterCard ni Diners");
        }
        TarjetaCredito tarjetaCredito = creador.crearTarjeta(datosTarjeta[0], datosTarjeta[1], datosTarjeta[2]);
        if (!tarjetaCredito.esTarjetaValida()) {
            throw new IllegalArgumentException("La tarjeta de crédito no es válida");
        }
        tarjetaCredito.setIdTarjetaCredito(UUID.randomUUID());

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        Cliente cliente = new Cliente();
        cliente.setCedula(cedula == null ? null : cedula.trim());
        cliente.setDireccion(direccion == null ? null : direccion.trim());
        cliente.setTelefono(telefono == null ? null : telefono.trim());
        cliente.setUrlSitioWeb(urlSitioWeb == null ? null : urlSitioWeb.trim());
        cliente.setUsuario(usuario);
        cliente.setTarjeta(tarjetaCredito);
        if (!validadorCliente.esDatosClienteValido(cliente)) {
            throw new IllegalArgumentException("Los datos del cliente no son válidos");
        }
        if (clienteMapper.buscarClientePorCedula(cliente.getCedula()) != null) {
            throw new IllegalStateException("Ya existe un cliente con esa cédula");
        }
        clienteMapper.crearCliente(cliente);
        tarjetaCreditoMapper.crearTarjeta(tarjetaCredito);
        return cliente;
    }

    /**
     * CLT-02 y CLT-07: registra la solicitud de cliente (estado PENDIENTE) y crea su solicitud de cobro
     * (estado PENDIENTE). Si el cobro no se puede registrar, la transacción se deshace y la solicitud de
     * cliente se elimina.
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

    /** Devuelve los datos del cliente asociado al usuario. */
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
     * CLT-08: registra el ticket con estado PENDIENTE y prioridad BAJA. Como la operación solo recibe la
     * descripción, el título del ticket se toma del inicio de la descripción.
     */
    @Override
    public boolean reportarProblemaSitioWeb(UUID idCliente, String descripcion) {
        Cliente solicitante = new Cliente();
        solicitante.setIdCliente(idCliente);
        Ticket ticket = new Ticket();
        ticket.setSolicitante(solicitante);
        ticket.setDescripcion(descripcion == null ? null : descripcion.trim());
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
     * CLT-03, CLT-05 y CLT-09: valida los datos, envía la solicitud al verificador externo (estado pendiente),
     * espera la respuesta (10 segundos, dentro del límite de 15 s de RNF-1) y escoge de manera aleatoria si
     * fue aprobada o rechazada. Si se aprueba, registra la solicitud de cobro por servicio de dominio y el
     * visitante convierte el registro a XML y lo envía a los registradores.
     */
    @Override
    public boolean solicitarRegistroDominio(String correo, String nombreCompleto, String nombreDominio, String telefono) {
        RegistroDominio registro = new RegistroDominio();
        registro.setCorreo(correo == null ? null : correo.trim().toLowerCase());
        registro.setNombreCompleto(nombreCompleto == null ? null : nombreCompleto.trim());
        registro.setNombreDominio(nombreDominio == null ? null : nombreDominio.trim().toLowerCase());
        registro.setTelefono(telefono == null ? null : telefono.trim());
        if (!validador.esRegistroDominioValido(registro)) {
            throw new IllegalArgumentException("Los datos del propietario o el nombre del dominio no son válidos");
        }
        Cliente cliente = null;
        for (Cliente posible : clienteMapper.buscarTodosLosClientes()) {
            if (posible.getUsuario() != null && registro.getCorreo().equalsIgnoreCase(posible.getUsuario().getCorreo())) {
                cliente = posible;
                break;
            }
        }
        if (cliente == null) {
            throw new IllegalStateException("No hay un cliente registrado con el correo " + registro.getCorreo());
        }

        try {
            Thread.sleep(Long.getLong("chibchaweb.validacion.espera.ms", 10_000L));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la validación del dominio", e);
        }
        boolean aprobada = ThreadLocalRandom.current().nextBoolean();
        if (!aprobada) {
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
