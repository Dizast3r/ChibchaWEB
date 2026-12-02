package com.chibchaweb.gestionempleado.service;

import com.chibchaweb.gestionempleado.dominio.Empleado;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import org.springframework.stereotype.Component;

/** Verifica que los datos de registro de un empleado sean válidos. Valida objetos Empleado. */
@Component
public class ValidadorDatosEmpleados {

    /** Valida los datos del formulario de creación de empleado. */
    public boolean esDatosRegistroValido(Empleado empleado) {
        if (empleado == null || empleado.getEdad() < 18 || empleado.getEdad() > 100
                || empleado.getPuesto() == null || empleado.getPuesto().isBlank() || empleado.getSalario() <= 0) {
            return false;
        }
        try {
            LocalDate ingreso = LocalDate.parse(empleado.getFechaDeIngreso(),
                    DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT));
            return !ingreso.isAfter(LocalDate.now());
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }
}
