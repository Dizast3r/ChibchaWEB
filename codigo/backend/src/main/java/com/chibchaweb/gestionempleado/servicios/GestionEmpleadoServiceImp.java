package com.chibchaweb.gestionempleado.servicios;

import com.chibchaweb.gestionempleado.dominio.Empleado;
import com.chibchaweb.gestionempleado.mapeo.EmpleadoMapper;

import java.util.Vector;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link GestionEmpleadoService}: valida los datos con {@link ValidadorDatosEmpleados}
 * y los guarda o consulta con {@link EmpleadoMapper}.
 */
@Service
public class GestionEmpleadoServiceImp implements GestionEmpleadoService {

    private final EmpleadoMapper empleadoMapper;
    private final ValidadorDatosEmpleados validador;

    /**
     * @param empleadoMapper acceso a la tabla de empleados
     * @param validador      reglas de validación de un empleado
     */
    public GestionEmpleadoServiceImp(EmpleadoMapper empleadoMapper, ValidadorDatosEmpleados validador) {
        this.empleadoMapper = empleadoMapper;
        this.validador = validador;
    }

    @Override
    public Vector<Empleado> consultarEmpleados() {
        return empleadoMapper.buscarTodosLosEmpleados();
    }

    @Override
    public Empleado crearEmpleado(int edad, String fechaDeIngreso, String puesto, double salario, String nombres, String apellidos) {
        Empleado empleado = new Empleado();
        empleado.setEdad(edad);
        empleado.setFechaDeIngreso(fechaDeIngreso == null ? null : fechaDeIngreso.trim());
        empleado.setPuesto(puesto == null ? null : puesto.trim());
        empleado.setSalario(salario);
        empleado.setNombres(nombres == null ? null : nombres.trim());
        empleado.setApellidos(apellidos == null ? null : apellidos.trim());
        if (!validador.esDatosRegistroValido(empleado)) {
            throw new IllegalArgumentException("Los datos del empleado no son válidos");
        }
        return empleadoMapper.crearEmpleado(empleado);
    }
}
