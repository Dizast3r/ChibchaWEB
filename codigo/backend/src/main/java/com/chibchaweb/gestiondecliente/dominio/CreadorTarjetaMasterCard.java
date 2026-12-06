package com.chibchaweb.gestiondecliente.dominio;

/**
 * Constructor concreto (patrón Builder) que arma tarjetas MasterCard: crea una {@link TarjetaMasterCard} con los datos
 * recibidos.
 */
public class CreadorTarjetaMasterCard extends CreadorTarjeta {

    /**
     * {@inheritDoc}
     *
     * @return una {@link TarjetaMasterCard}
     */
    @Override
    public TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        TarjetaMasterCard tarjeta = new TarjetaMasterCard();
        tarjeta.setNumeroTarjeta(numeroTarjeta == null ? null : numeroTarjeta.replaceAll("[\\s-]", ""));
        tarjeta.setFechaExpiracion(fechaExpiracion == null ? null : fechaExpiracion.trim());
        tarjeta.setCodigoSeguridad(codigoSeguridad == null ? null : codigoSeguridad.trim());
        return tarjeta;
    }

    /**
     * {@inheritDoc} La regla del prefijo es la misma que usa la tarjeta al validarse
     * ({@link TarjetaMasterCard#esPrefijoValido()}), así que no se repite aquí.
     */
    @Override
    public boolean reconoce(String numeroTarjeta) {
        return crearTarjeta(numeroTarjeta, null, null).esPrefijoValido();
    }
}
