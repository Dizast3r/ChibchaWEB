package com.chibchaweb.gestiondecliente.dominio;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import java.util.UUID;

/**
 * Entidad que representa al cliente que contrata servicios de hosting y dominio. Contiene su tarjeta de crédito (composición) y se vincula con su usuario de acceso.
 */
public class Cliente {

    /** Cédula del cliente. Rango: Texto no vacío (solo dígitos). */
    private String cedula;
    /** Dirección de residencia o contacto del cliente. Rango: Texto no vacío. */
    private String direccion;
    /** Identificador único del cliente. Rango: UUID válido. */
    private UUID idCliente;
    /** Tarjeta de crédito del cliente (composición). Rango: Referencia a un objeto TarjetaCredito existente (no nula). */
    private TarjetaCredito tarjeta;
    /** Teléfono de contacto del cliente. Rango: Número telefónico válido (p. ej. +57 312 456 7890). */
    private String telefono;
    /** URL del sitio web asociada al cliente. Rango: Dirección web válida (p. ej. chibchamarket.com). */
    private String urlSitioWeb;
    /** Cuenta de acceso del cliente (asociación -usuario). Rango: Referencia a un objeto Usuario existente (no nula). */
    private Usuario usuario;

    public Cliente() {
    }

    /** Devuelve el valor del atributo cedula. */
    public String getCedula() {
        return cedula;
    }

    /** Asigna el valor del atributo cedula. */
    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    /** Devuelve el valor del atributo direccion. */
    public String getDireccion() {
        return direccion;
    }

    /** Asigna el valor del atributo direccion. */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /** Devuelve el valor del atributo idCliente. */
    public UUID getIdCliente() {
        return idCliente;
    }

    /** Asigna el valor del atributo idCliente. */
    public void setIdCliente(UUID idCliente) {
        this.idCliente = idCliente;
    }

    /** Devuelve el valor del atributo tarjeta. */
    public TarjetaCredito getTarjeta() {
        return tarjeta;
    }

    /** Asigna el valor del atributo tarjeta. */
    public void setTarjeta(TarjetaCredito tarjeta) {
        this.tarjeta = tarjeta;
    }

    /** Devuelve el valor del atributo telefono. */
    public String getTelefono() {
        return telefono;
    }

    /** Asigna el valor del atributo telefono. */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /** Devuelve el valor del atributo urlSitioWeb. */
    public String getUrlSitioWeb() {
        return urlSitioWeb;
    }

    /** Asigna el valor del atributo urlSitioWeb. */
    public void setUrlSitioWeb(String urlSitioWeb) {
        this.urlSitioWeb = urlSitioWeb;
    }

    /** Devuelve el valor del atributo usuario. */
    public Usuario getUsuario() {
        return usuario;
    }

    /** Asigna el valor del atributo usuario. */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
