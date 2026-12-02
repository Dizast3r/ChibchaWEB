package com.chibchaweb.portalcliente.dominio;

/** Contrato de los elementos que pueden ser visitados (patrón Visitor). Es implementada por RegistroDominio y usada por la interfaz DominioVisitor. */
public interface Dominio {

    /** Acepta un visitante para que procese el elemento. */
    void aceptar(DominioVisitor dominioVisitor);
}
