package com.chibchaweb.gestiondecliente.dominio;

/** Tarjeta de crédito de la franquicia MasterCard. Hereda de TarjetaCredito y redefine los pasos de validación propios de la franquicia. Es creada por CreadorTarjetaMasterCard. */
public class TarjetaMasterCard extends TarjetaCredito {

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public TarjetaMasterCard() {
    }

    /** Verifica que el número comience con un prefijo válido de MasterCard: 51-55 o 2221-2720 (MasterCard). */
    @Override
    public boolean esPrefijoValido() {
        return getNumeroTarjeta() != null && CreadorTarjetaMasterCard.tienePrefijoMasterCard(getNumeroTarjeta());
    }

    /** Verifica que el número tenga la cantidad de dígitos válida para MasterCard. */
    @Override
    public boolean esTotalDigitosValido() {
        int n = getNumeroTarjeta() == null ? 0 : getNumeroTarjeta().length();
        return n == 16;
    }
}
