package com.chibchaweb.gestiondecliente.dtos;

import java.util.UUID;

/**
 * Datos de una tarjeta de crédito que se pueden mostrar en la interfaz.
 *
 * <p>El número viaja enmascarado (solo los últimos cuatro dígitos) y el código de seguridad no se
 * incluye, para que los datos completos de la tarjeta no salgan del servidor.</p>
 */
public class TarjetaCreditoDTO {

    /** Fecha de expiración en formato MM/AA. */
    private String fechaExpiracion;
    /** Franquicia de la tarjeta: Visa, MasterCard o Diners. */
    private String franquicia;
    /** Identificador único de la tarjeta. */
    private UUID idTarjetaCredito;
    /** Número enmascarado, por ejemplo {@code **** 1111}. */
    private String numeroTarjeta;

    /** Constructor vacío requerido por Jackson. */
    /** Constructor vacío; los datos se asignan con los métodos set. */
    public TarjetaCreditoDTO() {
    }

    /** @return la fecha de expiración (MM/AA) */
    public String getFechaExpiracion() {
        return fechaExpiracion;
    }

    /** @param fechaExpiracion fecha de expiración (MM/AA) */
    public void setFechaExpiracion(String fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    /** @return la franquicia */
    public String getFranquicia() {
        return franquicia;
    }

    /** @param franquicia franquicia */
    public void setFranquicia(String franquicia) {
        this.franquicia = franquicia;
    }

    /** @return el identificador de la tarjeta */
    public UUID getIdTarjetaCredito() {
        return idTarjetaCredito;
    }

    /** @param idTarjetaCredito identificador de la tarjeta */
    public void setIdTarjetaCredito(UUID idTarjetaCredito) {
        this.idTarjetaCredito = idTarjetaCredito;
    }

    /** @return el número enmascarado */
    public String getNumeroTarjeta() {
        return numeroTarjeta;
    }

    /** @param numeroTarjeta número enmascarado */
    public void setNumeroTarjeta(String numeroTarjeta) {
        this.numeroTarjeta = numeroTarjeta;
    }
}
