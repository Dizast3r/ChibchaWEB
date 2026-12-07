package com.chibchaweb.gestionempleado.dominio;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import java.util.UUID;

/**
 * Entidad que representa a un empleado de Chibcha Web, con sus datos laborales y su usuario de acceso.
 */
public class Empleado {

    /** Apellidos del empleado. Rango: Texto no vacío. */
    private String apellidos;

    /** Edad del empleado en años. Rango: Entero > 0. */
    private int edad;
    /** Fecha en que el empleado ingresó a la empresa. Rango: Fecha válida (p. ej. dd/mm/aaaa). */
    private String fechaDeIngreso;
    /** Identificador único del empleado. Rango: UUID válido. */
    private UUID idEmpleado;

    /** Nombres del empleado. Rango: Texto no vacío. */
    private String nombres;
    /** Cargo o rol que desempeña en la empresa. Rango: Texto no vacío (p. ej. Desarrollador Frontend). */
    private String puesto;
    /** Salario del empleado. Rango: Número > 0. */
    private double salario;
    /** Cuenta de acceso del empleado (asociación -usuario). Rango: Referencia a un objeto Usuario existente (no nula). */
    private Usuario usuario;

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public Empleado() {
    }

    /** Devuelve el valor del atributo apellidos. */
    public String getApellidos() {
        return apellidos;
    }

    /** Asigna el valor del atributo apellidos. */
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    /** Devuelve el valor del atributo edad. */
    public int getEdad() {
        return edad;
    }

    /** Asigna el valor del atributo edad. */
    public void setEdad(int edad) {
        this.edad = edad;
    }

    /** Devuelve el valor del atributo fechaDeIngreso. */
    public String getFechaDeIngreso() {
        return fechaDeIngreso;
    }

    /** Asigna el valor del atributo fechaDeIngreso. */
    public void setFechaDeIngreso(String fechaDeIngreso) {
        this.fechaDeIngreso = fechaDeIngreso;
    }

    /** Devuelve el valor del atributo idEmpleado. */
    public UUID getIdEmpleado() {
        return idEmpleado;
    }

    /** Asigna el valor del atributo idEmpleado. */
    public void setIdEmpleado(UUID idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    /** Devuelve el valor del atributo nombres. */
    public String getNombres() {
        return nombres;
    }

    /** Asigna el valor del atributo nombres. */
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    /** Devuelve el valor del atributo puesto. */
    public String getPuesto() {
        return puesto;
    }

    /** Asigna el valor del atributo puesto. */
    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    /** Devuelve el valor del atributo salario. */
    public double getSalario() {
        return salario;
    }

    /** Asigna el valor del atributo salario. */
    public void setSalario(double salario) {
        this.salario = salario;
    }

    /** Devuelve el valor del atributo usuario. */
    public Usuario getUsuario() {
        return usuario;
    }

    /** Asigna el valor del atributo usuario. */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
