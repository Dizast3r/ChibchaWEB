package com.chibchaweb.gestionempleado.controllers;

import com.chibchaweb.comun.Respuestas;

import com.chibchaweb.gestionempleado.dominio.Empleado;
import com.chibchaweb.gestionempleado.service.GestionEmpleadoService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Capa de presentación del Módulo 4 – Gestión de Empleados. Solo conoce la fachada GestionEmpleadoService. */
@RestController
@RequestMapping("/api/gestion-empleados")
public class GestionEmpleadoController {

    record NuevoEmpleado(int edad, String fechaDeIngreso, String puesto, double salario) { }

    private final GestionEmpleadoService servicio;

    public GestionEmpleadoController(GestionEmpleadoService servicio) {
        this.servicio = servicio;
    }

    /** EGST-02 Consultar datos de empleados. */
    @GetMapping("/empleados")
    public List<Map<String, Object>> consultarEmpleados() {
        List<Map<String, Object>> empleados = new ArrayList<>();
        for (Empleado empleado : servicio.consultarEmpleados()) {
            empleados.add(Respuestas.empleado(empleado));
        }
        return empleados;
    }

    /** EGST-03 Crear empleados. */
    @PostMapping("/empleados")
    public ResponseEntity<Map<String, Object>> crearEmpleado(@RequestBody NuevoEmpleado datos) {
        Empleado empleado = servicio.crearEmpleado(datos.edad(), datos.fechaDeIngreso(), datos.puesto(), datos.salario());
        return ResponseEntity.status(HttpStatus.CREATED).body(Respuestas.empleado(empleado));
    }
}
