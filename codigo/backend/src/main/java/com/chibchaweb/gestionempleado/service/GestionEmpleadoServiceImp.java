package com.chibchaweb.gestionempleado.service;

import com.chibchaweb.gestionempleado.dominio.Empleado;
import com.chibchaweb.gestionempleado.mappers.EmpleadoMapper;

import java.util.Vector;
import org.springframework.stereotype.Service;

/** Implementación de GestionEmpleadoService. Coordina la validación de los datos del empleado y su persistencia. */
@Service
public class GestionEmpleadoServiceImp implements GestionEmpleadoService {

    private final EmpleadoMapper empleadoMapper;
    private final ValidadorDatosEmpleados validador;

    public GestionEmpleadoServiceImp(EmpleadoMapper empleadoMapper, ValidadorDatosEmpleados validador) {
        this.empleadoMapper = empleadoMapper;
        this.validador = validador;
    }

    /** EGST-02: devuelve todos los empleados registrados (solo lectura). */
    @Override
    public Vector<Empleado> consultarEmpleados() {
        return empleadoMapper.buscarTodosLosEmpleados();
    }

    /** EGST-03: valida que no haya campos vacíos o inválidos y registra el empleado. */
    @Override
    public Empleado crearEmpleado(int edad, String fechaDeIngreso, String puesto, double salario) {
        Empleado empleado = new Empleado();
        empleado.setEdad(edad);
        empleado.setFechaDeIngreso(fechaDeIngreso == null ? null : fechaDeIngreso.trim());
        empleado.setPuesto(puesto == null ? null : puesto.trim());
        empleado.setSalario(salario);
        if (!validador.esDatosRegistroValido(empleado)) {
            throw new IllegalArgumentException("Los datos del empleado no son válidos");
        }
        return empleadoMapper.crearEmpleado(empleado);
    }
}
