package com.chibchaweb.gestiondeusuario.servicios;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesRegistroDTO;
import org.springframework.stereotype.Component;

/**
 * Reglas de validación de una cuenta nueva creada por el administrador.
 */
@Component
public class ValidadorDatosGestionUsuario {

    /**
     * Comprueba que el correo tenga formato válido, la contraseña al menos 8 caracteres y que se haya elegido un rol.
     *
     * @param credencialesCreacion datos escritos por el administrador
     * @return {@code true} si los datos son válidos
     */
    public boolean esDatosCreacionValido(CredencialesRegistroDTO credencialesCreacion) {
        return credencialesCreacion != null
                && credencialesCreacion.getCorreo() != null
                && credencialesCreacion.getCorreo().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                && credencialesCreacion.getContraseña() != null
                && credencialesCreacion.getContraseña().length() >= 8
                && credencialesCreacion.getNombreRol() != null && !credencialesCreacion.getNombreRol().isBlank();
    }
}
