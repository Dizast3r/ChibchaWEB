package com.chibchaweb.gestiondecliente.dominio;

/**
 * Clase abstracta creadora (patrón Factory Method). Declara el método fábrica crearTarjeta, que devuelve una
 * TarjetaCredito, y reconoce, que indica si un número pertenece a la franquicia del creador.
 */
public abstract class CreadorTarjeta {

    /** Método fábrica: crea y devuelve una tarjeta de crédito con los datos recibidos. */
    public abstract TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad);

    /** Indica si el número de tarjeta corresponde a la franquicia de este creador. */
    public abstract boolean reconoce(String numeroTarjeta);

    /** Quita espacios y guiones del número escrito por el usuario. */
    static String limpiar(String numeroTarjeta) {
        return numeroTarjeta == null ? null : numeroTarjeta.replaceAll("[\\s-]", "");
    }

    /** Llena los datos comunes de cualquier franquicia. */
    static TarjetaCredito llenar(TarjetaCredito tarjeta, String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        tarjeta.setNumeroTarjeta(limpiar(numeroTarjeta));
        tarjeta.setFechaExpiracion(fechaExpiracion == null ? null : fechaExpiracion.trim());
        tarjeta.setCodigoSeguridad(codigoSeguridad == null ? null : codigoSeguridad.trim());
        return tarjeta;
    }
}
