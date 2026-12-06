package com.chibchaweb.gestiondecliente.dominio;

/**
 * Constructor concreto (patrón Builder) que arma tarjetas Visa: crea una {@link TarjetaVisa} con los datos
 * recibidos.
 */
public class CreadorTarjetaVisa extends CreadorTarjeta {

    /**
     * {@inheritDoc}
     *
     * @return una {@link TarjetaVisa}
     */
    @Override
    public TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        TarjetaVisa tarjeta = new TarjetaVisa();
        tarjeta.setNumeroTarjeta(numeroTarjeta == null ? null : numeroTarjeta.replaceAll("[\\s-]", ""));
        tarjeta.setFechaExpiracion(fechaExpiracion == null ? null : fechaExpiracion.trim());
        tarjeta.setCodigoSeguridad(codigoSeguridad == null ? null : codigoSeguridad.trim());
        return tarjeta;
    }

    /**
     * {@inheritDoc} La regla del prefijo es la misma que usa la tarjeta al validarse
     * ({@link TarjetaVisa#esPrefijoValido()}), así que no se repite aquí.
     */
    @Override
    public boolean reconoce(String numeroTarjeta) {
        return crearTarjeta(numeroTarjeta, null, null).esPrefijoValido();
    }
}
