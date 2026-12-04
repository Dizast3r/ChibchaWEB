package com.chibchaweb.gestionempleado.dtos;

import java.util.UUID;

/**
 * Datos de un empleado que se envían a la interfaz del gestor de empleados.
 *
 * <p>En lugar del objeto {@code Usuario} completo solo lleva el correo de la cuenta del empleado, que es
 * lo único que se muestra en la tabla de empleados.</p>
 */
public class EmpleadoDTO {

    /** Correo de la cuenta del empleado; {@code null} si el empleado no tiene cuenta. */
    private String correo;
    /** Edad en años. */
    private int edad;
    /** Fecha de ingreso en formato dd/MM/aaaa. */
    private String fechaDeIngreso;
    /** Identificador único del empleado. */
    private UUID idEmpleado;
    /** Cargo que desempeña. */
    private String puesto;
    /** Salario mensual. */
    private double salario;

    /** Constructor vacío requerido por Jackson. */
    /** Constructor vacío; los datos se asignan con los métodos set. */
    public EmpleadoDTO() {
    }

    /** @return el correo de la cuenta del empleado */
    public String getCorreo() {
        return correo;
    }

    /** @param correo correo de la cuenta del empleado */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /** @return la edad en años */
    public int getEdad() {
        return edad;
    }

    /** @param edad edad en años */
    public void setEdad(int edad) {
        this.edad = edad;
    }

    /** @return la fecha de ingreso (dd/MM/aaaa) */
    public String getFechaDeIngreso() {
        return fechaDeIngreso;
    }

    /** @param fechaDeIngreso fecha de ingreso (dd/MM/aaaa) */
    public void setFechaDeIngreso(String fechaDeIngreso) {
        this.fechaDeIngreso = fechaDeIngreso;
    }

    /** @return el identificador del empleado */
    public UUID getIdEmpleado() {
        return idEmpleado;
    }

    /** @param idEmpleado identificador del empleado */
    public void setIdEmpleado(UUID idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    /** @return el cargo */
    public String getPuesto() {
        return puesto;
    }

    /** @param puesto cargo */
    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    /** @return el salario */
    public double getSalario() {
        return salario;
    }

    /** @param salario salario */
    public void setSalario(double salario) {
        this.salario = salario;
    }
}
