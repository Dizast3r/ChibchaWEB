package com.chibchaweb.portalcliente.dominio;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.UUID;

/**
 * Solicitud de hosting y dominio que realiza un cliente: el paquete elegido, el plan de pago y su estado.
 */
public class SolicitudCliente {

    /** Cliente que realiza la solicitud. Rango: Referencia a un objeto Cliente existente (no nula). */
    private Cliente cliente;
    /** Estado actual de la solicitud. Rango: PENDIENTE, APROBADA, RECHAZADA. */
    private String estado;
    /** Identificador único de la solicitud. Rango: UUID válido. */
    private UUID idSolicitudCliente;
    /** Paquete de hosting elegido. Rango: Referencia a un objeto PaqueteHosting existente (no nula). */
    private PaqueteHosting paqueteHosting;
    /** Periodicidad de pago elegida. Rango: MENSUAL, TRIMESTRAL, SEMESTRAL, ANUAL. */
    private String planDePago;

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public SolicitudCliente() {
    }

    /**
     * Devuelve el cliente que hizo la solicitud. Se excluye del JSON porque las solicitudes siempre se
     * consultan para un cliente ya conocido y así no se repiten sus datos en cada una.
     */
    @JsonIgnore
    public Cliente getCliente() {
        return cliente;
    }

    /** Asigna el valor del atributo cliente. */
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    /** Devuelve el valor del atributo estado. */
    public String getEstado() {
        return estado;
    }

    /** Asigna el valor del atributo estado. */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** Devuelve el valor del atributo idSolicitudCliente. */
    public UUID getIdSolicitudCliente() {
        return idSolicitudCliente;
    }

    /** Asigna el valor del atributo idSolicitudCliente. */
    public void setIdSolicitudCliente(UUID idSolicitudCliente) {
        this.idSolicitudCliente = idSolicitudCliente;
    }

    /** Devuelve el valor del atributo paqueteHosting. */
    public PaqueteHosting getPaqueteHosting() {
        return paqueteHosting;
    }

    /** Asigna el valor del atributo paqueteHosting. */
    public void setPaqueteHosting(PaqueteHosting paqueteHosting) {
        this.paqueteHosting = paqueteHosting;
    }

    /** Devuelve el valor del atributo planDePago. */
    public String getPlanDePago() {
        return planDePago;
    }

    /** Asigna el valor del atributo planDePago. */
    public void setPlanDePago(String planDePago) {
        this.planDePago = planDePago;
    }
}
