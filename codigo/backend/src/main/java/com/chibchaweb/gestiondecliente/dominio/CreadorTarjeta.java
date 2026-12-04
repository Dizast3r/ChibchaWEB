package com.chibchaweb.gestiondecliente.dominio;

/**
 * Constructor abstracto de tarjetas de crédito (patrón Builder).
 *
 * <p>Separa la construcción de una {@link TarjetaCredito} de su representación: cada constructor concreto
 * ({@link CreadorTarjetaVisa}, {@link CreadorTarjetaMasterCard}, {@link CreadorTarjetaDiners}) arma la
 * subclase de su franquicia ejecutando los mismos pasos, que se definen aquí: asignar el número, la fecha de
 * expiración y el código de seguridad, cada uno ya normalizado.</p>
 *
 * <p>El papel de director lo cumplen quienes necesitan una tarjeta ({@code PortalClienteServiceImp} al
 * registrar un cliente y {@code TarjetaCreditoMapper} al leerla de la base de datos): recorren los
 * constructores, eligen el primero cuyo {@link #reconoce(String)} acepta el número y le piden
 * {@link #crearTarjeta(String, String, String)}. Así, quien pide la tarjeta no necesita saber qué subclase
 * se construye.</p>
 */
public abstract class CreadorTarjeta {

    /**
     * Construye la tarjeta de la franquicia de este constructor.
     *
     * @param numeroTarjeta   número escrito por el usuario; puede traer espacios o guiones
     * @param fechaExpiracion fecha de expiración en formato MM/AA
     * @param codigoSeguridad código de seguridad (CVV)
     * @return la tarjeta construida; todavía no se ha validado (ver {@link TarjetaCredito#esTarjetaValida()})
     */
    public abstract TarjetaCredito crearTarjeta(String numeroTarjeta, String fechaExpiracion, String codigoSeguridad);

    /**
     * Indica si un número pertenece a la franquicia de este constructor, mirando su prefijo.
     *
     * @param numeroTarjeta número escrito por el usuario
     * @return {@code true} si este constructor debe construir la tarjeta
     */
    public abstract boolean reconoce(String numeroTarjeta);

    /**
     * Paso de construcción: asigna el número sin espacios ni guiones.
     *
     * @param tarjeta       tarjeta en construcción
     * @param numeroTarjeta número escrito por el usuario
     */
    protected void asignarNumero(TarjetaCredito tarjeta, String numeroTarjeta) {
        tarjeta.setNumeroTarjeta(limpiar(numeroTarjeta));
    }

    /**
     * Paso de construcción: asigna la fecha de expiración sin espacios alrededor.
     *
     * @param tarjeta         tarjeta en construcción
     * @param fechaExpiracion fecha en formato MM/AA
     */
    protected void asignarFechaExpiracion(TarjetaCredito tarjeta, String fechaExpiracion) {
        tarjeta.setFechaExpiracion(fechaExpiracion == null ? null : fechaExpiracion.trim());
    }

    /**
     * Paso de construcción: asigna el código de seguridad sin espacios alrededor.
     *
     * @param tarjeta         tarjeta en construcción
     * @param codigoSeguridad código de seguridad
     */
    protected void asignarCodigoSeguridad(TarjetaCredito tarjeta, String codigoSeguridad) {
        tarjeta.setCodigoSeguridad(codigoSeguridad == null ? null : codigoSeguridad.trim());
    }

    /**
     * Ejecuta todos los pasos de construcción, en orden, sobre la tarjeta que creó el constructor concreto.
     *
     * @param tarjeta         instancia vacía de la subclase de la franquicia
     * @param numeroTarjeta   número escrito por el usuario
     * @param fechaExpiracion fecha en formato MM/AA
     * @param codigoSeguridad código de seguridad
     * @return la misma tarjeta, ya armada
     */
    protected TarjetaCredito construir(TarjetaCredito tarjeta, String numeroTarjeta, String fechaExpiracion, String codigoSeguridad) {
        asignarNumero(tarjeta, numeroTarjeta);
        asignarFechaExpiracion(tarjeta, fechaExpiracion);
        asignarCodigoSeguridad(tarjeta, codigoSeguridad);
        return tarjeta;
    }

    /**
     * @param numeroTarjeta número escrito por el usuario
     * @return el número sin espacios ni guiones, o {@code null}
     */
    static String limpiar(String numeroTarjeta) {
        return numeroTarjeta == null ? null : numeroTarjeta.replaceAll("[\\s-]", "");
    }
}
