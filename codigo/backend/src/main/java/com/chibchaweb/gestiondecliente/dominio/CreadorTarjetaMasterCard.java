package com.chibchaweb.gestiondecliente.dominio;

/** Creador concreto que crea tarjetas MasterCard. Hereda de CreadorTarjeta. */
public class CreadorTarjetaMasterCard extends CreadorTarjeta {

    /** Crea y devuelve una TarjetaCredito de la franquicia MasterCard (TarjetaCredito de tipo TarjetaMasterCard). */
    @Override
    public TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        return llenar(new TarjetaMasterCard(), numeroTarjeta, fechaExpiracion, codigoSeguridad);
    }

    /** Indica si el número de tarjeta corresponde a la franquicia de este creador (51-55 o 2221-2720). */
    @Override
    public boolean reconoce(String numeroTarjeta) {
        return tienePrefijoMasterCard(limpiar(numeroTarjeta));
    }

    static boolean tienePrefijoMasterCard(String numero) {
        if (numero == null || numero.length() < 4 || !numero.matches("^\\d+$")) {
            return false;
        }
        int dos = Integer.parseInt(numero.substring(0, 2));
        int cuatro = Integer.parseInt(numero.substring(0, 4));
        return (dos >= 51 && dos <= 55) || (cuatro >= 2221 && cuatro <= 2720);
    }
}
