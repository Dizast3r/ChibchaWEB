package com.chibchaweb.portalcliente.dominio;

import java.util.UUID;

/**
 * Paquete de hosting que ofrece Chibcha Web y que el cliente selecciona al hacer su solicitud.
 */
public class PaqueteHosting {

    /** Descripción y características del paquete. Rango: Texto no vacío. */
    private String descripcion;
    /** Identificador único del paquete. Rango: UUID válido. */
    private UUID idPaqueteHosting;
    /** Nombre del paquete. Rango: Chibcha Oro, Chibcha Plata o Chibcha Platino. */
    private String nombre;
    /** Precio del paquete. Rango: Número ≥ 0. */
    private double precio;

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public PaqueteHosting() {
    }

    /** Devuelve el valor del atributo descripcion. */
    public String getDescripcion() {
        return descripcion;
    }

    /** Asigna el valor del atributo descripcion. */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** Devuelve el valor del atributo idPaqueteHosting. */
    public UUID getIdPaqueteHosting() {
        return idPaqueteHosting;
    }

    /** Asigna el valor del atributo idPaqueteHosting. */
    public void setIdPaqueteHosting(UUID idPaqueteHosting) {
        this.idPaqueteHosting = idPaqueteHosting;
    }

    /** Devuelve el valor del atributo nombre. */
    public String getNombre() {
        return nombre;
    }

    /** Asigna el valor del atributo nombre. */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** Devuelve el valor del atributo precio. */
    public double getPrecio() {
        return precio;
    }

    /** Asigna el valor del atributo precio. */
    public void setPrecio(double precio) {
        this.precio = precio;
    }
}
