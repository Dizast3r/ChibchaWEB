package com.chibchaweb.gestionempleado.servicios;

import com.chibchaweb.gestionempleado.dominio.Empleado;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import org.springframework.stereotype.Component;

/**
 * Reglas de validación de un empleado nuevo: nombres y apellidos no vacíos, edad entre 18 y 100 años,
 * puesto no vacío, salario positivo
 * y fecha de ingreso válida que no sea futura.
 */
@Component
public class ValidadorDatosEmpleados {

    /**
     * @param empleado empleado armado con los datos del formulario
     * @return {@code true} si todos los datos son válidos
     */
    public boolean esDatosRegistroValido(Empleado empleado) {
        if (empleado == null || empleado.getEdad() < 18 || empleado.getEdad() > 100
                || empleado.getPuesto() == null || empleado.getPuesto().isBlank() || empleado.getSalario() <= 0
                || empleado.getNombres() == null || empleado.getNombres().isBlank()
                || empleado.getApellidos() == null || empleado.getApellidos().isBlank()) {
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
