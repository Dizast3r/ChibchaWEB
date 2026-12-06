package com.chibchaweb.gestiondecliente.controladores;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.servicios.GestionClienteService;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP la consulta de clientes y de sus solicitudes, y la modificación de sus datos.
 *
 * <p>Los clientes se envían como la entidad {@link Cliente}, porque el modelo no define un DTO de
 * cliente en sus diagramas. El hash de la contraseña y el código de seguridad de la tarjeta están
 * marcados con {@code @JsonIgnore}, así que no salen del servidor.</p>
 */
@RestController
@RequestMapping("/api/gestion-clientes")
public class GestionClienteController {

    private final GestionClienteService servicio;

    /** @param servicio fachada del módulo de gestión de clientes */
    public GestionClienteController(GestionClienteService servicio) {
        this.servicio = servicio;
    }

    /** @return 200 con todos los clientes; 503 si falla la base de datos */
    @GetMapping("/clientes")
    public ResponseEntity<?> consultarClientes() {
        try {
            return ResponseEntity.ok(servicio.consultarClientes());
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * @param idCliente identificador del cliente
     * @return 200 con sus solicitudes de hosting; 503 si falla la base de datos
     */
    @GetMapping("/clientes/{idCliente}/solicitudes")
    public ResponseEntity<?> consultarSolicitudesCliente(@PathVariable("idCliente") UUID idCliente) {
        try {
            return ResponseEntity.ok(servicio.consultarSolicitudesCliente(idCliente));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * Modifica los datos de contacto de un cliente.
     *
     * @param cliente JSON con la cédula del cliente y sus datos nuevos ({@code direccion}, {@code telefono},
     *                {@code urlSitioWeb})
     * @return 200 si se modificó; 400 si los datos no son válidos o la cédula no existe; 503 si falla la base de datos
     */
    @PutMapping("/clientes")
    public ResponseEntity<Map<String, String>> modificarCliente(@RequestBody Cliente cliente) {
        try {
            return servicio.modificarCliente(cliente)
                    ? ResponseEntity.ok(Map.of("mensaje", "Cliente modificado correctamente"))
                    : ResponseEntity.badRequest().body(Map.of("mensaje", "No se pudo modificar: revisa los datos o la cédula del cliente"));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }
}
