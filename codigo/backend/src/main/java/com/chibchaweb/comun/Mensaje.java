package com.chibchaweb.comun;

/**
 * Respuesta HTTP que solo lleva un texto para mostrar al usuario (confirmaciones y errores).
 *
 * @param mensaje texto que la interfaz muestra tal cual
 */
public record Mensaje(String mensaje) {
}
