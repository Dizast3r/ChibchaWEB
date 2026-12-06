package com.chibchaweb.gestionempleado.controladores;

import com.chibchaweb.gestionempleado.dominio.Empleado;
import com.chibchaweb.gestionempleado.dtos.EmpleadoDTO;
import com.chibchaweb.gestionempleado.servicios.GestionEmpleadoService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP la consulta y la creación de empleados.
 *
 * <p>{@link GestionEmpleadoService} devuelve entidades {@link Empleado}; antes de responder se copian a
 * {@link EmpleadoDTO} con {@link BeanUtils#copyProperties} de Spring, que copia los atributos con el mismo
 * nombre. El correo se toma del usuario del empleado, que en la entidad es un objeto.</p>
 */
@RestController
@RequestMapping("/api/gestion-empleados")
public class GestionEmpleadoController {

    private final GestionEmpleadoService servicio;

    /** @param servicio fachada del módulo de gestión de empleados */
    public GestionEmpleadoController(GestionEmpleadoService servicio) {
        this.servicio = servicio;
    }

    /** @return 200 con todos los empleados; 503 si falla la base de datos */
    @GetMapping("/empleados")
    public ResponseEntity<?> consultarEmpleados() {
        try {
            List<EmpleadoDTO> empleados = new ArrayList<>();
            for (Empleado empleado : servicio.consultarEmpleados()) {
                EmpleadoDTO empleadoDTO = new EmpleadoDTO();
                BeanUtils.copyProperties(empleado, empleadoDTO);
                empleadoDTO.setCorreo(empleado.getUsuario() == null ? null : empleado.getUsuario().getCorreo());
                empleados.add(empleadoDTO);
            }
            return ResponseEntity.ok(empleados);
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }

    /**
     * Registra un empleado.
     *
     * @param datos JSON con {@code edad}, {@code fechaDeIngreso} (dd/MM/aaaa), {@code puesto} y {@code salario}
     * @return 201 con el empleado creado; 400 si los datos no son válidos; 503 si falla la base de datos
     */
    @PostMapping("/empleados")
    public ResponseEntity<?> crearEmpleado(@RequestBody Map<String, Object> datos) {
        try {
            Empleado empleado = servicio.crearEmpleado(
                    datos.get("edad") == null ? 0 : ((Number) datos.get("edad")).intValue(),
                    (String) datos.get("fechaDeIngreso"),
                    (String) datos.get("puesto"),
                    datos.get("salario") == null ? 0 : ((Number) datos.get("salario")).doubleValue());
            EmpleadoDTO empleadoDTO = new EmpleadoDTO();
            BeanUtils.copyProperties(empleado, empleadoDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(empleadoDTO);
        } catch (IllegalArgumentException | ClassCastException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Los datos del empleado no son válidos"));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }
}
