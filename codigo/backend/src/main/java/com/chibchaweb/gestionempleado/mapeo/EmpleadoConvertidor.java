package com.chibchaweb.gestionempleado.mapeo;

import com.chibchaweb.gestionempleado.dominio.Empleado;
import com.chibchaweb.gestionempleado.dtos.EmpleadoDTO;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Convierte la entidad {@link Empleado} en {@link EmpleadoDTO} para enviarla a la interfaz.
 *
 * <p>No accede a la base de datos; esa tarea es de {@link EmpleadoMapper}.</p>
 */
@Component
public class EmpleadoConvertidor {

    /**
     * @param empleado empleado del dominio
     * @return el DTO con los mismos datos y el correo de su cuenta
     */
    public EmpleadoDTO aDTO(Empleado empleado) {
        EmpleadoDTO dto = new EmpleadoDTO();
        dto.setIdEmpleado(empleado.getIdEmpleado());
        dto.setEdad(empleado.getEdad());
        dto.setFechaDeIngreso(empleado.getFechaDeIngreso());
        dto.setPuesto(empleado.getPuesto());
        dto.setSalario(empleado.getSalario());
        dto.setCorreo(empleado.getUsuario() == null ? null : empleado.getUsuario().getCorreo());
        return dto;
    }

    /**
     * @param empleados lista de empleados del dominio
     * @return la lista convertida, en el mismo orden
     */
    public List<EmpleadoDTO> aDTO(List<Empleado> empleados) {
        return empleados.stream().map(this::aDTO).toList();
    }
}
