package com.chibchaweb.gestiondecliente.controladores;

import com.chibchaweb.comun.Mensaje;
import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dtos.ClienteDTO;
import com.chibchaweb.gestiondecliente.mapeo.ClienteConvertidor;
import com.chibchaweb.gestiondecliente.servicios.GestionClienteService;
import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import java.util.List;
import java.util.UUID;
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
 */
@RestController
@RequestMapping("/api/gestion-clientes")
public class GestionClienteController {

    /**
     * Cuerpo de la petición de modificación.
     *
     * @param cedula      cédula del cliente que se modifica
     * @param direccion   dirección nueva
     * @param telefono    teléfono nuevo
     * @param urlSitioWeb URL nueva
     */
    record Modificacion(String cedula, String direccion, String telefono, String urlSitioWeb) { }

    private final GestionClienteService servicio;
    private final ClienteConvertidor convertidor;

    /**
     * @param servicio    fachada del módulo de gestión de clientes
     * @param convertidor conversión de clientes a DTO
     */
    public GestionClienteController(GestionClienteService servicio, ClienteConvertidor convertidor) {
        this.servicio = servicio;
        this.convertidor = convertidor;
    }

    /** @return todos los clientes */
    @GetMapping("/clientes")
    public List<ClienteDTO> consultarClientes() {
        return convertidor.aDTO(servicio.consultarClientes());
    }

    /**
     * @param idCliente identificador del cliente
     * @return sus solicitudes de hosting (sin repetir los datos del cliente en cada una)
     */
    @GetMapping("/clientes/{idCliente}/solicitudes")
    public List<SolicitudCliente> consultarSolicitudesCliente(@PathVariable UUID idCliente) {
        return servicio.consultarSolicitudesCliente(idCliente);
    }

    /**
     * Modifica los datos de contacto de un cliente.
     *
     * @param datos cédula y datos nuevos
     * @return 200 si se modificó; 400 si los datos no son válidos o la cédula no existe
     */
    @PutMapping("/clientes")
    public ResponseEntity<Mensaje> modificarCliente(@RequestBody Modificacion datos) {
        Cliente cliente = new Cliente();
        cliente.setCedula(datos.cedula());
        cliente.setDireccion(datos.direccion());
        cliente.setTelefono(datos.telefono());
        cliente.setUrlSitioWeb(datos.urlSitioWeb());
        return servicio.modificarCliente(cliente)
                ? ResponseEntity.ok(new Mensaje("Cliente modificado correctamente"))
                : ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new Mensaje("No se pudo modificar: revisa los datos o la cédula del cliente"));
    }
}
