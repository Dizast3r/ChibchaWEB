package com.chibchaweb.gestiondecliente.dominio;

/**
 * Constructor concreto (patrón Builder) que arma tarjetas Diners: crea una {@link TarjetaDiners} y le aplica los
 * pasos de construcción definidos en {@link CreadorTarjeta}.
 */
public class CreadorTarjetaDiners extends CreadorTarjeta {

    /**
     * {@inheritDoc}
     *
     * @return una {@link TarjetaDiners} con los datos normalizados
     */
    @Override
    public TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        return construir(new TarjetaDiners(), numeroTarjeta, fechaExpiracion, codigoSeguridad);
    }

    /**
     * {@inheritDoc} Prefijos de Diners: 300-305, 36, 38 o 39.
     */
    @Override
    public boolean reconoce(String numeroTarjeta) {
        return tienePrefijoDiners(limpiar(numeroTarjeta));
    }

    /**
     * @param numero número ya limpio
     * @return {@code true} si el número tiene un prefijo de Diners
     */
    static boolean tienePrefijoDiners(String numero) {
        if (numero == null || numero.length() < 3 || !numero.matches("^\\d+$")) {
            return false;
        }
        int tres = Integer.parseInt(numero.substring(0, 3));
        String dos = numero.substring(0, 2);
        return (tres >= 300 && tres <= 305) || dos.equals("36") || dos.equals("38") || dos.equals("39");
    }
}
