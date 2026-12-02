package com.chibchaweb.portalcliente.controllers;

import com.chibchaweb.comun.Respuestas;

import com.chibchaweb.serviciotecnico.dominio.Ticket;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.PaqueteHosting;
import com.chibchaweb.gestiondecliente.dominio.PlanDePago;
import com.chibchaweb.gestiondecliente.dominio.SolicitudCliente;
import com.chibchaweb.portalcliente.service.PortalClienteService;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Capa de presentación del Módulo 2 – Portal de Cliente. Solo conoce la fachada PortalClienteService. */
@RestController
@RequestMapping("/api/portal-cliente")
public class PortalClienteController {

    record DatosTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) { }

    record NuevoCliente(String cedula, String direccion, DatosTarjeta tarjeta, String telefono, String urlSitioWeb, UUID idUsuario) { }

    record NuevaSolicitud(UUID idCliente, String paqueteHosting, PlanDePago planDePago) { }

    record Reporte(UUID idCliente, String descripcion) { }

    record SolicitudDominio(String correo, String nombreCompleto, String nombreDominio, String telefono) { }

    private final PortalClienteService servicio;

    public PortalClienteController(PortalClienteService servicio) {
        this.servicio = servicio;
    }

    /** Datos del cliente asociado al usuario (204 si aún no tiene perfil de cliente). */
    @GetMapping("/cliente")
    public ResponseEntity<Map<String, Object>> getDatosCliente(@RequestParam("idUsuario") UUID idUsuario) {
        Cliente cliente = servicio.getDatosCliente(idUsuario);
        return cliente == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(Respuestas.cliente(cliente));
    }

    /** CLT-02: registra el perfil del cliente con su tarjeta de crédito. */
    @PostMapping("/cliente")
    public ResponseEntity<Map<String, Object>> crearCliente(@RequestBody NuevoCliente datos) {
        DatosTarjeta t = datos.tarjeta();
        String tarjeta = t == null ? null : t.numeroTarjeta() + ";" + t.fechaExpiracion() + ";" + t.codigoSeguridad();
        Cliente cliente = servicio.crearCliente(datos.cedula(), datos.direccion(), tarjeta, datos.telefono(), datos.urlSitioWeb(), datos.idUsuario());
        return ResponseEntity.status(HttpStatus.CREATED).body(Respuestas.cliente(cliente));
    }

    /** CLT-02 y CLT-07: registra la solicitud de hosting y su solicitud de cobro. */
    @PostMapping("/solicitudes")
    public ResponseEntity<Map<String, Object>> crearSolicitudCliente(@RequestBody NuevaSolicitud datos) {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(datos.idCliente());
        PaqueteHosting paquete = new PaqueteHosting();
        paquete.setNombre(datos.paqueteHosting());
        SolicitudCliente solicitud = servicio.crearSolicitudCliente(cliente, paquete, datos.planDePago());
        return ResponseEntity.status(HttpStatus.CREATED).body(Respuestas.solicitud(solicitud));
    }

    /** CLT-08: reportar problemas del sitio web. */
    @PostMapping("/reportes")
    public ResponseEntity<Map<String, Object>> reportarProblemaSitioWeb(@RequestBody Reporte datos) {
        boolean registrado = servicio.reportarProblemaSitioWeb(datos.idCliente(), datos.descripcion());
        return registrado ? ResponseEntity.status(HttpStatus.CREATED).body(Respuestas.mensaje("Ticket enviado correctamente"))
                : ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Respuestas.mensaje("No se pudo registrar el ticket"));
    }

    /** CLT-03, CLT-05 y CLT-09: solicitud de registro de dominio. Responde en unos 10 segundos (RNF-1). */
    @PostMapping("/registro-dominio")
    public ResponseEntity<Map<String, Object>> solicitarRegistroDominio(@RequestBody SolicitudDominio datos) {
        boolean aprobada = servicio.solicitarRegistroDominio(datos.correo(), datos.nombreCompleto(), datos.nombreDominio(), datos.telefono());
        Map<String, Object> cuerpo = Respuestas.mensaje(aprobada ? "Solicitud de dominio procesada correctamente"
                : "Tu validación de dominio ha sido rechazada, por favor revisa tus datos o actualízalos");
        cuerpo.put("aprobada", aprobada);
        return ResponseEntity.ok(cuerpo);
    }
}
