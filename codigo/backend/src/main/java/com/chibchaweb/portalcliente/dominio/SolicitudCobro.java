package com.chibchaweb.portalcliente.dominio;

/**
 * Solicitud de cobro asociada a un servicio solicitado por el cliente. Es la clase base (abstracta) de
 * SolicitudCobroDominio y SolicitudCobroSolCliente.
 */
public abstract class SolicitudCobro {

    /** Estado actual de la solicitud de cobro. Rango: RECHAZADA, PENDIENTE, APROBADA. */
    private String estado;
    /** Periodicidad con la que se realiza el cobro. Rango: UNICO, MENSUAL, TRIMESTRAL, SEMESTRAL, ANUAL. */
    private String planPago;

    protected SolicitudCobro() {
    }

    /** Devuelve el valor del atributo estado. */
    public String getEstado() {
        return estado;
    }

    /** Asigna el valor del atributo estado. */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** Devuelve el valor del atributo planPago. */
    public String getPlanPago() {
        return planPago;
    }

    /** Asigna el valor del atributo planPago. */
    public void setPlanPago(String planPago) {
        this.planPago = planPago;
    }
}
