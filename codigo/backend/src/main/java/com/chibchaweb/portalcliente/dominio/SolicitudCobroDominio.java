package com.chibchaweb.portalcliente.dominio;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import java.util.UUID;

/**
 * Solicitud de cobro generada por el registro de un dominio. Hereda de SolicitudCobro.
 */
public class SolicitudCobroDominio extends SolicitudCobro {

    /** Cliente al que se le realiza el cobro. Rango: Referencia a un objeto Cliente existente (no nula). */
    private Cliente cliente;
    /** Identificador único de la solicitud de cobro de dominio. Rango: UUID válido. */
    private UUID idSolCobroDominio;
    /** Tipo de la solicitud de cobro. Rango: Texto no vacío. */
    private String tipo;

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public SolicitudCobroDominio() {
    }

    /** Devuelve el valor del atributo cliente. */
    public Cliente getCliente() {
        return cliente;
    }

    /** Asigna el valor del atributo cliente. */
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    /** Devuelve el valor del atributo idSolCobroDominio. */
    public UUID getIdSolCobroDominio() {
        return idSolCobroDominio;
    }

    /** Asigna el valor del atributo idSolCobroDominio. */
    public void setIdSolCobroDominio(UUID idSolCobroDominio) {
        this.idSolCobroDominio = idSolCobroDominio;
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
