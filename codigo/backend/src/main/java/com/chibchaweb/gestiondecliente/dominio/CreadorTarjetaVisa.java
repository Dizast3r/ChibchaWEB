package com.chibchaweb.gestiondecliente.dominio;

/**
 * Constructor concreto (patrón Builder) que arma tarjetas Visa: crea una {@link TarjetaVisa} y le aplica los
 * pasos de construcción definidos en {@link CreadorTarjeta}.
 */
public class CreadorTarjetaVisa extends CreadorTarjeta {

    /**
     * {@inheritDoc}
     *
     * @return una {@link TarjetaVisa} con los datos normalizados
     */
    @Override
    public TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        return construir(new TarjetaVisa(), numeroTarjeta, fechaExpiracion, codigoSeguridad);
    }

    /**
     * {@inheritDoc} Prefijos de Visa: empieza por 4.
     */
    @Override
    public boolean reconoce(String numeroTarjeta) {
        String numero = limpiar(numeroTarjeta);
        return numero != null && numero.startsWith("4");
    }
}
