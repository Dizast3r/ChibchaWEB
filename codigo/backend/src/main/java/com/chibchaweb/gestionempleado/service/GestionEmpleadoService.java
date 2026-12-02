package com.chibchaweb.gestionempleado.service;

import com.chibchaweb.gestionempleado.dominio.Empleado;

import java.util.Vector;

/** Contrato de los servicios del gestor de empleados: consultar los empleados y crear un nuevo empleado. */
public interface GestionEmpleadoService {

    /** Devuelve todos los empleados registrados (solo lectura). */
    Vector<Empleado> consultarEmpleados();

    /** Valida los datos y registra un nuevo empleado; devuelve el empleado creado. */
    Empleado crearEmpleado(int edad, String fechaDeIngreso, String puesto, double salario);
}
