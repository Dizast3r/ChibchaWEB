package com.chibchaweb.serviciotecnico;

/** Define los estados posibles de un ticket. */
public enum EstadoTicket {
    /** Aún no ha sido atendido */
    PENDIENTE,
    /** El ticket fue cancelado */
    CANCELADA,
    /** El ticket fue resuelto y cerrado */
    COMPLETADO
}
