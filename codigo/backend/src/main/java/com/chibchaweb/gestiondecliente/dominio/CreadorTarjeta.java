package com.chibchaweb.gestiondecliente.dominio;

/**
 * Constructor abstracto de tarjetas de crédito (patrón Builder).
 *
 * <p>Separa la construcción de una {@link TarjetaCredito} de su representación: cada constructor concreto
 * ({@link CreadorTarjetaVisa}, {@link CreadorTarjetaMasterCard}, {@link CreadorTarjetaDiners}) arma la
 * subclase de su franquicia a partir de los mismos datos.</p>
 *
 * <p>El papel de director lo cumplen quienes necesitan una tarjeta ({@code PortalClienteServiceImp} al
 * registrar un cliente y {@code TarjetaCreditoMapper} al leerla de la base de datos): recorren los
 * constructores, eligen el primero cuyo {@link #reconoce(String)} acepta el número y le piden
 * {@link #crearTarjeta(String, String, String)}. Así, quien pide la tarjeta no necesita saber qué subclase
 * se construye.</p>
 */
public abstract class CreadorTarjeta {

    /**
     * Construye la tarjeta de la franquicia de este constructor. El número se guarda sin espacios ni
     * guiones, y la fecha y el código sin espacios alrededor.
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
}
