package com.chibchaweb.gestiondecliente.dominio;

/** Define la periodicidad de pago que el cliente puede elegir en su solicitud. */
public enum PlanDePago {
    /** Pago cada mes */
    MENSUAL,
    /** Pago cada tres meses */
    TRIMESTRAL,
    /** Pago cada seis meses */
    SEMESTRAL,
    /** Pago cada año */
    ANUAL
}
