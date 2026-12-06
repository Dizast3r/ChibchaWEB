package com.chibchaweb.comun;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Convierte las excepciones que lanzan los servicios en respuestas HTTP con un mensaje legible.
 *
 * <p>Así los controladores no repiten bloques try/catch: un dato inválido responde 400, un conflicto con
 * el estado actual (por ejemplo, un ticket que ya no se puede escalar) responde 409 y un fallo de la base de
 * datos responde 503 con un mensaje genérico, sin mostrar detalles internos.</p>
 */
@RestControllerAdvice
public class ManejadorErrores {

    /**
     * @param e excepción lanzada cuando los datos recibidos no cumplen las reglas de validación
     * @return 400 con el motivo
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Mensaje> datosInvalidos(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new Mensaje(e.getMessage()));
    }

    /**
     * @param e excepción lanzada cuando la operación no es posible en el estado actual de los datos
     * @return 409 con el motivo
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Mensaje> conflicto(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new Mensaje(e.getMessage()));
    }

    /**
     * @param e error de acceso a PostgreSQL
     * @return 503 con un mensaje genérico
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Mensaje> errorBaseDeDatos(DataAccessException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new Mensaje("Ocurrió un error en la base de datos, intenta más tarde"));
    }
}
