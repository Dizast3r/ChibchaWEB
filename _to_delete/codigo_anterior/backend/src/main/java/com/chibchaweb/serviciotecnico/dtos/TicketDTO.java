package com.chibchaweb.serviciotecnico.dtos;

import java.util.UUID;

/**
 * Datos de un ticket que se envían a la interfaz.
 *
 * <p>En lugar del objeto {@code Cliente} solicitante lleva solo su correo, la fecha va como texto ya
 * formateado y {@code escalable} le dice a la interfaz si debe habilitar la opción de escalar.</p>
 */
public class TicketDTO {

    /** Correo de la cuenta del cliente que reportó el problema. */
    private String correoSolicitante;
    /** Descripción del problema. */
    private String descripcion;
    /** Indica si el ticket se puede escalar (pendiente y con prioridad menor que ALTA). */
    private boolean escalable;
    /** Estado: PENDIENTE, CANCELADA o COMPLETADO. */
    private String estado;
    /** Fecha y hora de creación en formato {@code yyyy-MM-dd HH:mm}. */
    private String fechaCreacion;
    /** Identificador único del ticket. */
    private UUID idTicket;
    /** Notas del técnico; puede estar vacío. */
    private String observaciones;
    /** Prioridad: BAJA, MEDIO o ALTA. */
    private String prioridad;
    /** Título del problema. */
    private String titulo;

    /** Constructor vacío requerido por Jackson. */
    /** Constructor vacío; los datos se asignan con los métodos set. */
    public TicketDTO() {
    }

    /** @return el correo del solicitante */
    public String getCorreoSolicitante() {
        return correoSolicitante;
    }

    /** @param correoSolicitante correo del solicitante */
    public void setCorreoSolicitante(String correoSolicitante) {
        this.correoSolicitante = correoSolicitante;
    }

    /** @return la descripción */
    public String getDescripcion() {
        return descripcion;
    }

    /** @param descripcion descripción */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** @return {@code true} si el ticket se puede escalar */
    public boolean isEscalable() {
        return escalable;
    }

    /** @param escalable si el ticket se puede escalar */
    public void setEscalable(boolean escalable) {
        this.escalable = escalable;
    }

    /** @return el estado */
    public String getEstado() {
        return estado;
    }

    /** @param estado estado */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** @return la fecha de creación formateada */
    public String getFechaCreacion() {
        return fechaCreacion;
    }

    /** @param fechaCreacion fecha de creación formateada */
    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    /** @return el identificador del ticket */
    public UUID getIdTicket() {
        return idTicket;
    }

    /** @param idTicket identificador del ticket */
    public void setIdTicket(UUID idTicket) {
        this.idTicket = idTicket;
    }

    /** @return las observaciones */
    public String getObservaciones() {
        return observaciones;
    }

    /** @param observaciones observaciones */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /** @return la prioridad */
    public String getPrioridad() {
        return prioridad;
    }

    /** @param prioridad prioridad */
    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }

    /** @return el título */
    public String getTitulo() {
        return titulo;
    }

    /** @param titulo título */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
}
