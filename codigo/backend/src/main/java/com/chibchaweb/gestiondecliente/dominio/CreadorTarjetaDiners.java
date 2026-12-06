package com.chibchaweb.gestiondecliente.dominio;

/**
 * Constructor concreto (patrón Builder) que arma tarjetas Diners: crea una {@link TarjetaDiners} con los datos
 * recibidos.
 */
public class CreadorTarjetaDiners extends CreadorTarjeta {

    /**
     * {@inheritDoc}
     *
     * @return una {@link TarjetaDiners}
     */
    @Override
    public TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        TarjetaDiners tarjeta = new TarjetaDiners();
        tarjeta.setNumeroTarjeta(numeroTarjeta == null ? null : numeroTarjeta.replaceAll("[\\s-]", ""));
        tarjeta.setFechaExpiracion(fechaExpiracion == null ? null : fechaExpiracion.trim());
        tarjeta.setCodigoSeguridad(codigoSeguridad == null ? null : codigoSeguridad.trim());
        return tarjeta;
    }

    /**
     * {@inheritDoc} La regla del prefijo es la misma que usa la tarjeta al validarse
     * ({@link TarjetaDiners#esPrefijoValido()}), así que no se repite aquí.
     */
    @Override
    public boolean reconoce(String numeroTarjeta) {
        return crearTarjeta(numeroTarjeta, null, null).esPrefijoValido();
    }
}
