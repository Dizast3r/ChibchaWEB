package com.chibchaweb.gestiondecliente;

/** Define los estados posibles de una solicitud de cliente. */
public enum EstadoSolicitudCliente {
    /** La solicitud aún no ha sido revisada */
    PENDIENTE,
    /** La solicitud fue aprobada */
    APROBADA,
    /** La solicitud fue rechazada */
    RECHAZADA
}
