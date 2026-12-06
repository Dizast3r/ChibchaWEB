package com.chibchaweb.serviciotecnico.dominio;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import java.util.Date;
import java.util.UUID;

/**
 * Entidad que representa un problema reportado por un cliente y que el técnico gestiona (consultar, escalar o completar).
 */
public class Ticket {

    /** Descripción detallada del problema. Rango: Texto no vacío. */
    private String descripcion;
    /** Estado actual del ticket. Rango: PENDIENTE, CANCELADA, COMPLETADO. */
    private String estado;
    /** Fecha en que se creó el ticket. Rango: Fecha válida. */
    private Date fechaCreacion;
    /** Identificador único del ticket. Rango: UUID válido. */
    private UUID idTicket;
    /** Notas del técnico sobre la solución o el escalamiento. Rango: Texto, puede estar vacío. */
    private String observaciones;
    /** Nivel de prioridad del ticket. Rango: BAJA, MEDIO, ALTA. */
    private String prioridad;
    /** Cliente que reporta el problema. Rango: Referencia a un objeto Cliente existente (no nula). */
    private Cliente solicitante;
    /** Título del problema. Rango: Texto no vacío. */
    private String titulo;

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public Ticket() {
    }

    /** Devuelve el valor del atributo descripcion. */
    public String getDescripcion() {
        return descripcion;
    }

    /** Asigna el valor del atributo descripcion. */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** Devuelve el valor del atributo estado. */
    public String getEstado() {
        return estado;
    }

    /** Asigna el valor del atributo estado. */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** Devuelve el valor del atributo fechaCreacion. */
    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    /** Asigna el valor del atributo fechaCreacion. */
    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    /** Devuelve el valor del atributo idTicket. */
    public UUID getIdTicket() {
        return idTicket;
    }

    /** Asigna el valor del atributo idTicket. */
    public void setIdTicket(UUID idTicket) {
        this.idTicket = idTicket;
    }

    /** Devuelve el valor del atributo observaciones. */
    public String getObservaciones() {
        return observaciones;
    }

    /** Asigna el valor del atributo observaciones. */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /** Devuelve el valor del atributo prioridad. */
    public String getPrioridad() {
        return prioridad;
    }

    /** Asigna el valor del atributo prioridad. */
    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }

    /** Devuelve el valor del atributo solicitante. */
    public Cliente getSolicitante() {
        return solicitante;
    }

    /** Asigna el valor del atributo solicitante. */
    public void setSolicitante(Cliente solicitante) {
        this.solicitante = solicitante;
    }

    /** Devuelve el valor del atributo titulo. */
    public String getTitulo() {
        return titulo;
    }

    /** Asigna el valor del atributo titulo. */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
}
