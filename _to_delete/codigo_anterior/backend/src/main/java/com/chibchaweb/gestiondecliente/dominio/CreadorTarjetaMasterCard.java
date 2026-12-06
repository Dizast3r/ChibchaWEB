package com.chibchaweb.gestiondecliente.dominio;

/**
 * Constructor concreto (patrón Builder) que arma tarjetas MasterCard: crea una {@link TarjetaMasterCard} y le aplica los
 * pasos de construcción definidos en {@link CreadorTarjeta}.
 */
public class CreadorTarjetaMasterCard extends CreadorTarjeta {

    /**
     * {@inheritDoc}
     *
     * @return una {@link TarjetaMasterCard} con los datos normalizados
     */
    @Override
    public TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        return construir(new TarjetaMasterCard(), numeroTarjeta, fechaExpiracion, codigoSeguridad);
    }

    /**
     * {@inheritDoc} Prefijos de MasterCard: 51-55 o 2221-2720.
     */
    @Override
    public boolean reconoce(String numeroTarjeta) {
        return tienePrefijoMasterCard(limpiar(numeroTarjeta));
    }

    /**
     * @param numero número ya limpio
     * @return {@code true} si el número tiene un prefijo de MasterCard
     */
    static boolean tienePrefijoMasterCard(String numero) {
        if (numero == null || numero.length() < 4 || !numero.matches("^\\d+$")) {
            return false;
        }
        int dos = Integer.parseInt(numero.substring(0, 2));
        int cuatro = Integer.parseInt(numero.substring(0, 4));
        return (dos >= 51 && dos <= 55) || (cuatro >= 2221 && cuatro <= 2720);
    }
}
