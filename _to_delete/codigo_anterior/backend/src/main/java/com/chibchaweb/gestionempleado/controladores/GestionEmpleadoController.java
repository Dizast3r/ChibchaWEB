package com.chibchaweb.gestionempleado.controladores;

import com.chibchaweb.gestionempleado.dtos.EmpleadoDTO;
import com.chibchaweb.gestionempleado.mapeo.EmpleadoConvertidor;
import com.chibchaweb.gestionempleado.servicios.GestionEmpleadoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP la consulta y la creación de empleados.
 */
@RestController
@RequestMapping("/api/gestion-empleados")
public class GestionEmpleadoController {

    /**
     * Cuerpo de la petición para crear un empleado.
     *
     * @param edad           edad en años
     * @param fechaDeIngreso fecha de ingreso (dd/MM/aaaa)
     * @param puesto         cargo
     * @param salario        salario
     */
    record NuevoEmpleado(int edad, String fechaDeIngreso, String puesto, double salario) { }

    private final GestionEmpleadoService servicio;
    private final EmpleadoConvertidor convertidor;

    /**
     * @param servicio    fachada del módulo de gestión de empleados
     * @param convertidor conversión de empleados a DTO
     */
    public GestionEmpleadoController(GestionEmpleadoService servicio, EmpleadoConvertidor convertidor) {
        this.servicio = servicio;
        this.convertidor = convertidor;
    }

    /** @return todos los empleados registrados */
    @GetMapping("/empleados")
    public List<EmpleadoDTO> consultarEmpleados() {
        return convertidor.aDTO(servicio.consultarEmpleados());
    }

    /**
     * Registra un empleado.
     *
     * @param datos datos del formulario
     * @return 201 con el empleado creado; 400 si los datos no son válidos
     */
    @PostMapping("/empleados")
    public ResponseEntity<EmpleadoDTO> crearEmpleado(@RequestBody NuevoEmpleado datos) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertidor.aDTO(servicio.crearEmpleado(datos.edad(), datos.fechaDeIngreso(), datos.puesto(), datos.salario())));
    }
}
