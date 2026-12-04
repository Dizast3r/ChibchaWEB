package com.chibchaweb.portalcliente.dominio;

/**
 * Datos del propietario y del dominio que el cliente desea registrar.
 *
 * <p>Es el elemento concreto del patrón Visitor: implementa {@link Dominio} y, en {@link #aceptar}, se
 * entrega al visitante para que este haga la operación (convertirlo a XML y enviarlo) sin que la clase
 * tenga que conocerla.</p>
 */
public class RegistroDominio implements Dominio {

    /** Correo electrónico del propietario del dominio. Rango: formato válido de correo (usuario@dominio). */
    private String correo;
    /** Nombre completo del propietario del dominio. Rango: texto no vacío. */
    private String nombreCompleto;
    /** Nombre del dominio solicitado. Rango: dominio válido (p. ej. chibchamarket.com). */
    private String nombreDominio;
    /** Teléfono de contacto del propietario. Rango: número telefónico válido (p. ej. +57 312 456 7890). */
    private String telefono;

    /** Constructor vacío; los datos se asignan con los métodos set. */
    /** Constructor vacío; los datos se asignan con los métodos set. */
    public RegistroDominio() {
    }

    /**
     * Acepta un visitante y le delega la operación (doble despacho).
     *
     * @param dominioVisitor visitante que procesa este registro
     */
    @Override
    public void aceptar(DominioVisitor dominioVisitor) {
        dominioVisitor.visitar(this);
    }

    /** Devuelve el valor del atributo correo. */
    public String getCorreo() {
        return correo;
    }

    /** Asigna el valor del atributo correo. */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /** Devuelve el valor del atributo nombreCompleto. */
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    /** Asigna el valor del atributo nombreCompleto. */
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    /** Devuelve el valor del atributo nombreDominio. */
    public String getNombreDominio() {
        return nombreDominio;
    }

    /** Asigna el valor del atributo nombreDominio. */
    public void setNombreDominio(String nombreDominio) {
        this.nombreDominio = nombreDominio;
    }

    /** Devuelve el valor del atributo telefono. */
    public String getTelefono() {
        return telefono;
    }

    /** Asigna el valor del atributo telefono. */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
