package com.chibchaweb.gestionempleado.servicios;

import com.chibchaweb.gestionempleado.dominio.Empleado;

import java.util.Vector;

/**
 * Fachada del módulo de gestión de empleados.
 */
public interface GestionEmpleadoService {

    /**
     * @return todos los empleados, del más reciente al más antiguo
     */
    Vector<Empleado> consultarEmpleados();

    /**
     * Registra un empleado.
     *
     * @param edad           edad en años (entre 18 y 100)
     * @param fechaDeIngreso fecha de ingreso en formato dd/MM/aaaa, que no puede ser futura
     * @param puesto         cargo
     * @param salario        salario mayor que cero
     * @param nombres        nombres del empleado
     * @param apellidos      apellidos del empleado
     * @return el empleado guardado, con su identificador
     * @throws IllegalArgumentException si algún dato no es válido
     */
    Empleado crearEmpleado(int edad, String fechaDeIngreso, String puesto, double salario, String nombres, String apellidos);
}
