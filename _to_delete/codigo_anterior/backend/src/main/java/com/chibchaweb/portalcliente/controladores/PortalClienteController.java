package com.chibchaweb.portalcliente.controladores;

import com.chibchaweb.comun.Mensaje;
import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.PlanDePago;
import com.chibchaweb.gestiondecliente.dtos.ClienteDTO;
import com.chibchaweb.gestiondecliente.mapeo.ClienteConvertidor;
import com.chibchaweb.portalcliente.dominio.PaqueteHosting;
import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import com.chibchaweb.portalcliente.servicios.PortalClienteService;
import com.chibchaweb.serviciotecnico.dtos.TicketDTO;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP las operaciones del portal del cliente.
 */
@RestController
@RequestMapping("/api/portal-cliente")
public class PortalClienteController {

    /**
     * Datos de la tarjeta en la petición de creación del cliente.
     *
     * @param numeroTarjeta   número de la tarjeta
     * @param fechaExpiracion fecha en formato MM/AA
     * @param codigoSeguridad código de seguridad
     */
    record DatosTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) { }

    /**
     * Cuerpo de la petición de creación del cliente.
     *
     * @param cedula      cédula
     * @param nombres     nombres
     * @param apellidos   apellidos
     * @param direccion   dirección
     * @param tarjeta     datos de la tarjeta
     * @param telefono    teléfono
     * @param urlSitioWeb URL del sitio web
     * @param idUsuario   usuario dueño del perfil
     */
    record NuevoCliente(String cedula, String nombres, String apellidos, String direccion, DatosTarjeta tarjeta, String telefono,
            String urlSitioWeb, UUID idUsuario) { }

    /**
     * Cuerpo de la petición de una solicitud de hosting.
     *
     * @param idCliente      cliente que solicita
     * @param paqueteHosting nombre del paquete
     * @param planDePago     plan de pago
     */
    record NuevaSolicitud(UUID idCliente, String paqueteHosting, PlanDePago planDePago) { }

    /**
     * Cuerpo del reporte de un problema.
     *
     * @param idCliente   cliente que reporta
     * @param descripcion descripción del problema
     */
    record Reporte(UUID idCliente, String descripcion) { }

    /**
     * Cuerpo de la solicitud de registro de dominio.
     *
     * @param correo         correo del propietario
     * @param nombreCompleto nombre completo del propietario
     * @param nombreDominio  dominio solicitado
     * @param telefono       teléfono del propietario
     */
    record SolicitudDominio(String correo, String nombreCompleto, String nombreDominio, String telefono) { }

    /**
     * Respuesta de la solicitud de registro de dominio.
     *
     * @param aprobada si la solicitud se aprobó
     * @param mensaje  texto para mostrar al cliente
     */
    record ResultadoDominio(boolean aprobada, String mensaje) { }

    private final PortalClienteService servicio;
    private final ClienteConvertidor convertidor;

    /**
     * @param servicio    fachada del portal del cliente
     * @param convertidor conversión de clientes a DTO
     */
    public PortalClienteController(PortalClienteService servicio, ClienteConvertidor convertidor) {
        this.servicio = servicio;
        this.convertidor = convertidor;
    }

    /**
     * @param idUsuario usuario con sesión iniciada
     * @return 200 con su perfil de cliente, o 204 si aún no lo ha creado
     */
    @GetMapping("/cliente")
    public ResponseEntity<ClienteDTO> getDatosCliente(@RequestParam("idUsuario") UUID idUsuario) {
        Cliente cliente = servicio.getDatosCliente(idUsuario);
        return cliente == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(convertidor.aDTO(cliente));
    }

    /**
     * @param datos datos del perfil y de la tarjeta
     * @return 201 con el cliente creado
     */
    @PostMapping("/cliente")
    public ResponseEntity<ClienteDTO> crearCliente(@RequestBody NuevoCliente datos) {
        DatosTarjeta t = datos.tarjeta();
        String tarjeta = t == null ? null : t.numeroTarjeta() + ";" + t.fechaExpiracion() + ";" + t.codigoSeguridad();
        Cliente cliente = servicio.crearCliente(datos.cedula(), datos.direccion(), tarjeta, datos.telefono(), datos.urlSitioWeb(),
                datos.idUsuario(), datos.nombres(), datos.apellidos());
        return ResponseEntity.status(HttpStatus.CREATED).body(convertidor.aDTO(cliente));
    }

    /**
     * @param datos cliente, paquete y plan de pago
     * @return 201 con la solicitud registrada
     */
    @PostMapping("/solicitudes")
    public ResponseEntity<SolicitudCliente> crearSolicitudCliente(@RequestBody NuevaSolicitud datos) {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(datos.idCliente());
        PaqueteHosting paquete = new PaqueteHosting();
        paquete.setNombre(datos.paqueteHosting());
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearSolicitudCliente(cliente, paquete, datos.planDePago()));
    }

    /**
     * @param idCliente cliente con sesión iniciada
     * @return los tickets que ha reportado
     */
    @GetMapping("/tickets")
    public List<TicketDTO> consultarTicketsCliente(@RequestParam("idCliente") UUID idCliente) {
        return servicio.consultarTicketsCliente(idCliente);
    }

    /**
     * @param datos cliente y descripción del problema
     * @return 201 si se creó el ticket, o 503 si no se pudo guardar
     */
    @PostMapping("/reportes")
    public ResponseEntity<Mensaje> reportarProblemaSitioWeb(@RequestBody Reporte datos) {
        return servicio.reportarProblemaSitioWeb(datos.idCliente(), datos.descripcion())
                ? ResponseEntity.status(HttpStatus.CREATED).body(new Mensaje("Ticket enviado correctamente"))
                : ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Mensaje("No se pudo registrar el ticket"));
    }

    /**
     * Solicita el registro de un dominio. Tarda lo que tarde el verificador (unos 10 segundos).
     *
     * @param datos datos del propietario y del dominio
     * @return 200 con el resultado: aprobada o rechazada
     */
    @PostMapping("/registro-dominio")
    public ResultadoDominio solicitarRegistroDominio(@RequestBody SolicitudDominio datos) {
        boolean aprobada = servicio.solicitarRegistroDominio(datos.correo(), datos.nombreCompleto(), datos.nombreDominio(), datos.telefono());
        return new ResultadoDominio(aprobada, aprobada ? "Solicitud de dominio procesada correctamente"
                : "Tu validación de dominio ha sido rechazada, por favor revisa tus datos o actualízalos");
    }
}
