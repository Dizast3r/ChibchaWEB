package com.chibchaweb.gestiondecliente.dominio;

/** Tarjeta de crédito de la franquicia Diners. Hereda de TarjetaCredito y redefine los pasos de validación propios de la franquicia. Es creada por CreadorTarjetaDiners. */
public class TarjetaDiners extends TarjetaCredito {

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public TarjetaDiners() {
    }

    /** Verifica que el número comience con un prefijo válido de Diners: 300-305, 36, 38 o 39 (Diners). */
    @Override
    public boolean esPrefijoValido() {
        return getNumeroTarjeta() != null && CreadorTarjetaDiners.tienePrefijoDiners(getNumeroTarjeta());
    }

    /** Verifica que el número tenga la cantidad de dígitos válida para Diners. */
    @Override
    public boolean esTotalDigitosValido() {
        int n = getNumeroTarjeta() == null ? 0 : getNumeroTarjeta().length();
        return n == 14 || n == 16;
    }
}
