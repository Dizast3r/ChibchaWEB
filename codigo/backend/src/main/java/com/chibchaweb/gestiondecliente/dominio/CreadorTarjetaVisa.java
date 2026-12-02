package com.chibchaweb.gestiondecliente.dominio;

/** Creador concreto que crea tarjetas Visa. Hereda de CreadorTarjeta. */
public class CreadorTarjetaVisa extends CreadorTarjeta {

    /** Crea y devuelve una TarjetaCredito de la franquicia Visa (TarjetaCredito de tipo TarjetaVisa). */
    @Override
    public TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        return llenar(new TarjetaVisa(), numeroTarjeta, fechaExpiracion, codigoSeguridad);
    }

    /** Indica si el número de tarjeta corresponde a la franquicia de este creador (empieza por 4). */
    @Override
    public boolean reconoce(String numeroTarjeta) {
        String numero = limpiar(numeroTarjeta);
        return numero != null && numero.startsWith("4");
    }
}
