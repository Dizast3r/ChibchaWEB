package com.chibchaweb.gestiondecliente.dominio;

/** Tarjeta de crédito de la franquicia Visa. Hereda de TarjetaCredito y redefine los pasos de validación propios de la franquicia. Es creada por CreadorTarjetaVisa. */
public class TarjetaVisa extends TarjetaCredito {

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public TarjetaVisa() {
    }

    /** Verifica que el número comience con un prefijo válido de Visa: 4 (Visa). */
    @Override
    public boolean esPrefijoValido() {
        return getNumeroTarjeta() != null && getNumeroTarjeta().startsWith("4");
    }

    /** Verifica que el número tenga la cantidad de dígitos válida para Visa. */
    @Override
    public boolean esTotalDigitosValido() {
        int n = getNumeroTarjeta() == null ? 0 : getNumeroTarjeta().length();
        return n == 13 || n == 16 || n == 19;
    }
}
