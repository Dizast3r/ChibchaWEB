package com.chibchaweb.portalcliente.dominio;

import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import java.util.UUID;

/**
 * Solicitud de cobro generada a partir de una solicitud de hosting del cliente. Hereda de SolicitudCobro.
 */
public class SolicitudCobroSolCliente extends SolicitudCobro {

    /** Identificador único de la solicitud de cobro de la solicitud de cliente. Rango: UUID válido. */
    private UUID idSolCobroCliente;
    /** Solicitud de cliente a la que corresponde el cobro. Rango: Objeto SolicitudCliente válido. */
    private SolicitudCliente solicitudCliente;
    /** Tipo de la solicitud de cobro. Rango: Texto no vacío. */
    private String tipo;

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public SolicitudCobroSolCliente() {
    }

    /** Devuelve el valor del atributo idSolCobroCliente. */
    public UUID getIdSolCobroCliente() {
        return idSolCobroCliente;
    }

    /** Asigna el valor del atributo idSolCobroCliente. */
    public void setIdSolCobroCliente(UUID idSolCobroCliente) {
        this.idSolCobroCliente = idSolCobroCliente;
    }

    /** Devuelve el valor del atributo solicitudCliente. */
    public SolicitudCliente getSolicitudCliente() {
        return solicitudCliente;
    }

    /** Asigna el valor del atributo solicitudCliente. */
    public void setSolicitudCliente(SolicitudCliente solicitudCliente) {
        this.solicitudCliente = solicitudCliente;
    }

    /** Devuelve el valor del atributo tipo. */
    public String getTipo() {
        return tipo;
    }

    /** Asigna el valor del atributo tipo. */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
