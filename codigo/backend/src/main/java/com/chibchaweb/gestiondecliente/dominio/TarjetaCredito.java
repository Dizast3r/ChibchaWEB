package com.chibchaweb.gestiondecliente.dominio;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.YearMonth;
import java.util.UUID;

/**
 * Tarjeta de crédito con la que el cliente paga sus servicios. Solo existe como parte de un
 * {@link Cliente} (composición).
 *
 * <p>Aplica el patrón Template Method: {@link #esTarjetaValida()} es el método plantilla, declarado
 * {@code final}, que fija el orden de los pasos de validación. Los pasos que son iguales para todas las
 * franquicias (caracteres, suma de Luhn y fecha) se implementan aquí; los que cambian según la franquicia
 * (prefijo y cantidad de dígitos) los redefine cada subclase. Las subclases las construyen los
 * constructores de tarjetas ({@link CreadorTarjeta}).</p>
 */
public class TarjetaCredito {

    /** Código de seguridad de la tarjeta (CVV). Rango: texto numérico válido. */
    private String codigoSeguridad;
    /** Fecha de expiración de la tarjeta. Rango: formato MM/AA (p. ej. 12/28). */
    private String fechaExpiracion;
    /** Identificador único de la tarjeta de crédito. Rango: UUID válido. */
    private UUID idTarjetaCredito;
    /** Número de la tarjeta. Rango: texto numérico válido. */
    private String numeroTarjeta;

    /** Constructor vacío; los datos los asigna un {@link CreadorTarjeta}. */
    public TarjetaCredito() {
    }

    /** Verifica que la fecha de expiración de la tarjeta sea válida (formato MM/AA y no vencida). */
    public boolean esfechaExpValido() {
        if (fechaExpiracion == null || !fechaExpiracion.matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
            return false;
        }
        int mes = Integer.parseInt(fechaExpiracion.substring(0, 2));
        int anio = 2000 + Integer.parseInt(fechaExpiracion.substring(3, 5));
        return !YearMonth.of(anio, mes).isBefore(YearMonth.now());
    }

    /** Verifica que el prefijo del número corresponda a la franquicia; lo redefine cada franquicia. */
    public boolean esPrefijoValido() {
        return false;
    }

    /** Verifica que la suma de los dígitos del número de la tarjeta sea válida (algoritmo de Luhn). */
    public boolean esSumaNumerosValido() {
        if (numeroTarjeta == null || numeroTarjeta.isEmpty()) {
            return false;
        }
        int suma = 0;
        boolean duplicar = false;
        for (int i = numeroTarjeta.length() - 1; i >= 0; i--) {
            int digito = numeroTarjeta.charAt(i) - '0';
            if (duplicar) {
                digito *= 2;
                if (digito > 9) {
                    digito -= 9;
                }
            }
            suma += digito;
            duplicar = !duplicar;
        }
        return suma % 10 == 0;
    }

    /**
     * Método plantilla: ejecuta los pasos de validación en orden y se detiene en el primero que falla.
     * Es {@code final} para que ninguna franquicia cambie el orden ni se salte un paso.
     *
     * @return {@code true} si la tarjeta pasa todos los pasos
     */
    public final boolean esTarjetaValida() {
        return tieneCaracteresValidos()
                && esPrefijoValido()
                && esTotalDigitosValido()
                && esSumaNumerosValido()
                && esfechaExpValido();
    }

    /** Verifica que el número tenga la cantidad de dígitos de la franquicia; lo redefine cada franquicia. */
    public boolean esTotalDigitosValido() {
        return false;
    }

    /** Verifica que los datos de la tarjeta contengan solo caracteres válidos. */
    public boolean tieneCaracteresValidos() {
        return numeroTarjeta != null && numeroTarjeta.matches("^\\d+$")
                && codigoSeguridad != null && codigoSeguridad.matches("^\\d{3,4}$")
                && fechaExpiracion != null && fechaExpiracion.matches("^\\d{2}/\\d{2}$");
    }

    /**
     * Devuelve el código de seguridad. Se excluye del JSON para que nunca salga del servidor cuando se
     * envía un {@link Cliente} a la interfaz.
     */
    @JsonIgnore
    public String getCodigoSeguridad() {
        return codigoSeguridad;
    }

    /** Asigna el valor del atributo codigoSeguridad. */
    public void setCodigoSeguridad(String codigoSeguridad) {
        this.codigoSeguridad = codigoSeguridad;
    }

    /** Devuelve el valor del atributo fechaExpiracion. */
    public String getFechaExpiracion() {
        return fechaExpiracion;
    }

    /** Asigna el valor del atributo fechaExpiracion. */
    public void setFechaExpiracion(String fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    /** Devuelve el valor del atributo idTarjetaCredito. */
    public UUID getIdTarjetaCredito() {
        return idTarjetaCredito;
    }

    /** Asigna el valor del atributo idTarjetaCredito. */
    public void setIdTarjetaCredito(UUID idTarjetaCredito) {
        this.idTarjetaCredito = idTarjetaCredito;
    }

    /** Devuelve el valor del atributo numeroTarjeta. */
    public String getNumeroTarjeta() {
        return numeroTarjeta;
    }

    /** Asigna el valor del atributo numeroTarjeta. */
    public void setNumeroTarjeta(String numeroTarjeta) {
        this.numeroTarjeta = numeroTarjeta;
    }
}
