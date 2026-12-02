package com.chibchaweb.portalcliente.dominio;

/**
 * Datos del propietario y del dominio que el cliente desea registrar. Implementa la interfaz Dominio,
 * por lo que puede ser procesado por un visitante.
 */
public class RegistroDominio implements Dominio {

    /** Correo electrónico del propietario del dominio. Rango: formato válido de correo (usuario@dominio). */
    private String correo;
    /** Nombre completo del propietario del dominio. Rango: texto no vacío. */
    private String nombreCompleto;
    /** Nombre del dominio solicitado. Rango: dominio válido (p. ej. chibchamarket.com). */
    private String nombreDominio;
    /** Teléfono de contacto del propietario. Rango: número telefónico válido (p. ej. +57 312 456 7890). */
    private String Telefono;

    public RegistroDominio() {
    }

    /** Acepta un visitante y le delega la conversión a XML y el envío al registrador externo. */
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

    /** Devuelve el valor del atributo Telefono. */
    public String getTelefono() {
        return Telefono;
    }

    /** Asigna el valor del atributo Telefono. */
    public void setTelefono(String Telefono) {
        this.Telefono = Telefono;
    }
}
