package com.chibchaweb.portalcliente.dominio;

/** Contrato de los visitantes que procesan un registro de dominio (patrón Visitor). Es implementada por VisitorRegistroDominio. */
public interface DominioVisitor {

    /** Procesa el registro de dominio recibido. */
    void visitar(RegistroDominio dominio);
}
