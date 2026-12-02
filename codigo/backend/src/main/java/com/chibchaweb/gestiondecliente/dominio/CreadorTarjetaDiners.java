package com.chibchaweb.gestiondecliente.dominio;

/** Creador concreto que crea tarjetas Diners. Hereda de CreadorTarjeta. */
public class CreadorTarjetaDiners extends CreadorTarjeta {

    /** Crea y devuelve una TarjetaCredito de la franquicia Diners (TarjetaCredito de tipo TarjetaDiners). */
    @Override
    public TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        return llenar(new TarjetaDiners(), numeroTarjeta, fechaExpiracion, codigoSeguridad);
    }

    /** Indica si el número de tarjeta corresponde a la franquicia de este creador (300-305, 36, 38 o 39). */
    @Override
    public boolean reconoce(String numeroTarjeta) {
        return tienePrefijoDiners(limpiar(numeroTarjeta));
    }

    static boolean tienePrefijoDiners(String numero) {
        if (numero == null || numero.length() < 3 || !numero.matches("^\\d+$")) {
            return false;
        }
        int tres = Integer.parseInt(numero.substring(0, 3));
        String dos = numero.substring(0, 2);
        return (tres >= 300 && tres <= 305) || dos.equals("36") || dos.equals("38") || dos.equals("39");
    }
}
