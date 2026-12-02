package com.chibchaweb.portalcliente.dominio;

/** Define los estados posibles de una solicitud de cobro. */
public enum EstadoSolicitudCobro {
    /** La solicitud de cobro fue rechazada */
    RECHAZADA,
    /** La solicitud de cobro aún no ha sido revisada */
    PENDIENTE,
    /** La solicitud de cobro fue aprobada */
    APROBADA
}
