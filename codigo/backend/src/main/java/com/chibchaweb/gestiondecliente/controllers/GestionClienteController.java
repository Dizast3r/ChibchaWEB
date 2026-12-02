package com.chibchaweb.gestiondecliente.controllers;

import com.chibchaweb.comun.Respuestas;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.service.GestionClienteService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Capa de presentación del Módulo 3 – Gestión de Clientes. Solo conoce la fachada GestionClienteService. */
@RestController
@RequestMapping("/api/gestion-clientes")
public class GestionClienteController {

    record Modificacion(String cedula, String direccion, String telefono, String urlSitioWeb) { }

    private final GestionClienteService servicio;

    public GestionClienteController(GestionClienteService servicio) {
        this.servicio = servicio;
    }

    /** CGST-02 Consultar datos de clientes. */
    @GetMapping("/clientes")
    public List<Map<String, Object>> consultarClientes() {
        List<Map<String, Object>> clientes = new ArrayList<>();
        for (Cliente cliente : servicio.consultarClientes()) {
            clientes.add(Respuestas.cliente(cliente));
        }
        return clientes;
    }

    /** CGST-03 Procesar solicitudes de modificación de perfil de cliente. */
    @PutMapping("/clientes")
    public ResponseEntity<Map<String, Object>> modificarCliente(@RequestBody Modificacion datos) {
        Cliente cliente = new Cliente();
        cliente.setCedula(datos.cedula());
        cliente.setDireccion(datos.direccion());
        cliente.setTelefono(datos.telefono());
        cliente.setUrlSitioWeb(datos.urlSitioWeb());
        boolean modificado = servicio.modificarCliente(cliente);
        return modificado ? ResponseEntity.ok(Respuestas.mensaje("Cliente modificado correctamente"))
                : ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Respuestas.mensaje("No se pudo modificar: revisa los datos o la cédula del cliente"));
    }
}
