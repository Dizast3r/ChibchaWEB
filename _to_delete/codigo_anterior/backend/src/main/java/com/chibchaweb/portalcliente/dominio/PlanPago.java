package com.chibchaweb.portalcliente.dominio;

/** Define la periodicidad con la que se cobra una solicitud de cobro. */
public enum PlanPago {
    /** Pago en una sola exhibición */
    UNICO,
    /** Pago cada mes */
    MENSUAL,
    /** Pago cada tres meses */
    TRIMESTRAL,
    /** Pago cada seis meses */
    SEMESTRAL,
    /** Pago cada año */
    ANUAL
}
